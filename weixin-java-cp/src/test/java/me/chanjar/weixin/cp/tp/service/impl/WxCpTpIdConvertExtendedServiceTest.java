package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpTpConvertTmpExternalUserIdResult;
import me.chanjar.weixin.cp.bean.WxCpTpMassCallTicketResp;
import me.chanjar.weixin.cp.bean.WxCpTpOpenidMigrationResp;
import me.chanjar.weixin.cp.bean.WxCpTpUnionidToExternalUseridResult;
import me.chanjar.weixin.cp.bean.external.WxCpNewExternalUserIdList;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpIdConvertService;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 第三方应用账号 ID 转换与迁移接口单元测试.
 */
public class WxCpTpIdConvertExtendedServiceTest {

  private WxCpTpServiceApacheHttpClientImpl tpService;
  private WxCpTpDefaultConfigImpl configStorage;
  private WxCpTpIdConvertService idConvertService;

  @BeforeMethod
  public void setUp() throws WxErrorException {
    tpService = Mockito.mock(WxCpTpServiceApacheHttpClientImpl.class);
    configStorage = new WxCpTpDefaultConfigImpl();
    configStorage.updateAccessToken("ww1", "corp_tok", 7200);
    Mockito.when(tpService.getWxCpTpConfigStorage()).thenReturn(configStorage);
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn("provider_tok");
    idConvertService = new WxCpTpIdConvertServiceImpl(tpService);
  }

  private String corpUrl(String path) {
    return configStorage.getApiUrl(path) + "?access_token=corp_tok";
  }

  private String providerUrl(String path) {
    return configStorage.getApiUrl(path) + "?provider_access_token=provider_tok";
  }

