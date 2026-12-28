package me.chanjar.weixin.cp.api.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.fail;

import static org.testng.Assert.assertEquals;

public class BaseWxCpServiceImplLogTest {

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
}
