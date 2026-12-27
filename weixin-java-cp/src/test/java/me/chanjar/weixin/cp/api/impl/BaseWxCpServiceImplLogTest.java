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
    assertSensitiveDocumentLogs("smartsheet/groupchat/get", "smartsheet/add_field_group");
  }

  @Test
  public void shouldHideSmartDocDetailsAndToken() throws Exception {
    assertSensitiveDocumentLogs("smartdoc/get_export_result", "smartdoc/publish");
  }

  @SuppressWarnings("unchecked")
  private void assertSensitiveDocumentLogs(String success, String failure) throws Exception {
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
      String base = "https://api.test/cgi-bin/wedoc/";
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
}