  @Test
  public void testMassCallTicketAndUnionidWithTicket() throws WxErrorException {
    Mockito.when(tpService.get(eq(corpUrl(WxCpApiPathConsts.IdConvert.APPLY_MASS_CALL_TICKET)), Mockito.isNull(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"mass_call_ticket\":\"SECRET_MASS_TICKET\"}");
    WxCpTpMassCallTicketResp ticketResp = idConvertService.applyMassCallTicket("ww1");
    Assert.assertEquals(ticketResp.getMassCallTicket(), "SECRET_MASS_TICKET");
    Assert.assertFalse(ticketResp.toString().contains("SECRET_MASS_TICKET"));

    Mockito.when(tpService.post(eq(corpUrl(WxCpApiPathConsts.IdConvert.UNION_ID_TO_EXTERNAL_USER_ID)),
      Mockito.contains("SECRET_MASS_TICKET"), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"external_userid\":\"ext_u1\"}");
    WxCpTpUnionidToExternalUseridResult result = idConvertService.unionidToExternalUserid(
      "ww1", "u_1", "o_1", 1, "SECRET_MASS_TICKET");
    Assert.assertEquals(result.getExternalUserid(), "ext_u1");
  }

  @Test
  public void testIdMigrationApisAndCallbackXml() throws WxErrorException {
    Mockito.when(tpService.post(eq(providerUrl(WxCpApiPathConsts.IdConvert.FINISH_EXTERNAL_USERID_MIGRATION)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(idConvertService.finishExternalUseridMigration("ww1").success());

    Mockito.when(tpService.post(eq(corpUrl(WxCpApiPathConsts.IdConvert.GET_OPENID_MIGRATION)), eq("{}"), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"\",\"migration_info\":[{\"openid_type\":1,\"status\":0},{\"openid_type\":3,\"status\":1}]}");
    WxCpTpOpenidMigrationResp migrationResp = idConvertService.getOpenidMigration("ww1");
    Assert.assertEquals(migrationResp.getMigrationInfo().size(), 2);
    Assert.assertEquals(migrationResp.getMigrationInfo().get(1).getStatus(), Integer.valueOf(1));

    Mockito.when(tpService.post(eq(providerUrl(WxCpApiPathConsts.IdConvert.FINISH_OPENID_MIGRATION)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(idConvertService.finishOpenidMigration("ww1", Arrays.asList(1, 3)).success());

    String xml = "<xml>\n" +
      "  <AuthCorpId><![CDATA[ww1]]></AuthCorpId>\n" +
      "  <InfoType><![CDATA[agree_external_userid_migration]]></InfoType>\n" +
      "  <ServiceCorpId><![CDATA[ww_srv]]></ServiceCorpId>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "</xml>";
    WxCpTpXmlMessage msg = WxCpTpXmlMessage.fromXml(xml);
    Assert.assertEquals(msg.getInfoType(), WxCpTpConsts.InfoType.AGREE_EXTERNAL_USERID_MIGRATION);
    Assert.assertEquals(msg.getAuthCorpId(), "ww1");
    Assert.assertEquals(msg.getServiceCorpId(), "ww_srv");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectEmptyOpenidTypes() throws WxErrorException {
    idConvertService.finishOpenidMigration("ww1", Arrays.asList());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankUnionidInMassCallConvert() throws WxErrorException {
    idConvertService.unionidToExternalUserid("ww1", " ", "o_1", 1, "ticket_1");
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testRejectBlankProviderTokenInIdConvert() throws WxErrorException {
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn(" ");
    idConvertService.finishExternalUseridMigration("ww1");
  }

  @Test
  public void testSanitizeExceptionInApplyMassCallTicket() throws WxErrorException {
    Mockito.when(tpService.get(eq(corpUrl(WxCpApiPathConsts.IdConvert.APPLY_MASS_CALL_TICKET)), Mockito.isNull(), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(48002).errorMsg("SECRET_TICKET_ERR").build()));
    try {
      idConvertService.applyMassCallTicket("ww1");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 48002);
      Assert.assertFalse(e.getMessage().contains("SECRET_TICKET_ERR"));
    }
  }

  @Test
  public void testFinishOpenidMigrationWithAgentId() throws WxErrorException {
    Mockito.when(tpService.post(eq(providerUrl(WxCpApiPathConsts.IdConvert.FINISH_OPENID_MIGRATION)),
      eq("{\"corpid\":\"ww1\",\"agentid\":1000012,\"openid_type\":[1,3]}"), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(idConvertService.finishOpenidMigration("ww1", 1000012, Arrays.asList(1, 3)).success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidAgentIdInFinishOpenidMigration() throws WxErrorException {
    idConvertService.finishOpenidMigration("ww1", 0, Collections.singletonList(1));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectNullElementInFinishOpenidMigration() throws WxErrorException {
    idConvertService.finishOpenidMigration("ww1", 1000012, Arrays.asList(1, null));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectNonPositiveElementInFinishOpenidMigration() throws WxErrorException {
    idConvertService.finishOpenidMigration("ww1", 1000012, Collections.singletonList(0));
  }

  @Test
  public void testSanitizeExceptionInFinishOpenidMigrationAndGetNewExternalUserId() throws WxErrorException {
    Mockito.when(tpService.post(eq(providerUrl(WxCpApiPathConsts.IdConvert.FINISH_OPENID_MIGRATION)),
      anyString(), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40014).errorMsg("SECRET_MIGRATE_ERR").build()));
    try {
      idConvertService.finishOpenidMigration("ww1", 1000012, Collections.singletonList(1));
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 40014);
      Assert.assertFalse(e.getMessage().contains("SECRET_MIGRATE_ERR"));
    }

    String newExtUrl = corpUrl(WxCpApiPathConsts.IdConvert.GET_NEW_EXTERNAL_USERID);
    Mockito.when(tpService.post(eq(newExtUrl), anyString(), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(48002).errorMsg("SECRET_NEW_EXT_ERR").build()));
    try {
      idConvertService.getNewExternalUserId("ww1", "OLD_1");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 48002);
      Assert.assertFalse(e.getMessage().contains("SECRET_NEW_EXT_ERR"));
    }
  }

  @Test
  public void testConvertTmpExternalUserIdDeserializationAndRedaction() throws WxErrorException {
    String url = corpUrl(WxCpApiPathConsts.IdConvert.CONVERT_TMP_EXTERNAL_USER_ID);
    Mockito.when(tpService.post(eq(url),
      eq("{\"business_type\":3,\"user_type\":1,\"tmp_external_userid_list\":[\"SECRET_TMP_1\",\"SECRET_TMP_BAD\"]}"),
      eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"results\":[{\"tmp_external_userid\":\"SECRET_TMP_1\",\"external_userid\":\"SECRET_EXT_1\","
        + "\"corpid\":\"SECRET_CORP_1\",\"userid\":\"SECRET_USER_1\"}],"
        + "\"invalid_tmp_external_userid_list\":[\"SECRET_TMP_BAD\"]}");

    WxCpTpConvertTmpExternalUserIdResult res = idConvertService.convertTmpExternalUserId(
      "ww1", 3, 1, "SECRET_TMP_1", "SECRET_TMP_BAD");
    Assert.assertEquals(res.getResults().size(), 1);
    Assert.assertEquals(res.getResults().get(0).getTmpExternalUserId(), "SECRET_TMP_1");
    Assert.assertEquals(res.getResults().get(0).getExternalUserId(), "SECRET_EXT_1");
    Assert.assertEquals(res.getResults().get(0).getCorpId(), "SECRET_CORP_1");
    Assert.assertEquals(res.getResults().get(0).getUserId(), "SECRET_USER_1");
    Assert.assertEquals(res.getInvalidTmpExternalUserIdList(), Collections.singletonList("SECRET_TMP_BAD"));

    String outerStr = res.toString();
    String itemStr = res.getResults().get(0).toString();
    Assert.assertFalse(outerStr.contains("SECRET_TMP_1"));
    Assert.assertFalse(outerStr.contains("SECRET_EXT_1"));
    Assert.assertFalse(outerStr.contains("SECRET_TMP_BAD"));
    Assert.assertFalse(itemStr.contains("SECRET_TMP_1"));
    Assert.assertFalse(itemStr.contains("SECRET_EXT_1"));
    Assert.assertFalse(itemStr.contains("SECRET_CORP_1"));
    Assert.assertFalse(itemStr.contains("SECRET_USER_1"));
  }

  @Test
  public void testGetNewExternalUserIdAndGroupChatNewExternalUserId() throws WxErrorException {
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/get_new_external_userid"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/groupchat/get_new_external_userid"));

    String newExtUrl = corpUrl(WxCpApiPathConsts.IdConvert.GET_NEW_EXTERNAL_USERID);
    Mockito.when(tpService.post(eq(newExtUrl),
      eq("{\"external_userid_list\":[\"OLD_1\",\"OLD_2\"]}"), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"items\":["
        + "{\"external_userid\":\"OLD_1\",\"new_external_userid\":\"NEW_1\"}]}");
    WxCpNewExternalUserIdList newExtRes = idConvertService.getNewExternalUserId("ww1", "OLD_1", "OLD_2");
    Assert.assertEquals(newExtRes.getItems().size(), 1);
    Assert.assertEquals(newExtRes.getItems().get(0).getNewExternalUserId(), "NEW_1");
    Assert.assertFalse(newExtRes.toString().contains("OLD_1"));
    Assert.assertFalse(newExtRes.getItems().get(0).toString().contains("NEW_1"));

    String groupExtUrl = corpUrl(WxCpApiPathConsts.IdConvert.GROUPCHAT_GET_NEW_EXTERNAL_USERID);
    Mockito.when(tpService.post(eq(groupExtUrl),
      eq("{\"chat_id\":\"wr_c1\",\"external_userid_list\":[\"OLD_G1\"]}"), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"items\":["
        + "{\"external_userid\":\"OLD_G1\",\"new_external_userid\":\"NEW_G1\"}]}");
    WxCpNewExternalUserIdList groupRes = idConvertService.getGroupChatNewExternalUserId("ww1", "wr_c1", "OLD_G1");
    Assert.assertEquals(groupRes.getItems().size(), 1);
    Assert.assertEquals(groupRes.getItems().get(0).getNewExternalUserId(), "NEW_G1");

    Mockito.when(tpService.post(eq(groupExtUrl), anyString(), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(48002).errorMsg("SECRET_CHAT_ERR").build()));
    try {
      idConvertService.getGroupChatNewExternalUserId("ww1", "wr_c1", "OLD_G2");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 48002);
      Assert.assertFalse(e.getMessage().contains("SECRET_CHAT_ERR"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankElementInGroupChatNewExternalUserId() throws WxErrorException {
    idConvertService.getGroupChatNewExternalUserId("ww1", "wr_c1", " ");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectTooManyIdsInNewExternalUserId() throws WxErrorException {
    String[] tooMany = new String[1001];
    Arrays.fill(tooMany, "ext_1");
    idConvertService.getNewExternalUserId("ww1", tooMany);
  }

  @Test
  public void testUnionidToExternalUserid4ArgsAndTmpValidationAndSanitize() throws WxErrorException {
    String unionUrl = corpUrl(WxCpApiPathConsts.IdConvert.UNION_ID_TO_EXTERNAL_USER_ID);
    Mockito.when(tpService.post(eq(unionUrl),
      eq("{\"unionid\":\"u_4\",\"openid\":\"o_4\",\"subject_type\":0}"), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"external_userid\":\"ext_4\"}");
    WxCpTpUnionidToExternalUseridResult fourArgRes = idConvertService.unionidToExternalUserid(
      "ww1", "u_4", "o_4", 0);
    Assert.assertEquals(fourArgRes.getExternalUserid(), "ext_4");

    Mockito.when(tpService.post(eq(unionUrl),
      eq("{\"unionid\":\"u_err\",\"openid\":\"o_err\"}"), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(48002).errorMsg("SECRET_UNION_ERR").build()));
    try {
      idConvertService.unionidToExternalUserid("ww1", "u_err", "o_err", null);
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 48002);
      Assert.assertFalse(e.getMessage().contains("SECRET_UNION_ERR"));
    }

    try {
      idConvertService.unionidToExternalUserid("ww1", " ", "o_4", 0);
      Assert.fail("预期应拒绝空 unionid");
    } catch (IllegalArgumentException expected) {
    }

    try {
      idConvertService.convertTmpExternalUserId("ww1", 3, 1);
      Assert.fail("预期应拒绝空 tmpExternalUserIdList");
    } catch (IllegalArgumentException expected) {
    }

    try {
      idConvertService.convertTmpExternalUserId("ww1", 3, 1, "tmp_1", " ");
      Assert.fail("预期应拒绝包含空元素的 tmpExternalUserIdList");
    } catch (IllegalArgumentException expected) {
    }

    String tmpUrl = corpUrl(WxCpApiPathConsts.IdConvert.CONVERT_TMP_EXTERNAL_USER_ID);
    Mockito.when(tpService.post(eq(tmpUrl),
      eq("{\"business_type\":3,\"user_type\":1,\"tmp_external_userid_list\":[\"tmp_err\"]}"), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(48002).errorMsg("SECRET_TMP_ERR").build()));
    try {
      idConvertService.convertTmpExternalUserId("ww1", 3, 1, "tmp_err");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 48002);
      Assert.assertFalse(e.getMessage().contains("SECRET_TMP_ERR"));
    }
  }
}
