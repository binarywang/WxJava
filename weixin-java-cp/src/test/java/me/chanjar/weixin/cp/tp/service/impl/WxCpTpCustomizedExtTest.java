package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpExternalContactService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpExternalContactServiceImpl;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpAppMigrateFlagResp;
import me.chanjar.weixin.cp.bean.WxCpTpChatIdConvertResult;
import me.chanjar.weixin.cp.bean.external.contact.WxCpCheckFollowUserResult;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpCustomizedService;
import me.chanjar.weixin.cp.tp.service.WxCpTpIdConvertService;
import me.chanjar.weixin.cp.tp.service.WxCpTpLicenseService;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalContact.CHECK_FOLLOW_USER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.ACTIVE_ACCOUNT_BY_TYPE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CLAIM_CUSTOMIZED_APP;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_APP_MIGRATE_FLAG;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.SET_APP_MIGRATE_FLAG;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 服务商代开发扩展接口单元测试（check_follow_user / active_account_by_type / chatid升级转换 / claim_customized_app）.
 */
public class WxCpTpCustomizedExtTest {

  private WxCpTpServiceImpl tpService;
  private WxCpTpDefaultConfigImpl tpConfig;
  private WxCpTpLicenseService licenseService;
  private WxCpTpIdConvertService idConvertService;
  private WxCpTpCustomizedService customizedService;

  private WxCpService cpService;
  private WxCpDefaultConfigImpl cpConfig;
  private WxCpExternalContactService externalContactService;

  @BeforeMethod
  public void setUp() throws WxErrorException {
    tpService = Mockito.spy(new WxCpTpServiceImpl());
    tpConfig = new WxCpTpDefaultConfigImpl();
    tpConfig.updateAccessToken("ww1", "corp_tok", 7200);
    tpService.setWxCpTpConfigStorage(tpConfig);
    Mockito.doReturn("provider_tok").when(tpService).getWxCpProviderToken();

    licenseService = new WxCpTpLicenseServiceImpl(tpService);
    idConvertService = new WxCpTpIdConvertServiceImpl(tpService);
    customizedService = new WxCpTpCustomizedServiceImpl(tpService);

    cpService = Mockito.mock(WxCpService.class);
    cpConfig = new WxCpDefaultConfigImpl();
    Mockito.when(cpService.getWxCpConfigStorage()).thenReturn(cpConfig);
    externalContactService = new WxCpExternalContactServiceImpl(cpService);
  }

