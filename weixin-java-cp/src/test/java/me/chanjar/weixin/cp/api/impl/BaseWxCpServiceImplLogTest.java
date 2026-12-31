package me.chanjar.weixin.cp.api.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import me.chanjar.weixin.common.bean.CommonUploadParam;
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
      assertEquals(service.getForMsgAudit(uri, "robot_id=private-robot"), response);
      assertEquals(service.postForMsgAudit(uri, "private-audit-body"), response);
      String[] operations = {"getForContact", "postForContact", "getForMsgAudit", "postForMsgAudit"};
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
  public void shouldHideUserTfaSuccCodeAndToken() throws Exception {
    assertSensitiveLogs("user/tfa_succ", "user/tfa_succ");
  }

  @Test
  public void shouldHideSecurityData() throws Exception {
    assertSensitiveLogs("security/get_server_domain_ip", "security/get_server_domain_ip");
    assertSensitiveLogs("security/get_file_oper_record", "security/get_screen_oper_record");
    assertSensitiveLogs("security/member_oper_log/list", "security/admin_oper_log/list");
    assertSensitiveLogs("security/trustdevice/import", "security/trustdevice/list");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void shouldKeepWebhookUploadPayloadsAndKeysOutOfLogs() throws Exception {
    WxCpServiceImpl service = new WxCpServiceImpl();
    RequestExecutor<String, CommonUploadParam> executor = mock(RequestExecutor.class);
    String url = "https://example.invalid/cgi-bin/webhook/upload_media?key=private-webhook-key&type=file";
    IOException timeout = new IOException("private-timeout " + url);
    when(executor.execute(eq(url), any(CommonUploadParam.class), eq(WxType.CP)))
      .thenReturn("{\"errcode\":0,\"media_id\":\"private-media\"}")
      .thenThrow(new WxErrorException(new me.chanjar.weixin.common.error.WxError(40058, "private-error")))
      .thenThrow(new WxErrorException("上传失败，服务器响应空 url:" + url))
      .thenThrow(timeout);

    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      CommonUploadParam param = CommonUploadParam.fromBytes("media", "private-file.txt", new byte[] {1, 2, 3, 4, 5, 6});
      assertTrue(service.executeUploadWithoutToken(executor, url, param).contains("private-media"));
      try {
        service.executeUploadWithoutToken(executor, url, param);
        fail("Expected WxErrorException");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorCode(), 40058);
      }
      try {
        service.executeUploadWithoutToken(executor, url, param);
        fail("Expected empty response WxErrorException");
      } catch (WxErrorException e) {
        assertFalse(e.getMessage().contains("private-webhook-key"));
      }
      try {
        service.executeUploadWithoutToken(executor, url, param);
        fail("Expected IOException wrapped WxErrorException");
      } catch (WxErrorException e) {
        assertSame(e.getCause(), timeout);
        assertFalse(e.getMessage().contains("private-webhook-key"));
      }
      assertEquals(appender.list.size(), 4);
      for (ILoggingEvent event : appender.list) {
        assertTrue(event.getFormattedMessage().contains("uploadWithoutToken"));
        assertFalse(event.getFormattedMessage().contains("private-"));
        assertNull(event.getThrowableProxy());
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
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
    assertSensitiveLogs("miniapppay/apply_mch", "miniapppay/apply_mch");
    assertSensitiveLogs("miniapppay/get_applyment_status", "miniapppay/get_applyment_status");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void shouldHideMiniAppPayUploadImageData() throws Exception {
    WxCpServiceImpl service = new WxCpServiceImpl() {
      @Override
      public String getAccessToken(boolean forceRefresh) {
        return "test-token";
      }
    };
    RequestExecutor<String, CommonUploadParam> executor = mock(RequestExecutor.class);
    when(executor.execute(anyString(), any(CommonUploadParam.class), eq(WxType.CP)))
      .thenReturn("{\"errcode\":0,\"open_wx_pay_media_id\":\"test-media-id\"}")
      .thenThrow(new WxErrorException("test-upload-error"));
    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      String url = "https://api.test/cgi-bin/miniapppay/upload_image";
      CommonUploadParam param = CommonUploadParam.fromBytes("media", "test-secret.png", new byte[] {1, 2, 3, 4, 5});
      assertTrue(service.execute(executor, url, param).contains("test-media-id"));
      try {
        service.execute(executor, url, param);
        fail("Expected WeChat error");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorMsg(), "test-upload-error");
      }
      assertEquals(appender.list.size(), 2);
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
  public void shouldHideChatDataAndDocDataLogs() throws Exception {
    assertSensitiveLogs("chatdata/set_public_key", "chatdata/sync_call_program");
    assertSensitiveLogs("docdata/get_auth_user_list", "docdata/get_auth_user_list");
  }

  @Test
  public void shouldHidePstnccLogs() throws Exception {
    assertSensitiveLogs("pstncc/call", "pstncc/getstates");
  }

  @Test
  public void shouldHideAdvancedFeatureLogs() throws Exception {
    assertSensitiveLogs("advanced_feature/set_approval_detail", "advanced_feature/get_approval_info");
  }

  @Test
  public void shouldHideWeDriveChunkUploadLogs() throws Exception {
    assertSensitiveLogs("wedrive/file_upload_init", "wedrive/file_upload_part");
  }

  @Test
  public void shouldHideWeDocDocumentBatchUpdateLogs() throws Exception {
    assertSensitiveLogs("wedoc/document/batch_update", "wedoc/document/batch_update");
  }

  @Test
  public void shouldHideWeDocImageUploadLogs() throws Exception {
    assertSensitiveLogs("wedoc/image_upload", "wedoc/image_upload");
  }

  @Test
  public void shouldHideWeDocFileUploadLogs() throws Exception {
    assertSensitiveLogs("wedoc/file_upload", "wedoc/file_upload_part");
  }

  @Test
  public void shouldHideWeDriveSpaceAndPermissionLogs() throws Exception {
    assertSensitiveLogs("wedrive/new_space_info", "wedrive/get_file_permission");
  }

  @Test
  public void shouldHideTransferSessionAndAuthSensitiveLogs() throws Exception {
    assertSensitiveLogs("miniprogram/transfer_session", "auth/getuserdetail");
    assertSensitiveLogs("auth/get_tfa_info", "auth/get_tfa_info");
  }

  @Test
  public void shouldHideCheckinSupplementLogs() throws Exception {
    assertSensitiveLogs("checkin/punch_correction", "checkin/add_checkin_record");
    assertSensitiveLogs("hardware/get_hardware_checkin_data", "hardware/get_hardware_checkin_data");
  }

  @Test
  public void shouldHideOaJournalLogs() throws Exception {
    assertSensitiveLogs("oa/journal/get_record_detail", "oa/journal/download_wedrive_file");
  }

  @Test
  public void shouldHideAgentGetWorkBenchAndGridReportLogs() throws Exception {
    assertSensitiveLogs("agent/get?agentid=1000005", "agent/get?agentid=1000005");
    assertSensitiveLogs("agent/set_workbench_data", "agent/batch_set_workbench_data");
    assertSensitiveLogs("agent/get_workbench_data", "report/patrol/get_grid_info");
  }
}
