package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaWeDataLoginTest {
  private static final String URL = "https://api.weixin.qq.com/wedata/wedata_login";
  private static final String BODY = "{\"user_session\":\"test-session\",\"uid\":\"user\","
    + "\"client_ip\":\"192.0.2.1\",\"user_agent\":\"test-agent\"}";

  @Test
  public void readsBusinessResultWithoutRequiringTopLevelErrcode() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"base_resp\":{\"ret\":0,\"err_msg\":\"OK\"},"
      + "\"redirect_url\":\"https://example.org/private\",\"expire_at\":2200000000}",
      "{\"base_resp\":{\"ret\":100024,\"err_msg\":\"mismatch\"}}", "{}").when(api).post(URL, BODY);
    WxOpenWeDataLoginResult result = api.getWeDataLoginUrl("test-session", "user", "192.0.2.1", "test-agent");
    assertTrue(result.isSuccess());
    assertEquals(result.getRedirectUrl(), "https://example.org/private");
    assertEquals(result.getExpireAt(), Long.valueOf(2200000000L));
    assertFalse(result.toString().contains("private"));
    assertTrue(api.isSensitiveRequest(URL));
    WxOpenWeDataLoginResult error = api.getWeDataLoginUrl("test-session", "user", "192.0.2.1", "test-agent");
    assertFalse(error.isSuccess());
    assertEquals(error.getBaseResp().getRet(), Integer.valueOf(100024));
    assertEquals(error.getBaseResp().getErrMsg(), "mismatch");
    assertFalse(api.getWeDataLoginUrl("test-session", "user", "192.0.2.1", "test-agent").isSuccess());
  }

  @Test
  public void redactsSessionOnTransportFailure() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doThrow(new WxErrorException(new WxError(40003, BODY))).when(api).post(URL, BODY);
    try {
      api.getWeDataLoginUrl("test-session", "user", "192.0.2.1", "test-agent");
      fail("Expected login request to fail");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40003);
      assertFalse(e.getMessage().contains("test-session"));
      assertNull(e.getCause());
    }
  }
}