  @Test
  public void testCheckFollowUserAndRedaction() throws WxErrorException {
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/check_follow_user"));

    Mockito.when(cpService.post(eq(cpConfig.getApiUrl(CHECK_FOLLOW_USER)), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"authorized\":{\"userid\":[\"SECRET_AUTH_U1\"]},"
        + "\"unauthorized\":{\"userid\":[\"SECRET_UNAUTH_U2\"],\"partyid\":[101]}}");

    WxCpCheckFollowUserResult res = externalContactService.checkFollowUser(
      Arrays.asList("SECRET_AUTH_U1", "SECRET_UNAUTH_U2"), Collections.singletonList(101L));
    Assert.assertEquals(res.getAuthorized().getUserid(), Collections.singletonList("SECRET_AUTH_U1"));
    Assert.assertEquals(res.getUnauthorized().getPartyid(), Collections.singletonList(101L));
    Assert.assertFalse(res.toString().contains("SECRET_AUTH_U1"));
    Assert.assertFalse(res.toString().contains("SECRET_UNAUTH_U2"));
    Assert.assertFalse(res.getAuthorized().toString().contains("SECRET_AUTH_U1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectEmptyCheckFollowUserParams() throws WxErrorException {
    externalContactService.checkFollowUser(Collections.emptyList(), null);
  }

  @Test
  public void testActiveAccountByType() throws WxErrorException {
    String url = tpConfig.getApiUrl(ACTIVE_ACCOUNT_BY_TYPE) + "?provider_access_token=provider_tok";
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(tpService).post(eq(url), eq("{\"type\":1,\"corpid\":\"ww1\",\"userid\":\"u1\"}"), eq(true));

    WxCpBaseResp resp = licenseService.activeAccountByType(1, "ww1", "u1");
    Assert.assertTrue(resp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidActiveAccountType() throws WxErrorException {
    licenseService.activeAccountByType(3, "ww1", "u1");
  }

  @Test
  public void testUpgradeAndConvertChatId() throws WxErrorException {
    String upgradeUrl = tpConfig.getApiUrl(WxCpApiPathConsts.IdConvert.APPLY_TO_UPGRADE_CHAT_ID)
      + "?access_token=corp_tok";
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(tpService).post(eq(upgradeUrl), eq("{\"upgrade_time\":1700000000}"), eq(true));
    Assert.assertTrue(idConvertService.applyToUpgradeChatId("ww1", 1700000000L).success());

    String convertUrl = tpConfig.getApiUrl(WxCpApiPathConsts.IdConvert.CHAT_ID) + "?access_token=corp_tok";
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\","
      + "\"items\":[{\"chat_id\":\"SECRET_OLD_CHAT\",\"new_chat_id\":\"SECRET_NEW_CHAT\"}],"
      + "\"invalid_chat_id_list\":[\"SECRET_BAD_CHAT\"]}")
      .when(tpService).post(eq(convertUrl), anyString(), eq(true));

    WxCpTpChatIdConvertResult convertRes = idConvertService.convertChatId("ww1",
      Arrays.asList("SECRET_OLD_CHAT", "SECRET_BAD_CHAT"));
    Assert.assertEquals(convertRes.getItems().get(0).getNewChatId(), "SECRET_NEW_CHAT");
    Assert.assertEquals(convertRes.getInvalidChatIdList(), Collections.singletonList("SECRET_BAD_CHAT"));
    Assert.assertFalse(convertRes.toString().contains("SECRET_OLD_CHAT"));
    Assert.assertFalse(convertRes.toString().contains("SECRET_NEW_CHAT"));
    Assert.assertFalse(convertRes.toString().contains("SECRET_BAD_CHAT"));
    Assert.assertFalse(convertRes.getItems().get(0).toString().contains("SECRET_NEW_CHAT"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectTooManyChatIds() throws WxErrorException {
    List<String> ids = new ArrayList<>();
    for (int i = 0; i < 101; i++) {
      ids.add("chat_" + i);
    }
    idConvertService.convertChatId("ww1", ids);
  }

  @Test
  public void testClaimCustomizedAppAndSanitize() throws WxErrorException {
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/agent/claim_customized_app"));

    String url = tpConfig.getApiUrl(CLAIM_CUSTOMIZED_APP) + "?access_token=corp%26tok";
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(tpService).post(eq(url), eq("{\"suite_access_token\":\"suite_tok\"}"), eq(true));
    Assert.assertTrue(tpService.claimCustomizedApp("corp&tok", "suite_tok").success());

    Mockito.doThrow(new WxErrorException(WxError.builder().errorCode(40014).errorMsg("SECRET_TOKEN_ERR").build()))
      .when(tpService).post(eq(url), anyString(), eq(true));
    try {
      tpService.claimCustomizedApp("corp&tok", "suite_tok");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 40014);
      Assert.assertFalse(e.getMessage().contains("SECRET_TOKEN_ERR"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankTokensInClaimCustomizedApp() throws WxErrorException {
    tpService.claimCustomizedApp(" ", "suite_tok");
  }

  @Test
  public void testAppMigrateFlagInTpCustomizedService() throws WxErrorException {
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/agent/set_app_migrate_flag"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/agent/get_app_migrate_flag"));

    String setUrl = tpConfig.getApiUrl(SET_APP_MIGRATE_FLAG) + "?access_token=corp_tok";
    String getUrl = tpConfig.getApiUrl(GET_APP_MIGRATE_FLAG) + "?access_token=corp_tok";

    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(tpService).post(eq(setUrl), eq("{\"app_migrate_type\":1}"), eq(true));
    Assert.assertTrue(customizedService.setAppMigrateFlag("ww1", 1).success());

    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"app_migrate_flag\":1}")
      .when(tpService).post(eq(getUrl), eq("{\"app_migrate_type\":1}"), eq(true));
    WxCpTpAppMigrateFlagResp flagResp = customizedService.getAppMigrateFlag("ww1", 1);
    Assert.assertTrue(flagResp.success());
    Assert.assertEquals(flagResp.getAppMigrateFlag(), Integer.valueOf(1));

    Mockito.doThrow(new WxErrorException(WxError.builder().errorCode(40014).errorMsg("SECRET_TOKEN_ERR").build()))
      .when(tpService).post(eq(getUrl), anyString(), eq(true));
    try {
      customizedService.getAppMigrateFlag("ww1", 1);
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 40014);
      Assert.assertFalse(e.getMessage().contains("SECRET_TOKEN_ERR"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidAppMigrateTypeInTpCustomizedService() throws WxErrorException {
    customizedService.setAppMigrateFlag("ww1", 0);
  }
}
