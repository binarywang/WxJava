package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpAgentSetScopeRequest;
import me.chanjar.weixin.cp.bean.WxCpTpAgentSetScopeResult;
import me.chanjar.weixin.cp.bean.WxCpTpRegisterInfo;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.AGENT_SET_SCOPE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_SYNC_SUCCESS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_REGISTER_INFO;

/**
 * 第三方应用推广二维码接口单元测试.
 */
public class WxCpTpRegisterServiceTest {

  private WxCpTpServiceImpl tpService;
  private WxCpTpDefaultConfigImpl configStorage;

  @BeforeMethod
  public void setUp() {
    tpService = Mockito.spy(new WxCpTpServiceImpl());
    configStorage = new WxCpTpDefaultConfigImpl();
    tpService.setWxCpTpConfigStorage(configStorage);
  }

  @Test
  public void testGetRegisterInfo() throws WxErrorException {
    String resp = "{\n" +
      "  \"errcode\": 0,\n" +
      "  \"errmsg\": \"ok\",\n" +
      "  \"corpid\": \"wwddddccc7775555aaa\",\n" +
      "  \"contact_sync\": {\n" +
      "    \"access_token\": \"secret-sync-token\",\n" +
      "    \"expires_in\": 1800\n" +
      "  },\n" +
      "  \"auth_user_info\": {\n" +
      "    \"userid\": \"zhangshan\"\n" +
      "  },\n" +
      "  \"state\": \"TestState123\",\n" +
      "  \"template_id\": \"tpltest\"\n" +
      "}";
    Mockito.doReturn("provider-tok").when(tpService).getWxCpProviderToken();
    Mockito.doReturn(resp).when(tpService).post(
      Mockito.eq(configStorage.getApiUrl(GET_REGISTER_INFO) + "?provider_access_token=provider-tok"),
      Mockito.eq("{\"register_code\":\"reg123\"}"),
      Mockito.eq(true));

    WxCpTpRegisterInfo info = tpService.getRegisterInfo("reg123");
    Assert.assertEquals(info.getCorpId(), "wwddddccc7775555aaa");
    Assert.assertEquals(info.getContactSync().getAccessToken(), "secret-sync-token");
    Assert.assertEquals(info.getContactSync().getExpiresIn(), Integer.valueOf(1800));
    Assert.assertEquals(info.getAuthUserInfo().getUserId(), "zhangshan");
    Assert.assertEquals(info.getState(), "TestState123");
    Assert.assertEquals(info.getTemplateId(), "tpltest");
    // 校验 toString() 不会暴露通讯录迁移 access_token
    Assert.assertFalse(info.toString().contains("secret-sync-token"));
    Assert.assertFalse(info.getContactSync().toString().contains("secret-sync-token"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetRegisterInfoBlankCode() throws WxErrorException {
    tpService.getRegisterInfo(" ");
  }

  @Test
  public void testSetRegisterAgentScope() throws WxErrorException {
    String resp = "{\n" +
      "  \"errcode\": 0,\n" +
      "  \"errmsg\": \"ok\",\n" +
      "  \"invaliduser\": [\"u2\"],\n" +
      "  \"invalidparty\": [2],\n" +
      "  \"invalidtag\": [3]\n" +
      "}";
    WxCpTpAgentSetScopeRequest request = new WxCpTpAgentSetScopeRequest()
      .setAgentId(1001)
      .setAllowUser(Arrays.asList("u1", "u2"))
      .setAllowParty(Arrays.asList(1, 2))
      .setAllowTag(Arrays.asList(1, 3));

    Mockito.doReturn(resp).when(tpService).post(
      Mockito.eq(configStorage.getApiUrl(AGENT_SET_SCOPE) + "?access_token=sync_tok%2B1"),
      Mockito.eq(request.toJson()),
      Mockito.eq(true));

    WxCpTpAgentSetScopeResult result = tpService.setRegisterAgentScope("sync_tok+1", request);
    Assert.assertEquals(result.getInvalidUser(), Arrays.asList("u2"));
    Assert.assertEquals(result.getInvalidParty(), Arrays.asList(2));
    Assert.assertEquals(result.getInvalidTag(), Arrays.asList(3));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSetRegisterAgentScopeInvalidRequest() throws WxErrorException {
    tpService.setRegisterAgentScope("sync_tok", new WxCpTpAgentSetScopeRequest());
  }

  @Test
  public void testContactSyncSuccess() throws WxErrorException {
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(tpService).get(
      Mockito.eq(configStorage.getApiUrl(CONTACT_SYNC_SUCCESS) + "?access_token=sync_tok"),
      Mockito.isNull(),
      Mockito.eq(true));

    WxCpBaseResp resp = tpService.contactSyncSuccess("sync_tok");
    Assert.assertTrue(resp.success());
  }

  @Test
  public void testEnterRegisterPackageXml() {
    String xml = "<xml>\n" +
      "  <ServiceCorpId><![CDATA[wwddddccc7775555aab]]></ServiceCorpId>\n" +
      "  <InfoType><![CDATA[enter_register_package]]></InfoType>\n" +
      "  <TimeStamp>1671632600</TimeStamp>\n" +
      "  <AuthCorpId><![CDATA[wwddddccc7775555aaa]]></AuthCorpId>\n" +
      "  <AuthUserInfo><UserId><![CDATA[zhangshan]]></UserId></AuthUserInfo>\n" +
      "  <RegisterCode><![CDATA[pIKi3wRPNWCGF-YU5KWjD]]></RegisterCode>\n" +
      "  <State><![CDATA[state1]]></State>\n" +
      "  <TemplateId><![CDATA[tpl1test]]></TemplateId>\n" +
      "</xml>";
    WxCpTpXmlMessage message = WxCpTpXmlMessage.fromXml(xml);
    Assert.assertEquals(message.getInfoType(), WxCpTpConsts.InfoType.ENTER_REGISTER_PACKAGE);
    Assert.assertEquals(message.getAuthCorpId(), "wwddddccc7775555aaa");
    Assert.assertEquals(message.getAuthUserInfo().getUserId(), "zhangshan");
    Assert.assertEquals(message.getRegisterCode(), "pIKi3wRPNWCGF-YU5KWjD");
    Assert.assertEquals(message.getTemplateId(), "tpl1test");
  }
}
