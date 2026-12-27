package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.SignUtils;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * {@link WxMaUserServiceImpl} 检查和重置登录态接口的单元测试。
 */
public class WxMaUserServiceImplCheckSessionKeyTest {

  @Test
  public void shouldUseCheckSessionUrlAndSignEmptyStringWhenCheckingSessionKey() throws WxErrorException {
    WxMaService wxMaService = mock(WxMaService.class);
    when(wxMaService.get(anyString(), isNull())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    new WxMaUserServiceImpl(wxMaService).checkSessionKey("user-openid", "session-key");

    ArgumentCaptor<String> url = ArgumentCaptor.forClass(String.class);
    verify(wxMaService).get(url.capture(), isNull());
    assertEquals(url.getValue(),
      "https://api.weixin.qq.com/wxa/checksession?openid=user-openid&signature="
        + SignUtils.createHmacSha256Sign("", "session-key").toLowerCase()
        + "&sig_method=hmac_sha256");
  }

  @Test
  public void shouldResetSessionUsingOnlySignature() throws WxErrorException {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/resetusersessionkey?openid=user-openid&signature="
      + "73ed784f805875d1bd4956df371d155279d6fc2c4824678b41e039a3e2f4a4cc&sig_method=hmac_sha256";
    when(service.get(url, null)).thenReturn("{\"openid\":\"user-openid\",\"session_key\":\"new-key\"}");

    WxMaJscode2SessionResult result = new WxMaUserServiceImpl(service).resetUserSessionKey("user-openid", "session-key");
    assertEquals(result.getOpenid(), "user-openid");
    assertEquals(result.getSessionKey(), "new-key");
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void shouldPropagateResetFailure() throws WxErrorException {
    WxMaService service = mock(WxMaService.class);
    when(service.get(anyString(), isNull())).thenThrow(new WxErrorException("invalid session"));

    new WxMaUserServiceImpl(service).resetUserSessionKey("user-openid", "session-key");
  }

  @Test
  public void keepsSessionResetOptionalForCustomImplementations() throws Exception {
    assertTrue(WxMaUserService.class.getMethod("resetUserSessionKey", String.class, String.class).isDefault());
  }
}
