package me.chanjar.weixin.cp.api.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.apache.Utf8ResponseHandler;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class BaseWxCpServiceImplLogTest {

  @Test
  public void shouldKeepRobotPayloadsAndTransportDetailsOutOfLogs() throws Exception {
    CloseableHttpClient client = mock(CloseableHttpClient.class);
    WxCpServiceImpl service = new WxCpServiceImpl() {
      @Override
      public CloseableHttpClient getRequestHttpClient() {
        return client;
      }
    };
    String webhook = "https://example.invalid/private-path?key=private-key";
    IOException timeout = new IOException("private-timeout " + webhook);
    when(client.execute(any(HttpPost.class), same(Utf8ResponseHandler.INSTANCE)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"private-response\"}")
      .thenReturn("{\"errcode\":40058,\"errmsg\":\"private-error\"}")
      .thenThrow(timeout);

    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      service.getGroupRobotService().sendText(webhook, "private-text", null, null);
      try {
        service.getGroupRobotService().sendText(webhook, "private-text", null, null);
        fail("Expected WeChat error");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorCode(), 40058);
        assertEquals(e.getError().getErrorMsgEn(), "private-error");
      }
      try {
        service.getGroupRobotService().sendText(webhook, "private-text", null, null);
        fail("Expected transport error");
      } catch (WxErrorException e) {
        assertSame(e.getCause(), timeout);
      }
      assertEquals(appender.list.size(), 3);
      for (ILoggingEvent event : appender.list) {
        assertTrue(event.getFormattedMessage().contains("postWithoutToken"));
        assertFalse(event.getFormattedMessage().contains("private-"));
        assertNull(event.getThrowableProxy());
      }
      assertTrue(appender.list.get(1).getFormattedMessage().contains("40058"));
      assertTrue(appender.list.get(2).getFormattedMessage().contains("IOException"));
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }

  @Test
  public void shouldKeepContactAndAuditRequestsOutOfLogs() throws Exception {
    CloseableHttpClient client = mock(CloseableHttpClient.class);
    WxCpServiceImpl service = new WxCpServiceImpl() {
      @Override
      public CloseableHttpClient getRequestHttpClient() {
        return client;
      }

      @Override
      public String getContactAccessToken(boolean forceRefresh) {
        return "private-contact";
      }

      @Override
      public String getMsgAuditAccessToken(boolean forceRefresh) {
        return "private-audit";
      }
    };
    String uri = "https://example.invalid/private-path";
    String response = "{\"errcode\":0,\"data\":\"private-response\"}";
    when(client.execute(any(HttpGet.class), same(Utf8ResponseHandler.INSTANCE))).thenReturn(response);
    when(client.execute(any(HttpPost.class), same(Utf8ResponseHandler.INSTANCE))).thenReturn(response);
    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      assertEquals(service.getForContact(uri, "userid=private-user"), response);
      assertEquals(service.postForContact(uri, "private-contact-body"), response);
      assertEquals(service.postForMsgAudit(uri, "private-audit-body"), response);
      String[] operations = {"getForContact", "postForContact", "postForMsgAudit"};
      assertEquals(appender.list.size(), operations.length);
      for (int i = 0; i < operations.length; i++) {
        String message = appender.list.get(i).getFormattedMessage();
        assertTrue(message.contains(operations[i]));
        assertFalse(message.contains("private-"));
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }

  @Test
  public void redactQueryStringShouldHideTemporaryResponseUrlCredentials() {
    assertEquals(BaseWxCpServiceImpl.redactQueryString("https://example.com/reply?token=temporary-secret&nonce=123"),
      "https://example.com/reply?******");
  }

  @Test
  public void redactQueryStringShouldKeepUrlWithoutQueryString() {
    assertEquals(BaseWxCpServiceImpl.redactQueryString("https://example.com/reply"), "https://example.com/reply");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void shouldHideSmartSheetDetailsAndToken() throws Exception {
    assertSensitiveLogs("wedoc/smartsheet/groupchat/get", "wedoc/smartsheet/add_field_group");
  }

  @Test
  public void shouldHideSmartDocDetailsAndToken() throws Exception {
    assertSensitiveLogs("wedoc/smartdoc/get_export_result", "wedoc/smartdoc/publish");
  }

  @SuppressWarnings("unchecked")
  private void assertSensitiveLogs(String success, String failure) throws Exception {
    WxCpServiceImpl service = new WxCpServiceImpl() {
      @Override
      public String getAccessToken(boolean forceRefresh) {
        return "test-token";
      }
    };
    RequestExecutor<String, String> executor = mock(RequestExecutor.class);
    when(executor.execute(anyString(), anyString(), eq(WxType.CP)))
      .thenReturn("test-members").thenThrow(new WxErrorException("test-error"));
    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      String base = "https://api.test/cgi-bin/";
      assertEquals(service.execute(executor, base + success, "test-chat"), "test-members");
      try {
        service.execute(executor, base + failure, "test-field");
        fail("Expected WeChat error");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorMsg(), "test-error");
      }
      assertFalse(appender.list.isEmpty());
      for (ILoggingEvent event : appender.list) {
        assertFalse(event.getFormattedMessage().contains("test-"));
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }

  @Test
  public void shouldHideContactRuleMembersAndToken() throws Exception {
    assertSensitiveLogs("contactrule/list", "contactrule/update");
  }

  @Test
  public void shouldHideGridMembersAndNames() throws Exception {
    assertSensitiveLogs("report/grid/get_user_grid_info", "report/grid/list_cata");
  }

  @Test
  public void shouldHidePatrolData() throws Exception {
    assertSensitiveLogs("report/patrol/get_grid_info", "report/patrol/get_order_info");
  }

  @Test
  public void shouldHideResidentData() throws Exception {
    assertSensitiveLogs("report/resident/get_order_list", "report/resident/get_order_info");
  }

  @Test
  public void shouldHideMailData() throws Exception {
    assertSensitiveLogs("exmail/app/read_mail", "exmail/publicmail/create");
  }

  @Test
  public void shouldHideMeetingLinksAndAttendees() throws Exception {
    assertSensitiveLogs("meeting/get_customer_short_url", "meeting/create");
  }

  @Test
  public void shouldHideDocumentVipMembers() throws Exception {
    assertSensitiveLogs("wedoc/vip/list", "wedoc/vip/batch_del");
  }

  @Test
  public void shouldHideWeDriveVipMembers() throws Exception {
    assertSensitiveLogs("wedrive/vip/batch_add", "wedrive/vip/batch_del");
  }

  @Test
  public void shouldHideGetWatchStatV2() throws Exception {
    assertSensitiveLogs("school/living/get_watch_stat_v2", "school/living/get_watch_stat_v2");
  }

  @Test
  public void shouldHideGetUnwatchStatV2() throws Exception {
    assertSensitiveLogs("school/living/get_unwatch_stat_v2", "school/living/get_unwatch_stat_v2");
  }

  @Test
  public void shouldHideFileSecureSetting() throws Exception {
    assertSensitiveLogs("wedrive/file_secure_setting", "wedrive/file_secure_setting");
  }

  @Test
  public void shouldHideCustomerAcquisitionGetChatInfo() throws Exception {
    assertSensitiveLogs("externalcontact/customer_acquisition/get_chat_info", "externalcontact/customer_acquisition/get_chat_info");
  }

  @Test
  public void shouldHideAcquisitionLinkAndQuota() throws Exception {
    assertSensitiveLogs("externalcontact/customer_acquisition/list_link", "externalcontact/customer_acquisition_quota");
  }

  @Test
  public void shouldHideExternalPayData() throws Exception {
    assertSensitiveLogs("externalpay/getmerchant", "externalpay/getmerchant");
  }

  @Test
  public void shouldHideMiniAppPayData() throws Exception {
    assertSensitiveLogs("miniapppay/create_order", "miniapppay/get_sign");
  }
}
