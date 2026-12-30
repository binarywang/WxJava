package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpAgentPermissions;
import me.chanjar.weixin.cp.bean.WxCpTpPreauthCode;
import me.chanjar.weixin.cp.bean.WxCpTpSetSessionInfoRequest;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_AGENT_PERMISSIONS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_PREAUTH_CODE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.SET_SESSION_INFO;

/**
 * 第三方应用授权接口单元测试.
 */
public class WxCpTpAuthServiceTest {

  private WxCpTpServiceImpl tpService;
  private WxCpTpDefaultConfigImpl configStorage;

  @BeforeMethod
  public void setUp() {
    tpService = Mockito.spy(new WxCpTpServiceImpl());
    configStorage = new WxCpTpDefaultConfigImpl();
    configStorage.updateAccessToken("ww_auth_corp", "corp_token+1", 7200);
    tpService.setWxCpTpConfigStorage(configStorage);
  }

  @Test
  public void testGetPreAuthCode() throws WxErrorException {
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"pre_auth_code\":\"pac_123\",\"expires_in\":1200}")
      .when(tpService).get(configStorage.getApiUrl(GET_PREAUTH_CODE), null);

    WxCpTpPreauthCode preAuthCode = tpService.getPreAuthCode();
    Assert.assertEquals(preAuthCode.getPreAuthCode(), "pac_123");
    Assert.assertEquals(preAuthCode.getExpiresIn(), Long.valueOf(1200));
  }

  @Test
  public void testSetSessionInfo() throws WxErrorException {
    WxCpTpSetSessionInfoRequest request = new WxCpTpSetSessionInfoRequest()
      .setPreAuthCode("secret-pre-auth-code")
      .setSessionInfo(new WxCpTpSetSessionInfoRequest.SessionInfo()
        .setAppId(Arrays.asList(1, 2))
        .setAuthType(1));
    Assert.assertFalse(request.toString().contains("secret-pre-auth-code"));

    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(tpService).post(configStorage.getApiUrl(SET_SESSION_INFO), request.toJson());

    WxCpBaseResp resp = tpService.setSessionInfo(request);
    Assert.assertTrue(resp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSetSessionInfoInvalidRequest() throws WxErrorException {
    tpService.setSessionInfo(new WxCpTpSetSessionInfoRequest());
  }

  @Test
  public void testGetAgentPermissions() throws WxErrorException {
    String resp = "{\n" +
      "  \"errcode\": 0,\n" +
      "  \"errmsg\": \"ok\",\n" +
      "  \"app_permissions\": [\"contact:base:base\", \"externalcontact:customer_acquisition:base\"],\n" +
      "  \"app_permissions_ext\": [\n" +
      "    {\"permission_name\": \"externalcontact:customer_acquisition:base\", \"expire_time\": 1770100000}\n" +
      "  ]\n" +
      "}";
    Mockito.doReturn(resp).when(tpService).post(
      configStorage.getApiUrl(GET_AGENT_PERMISSIONS) + "?access_token=corp_token%2B1",
      "{}",
      true);

    WxCpTpAgentPermissions permissions = tpService.getAgentPermissions("ww_auth_corp");
    Assert.assertEquals(permissions.getAppPermissions().size(), 2);
    Assert.assertEquals(permissions.getAppPermissionsExt().get(0).getExpireTime(), Long.valueOf(1770100000L));
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testGetAgentPermissionsMissingToken() throws WxErrorException {
    tpService.getAgentPermissions("ww_unknown_corp");
  }
}
