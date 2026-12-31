package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataRequest;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlRuleGetResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlRuleRequest;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlRuleResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpDeviceAuthInfoResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpDeviceCheckinDataResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpDeviceTemperatureDataResult;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpDeviceDataService;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.ADD_ACCESS_CONTROL_RULE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.DEL_ACCESS_CONTROL_RULE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.GET_ACCESS_CONTROL_RULE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.GET_AUTH_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.GET_CHECKIN_DATA;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.GET_TEMPERATURE_DATA;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.MOD_ACCESS_CONTROL_RULE;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 第三方智慧硬件新增接口与回调事件单元测试.
 */
public class WxCpTpDeviceDataExtendedTest {

  private WxCpTpServiceApacheHttpClientImpl tpService;
  private WxCpTpDefaultConfigImpl configStorage;
  private WxCpTpDeviceDataService deviceDataService;

  @BeforeMethod
  public void setUp() {
    tpService = Mockito.mock(WxCpTpServiceApacheHttpClientImpl.class);
    configStorage = new WxCpTpDefaultConfigImpl();
    configStorage.updateAccessToken("ww1", "corp_tok", 7200);
    Mockito.when(tpService.getWxCpTpConfigStorage()).thenReturn(configStorage);
    deviceDataService = new WxCpTpDeviceDataServiceImpl(tpService);
  }

  private String url(String path) {
    return configStorage.getApiUrl(path) + "?access_token=corp_tok";
  }

  private WxCpAccessControlDataRequest buildQuery() {
    return new WxCpAccessControlDataRequest()
      .setUserType(0)
      .setBeginTime(1662690000L)
      .setEndTime(1662700000L)
      .setDataFilterType(1)
      .setDeviceSnList(Collections.singletonList("SECRET_SN_1"))
      .setAgentId(10000L);
  }

  @Test
  public void testCheckinTemperatureAndAuthInfo() throws WxErrorException {
    Mockito.when(tpService.post(eq(url(GET_CHECKIN_DATA)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"c1\","
        + "\"checkindata\":{\"items\":[{\"open_userid\":\"SECRET_OU_1\",\"checkin_time\":1662697300,\"device_sn\":\"SECRET_SN_1\"}]}}");
    WxCpDeviceCheckinDataResult checkin = deviceDataService.getCheckinData(buildQuery(), "ww1");
    Assert.assertEquals(checkin.getCheckinData().getItems().get(0).getOpenUserId(), "SECRET_OU_1");
    Assert.assertFalse(checkin.toString().contains("SECRET_OU_1"));
    Assert.assertFalse(checkin.getCheckinData().getItems().get(0).toString().contains("SECRET_SN_1"));

    Mockito.when(tpService.post(eq(url(GET_TEMPERATURE_DATA)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"c2\","
        + "\"temperature_data\":{\"items\":[{\"open_userid\":\"SECRET_OU_2\",\"user_type\":0,\"timestamp\":1662697304,\"temperature\":\"36.7\",\"status\":0,\"device_sn\":\"SECRET_SN_2\"}]}}");
    WxCpDeviceTemperatureDataResult temp = deviceDataService.getTemperatureData(buildQuery(), "ww1");
    Assert.assertEquals(temp.getTemperatureData().getItems().get(0).getTemperature(), "36.7");
    Assert.assertFalse(temp.toString().contains("36.7"));
    Assert.assertFalse(temp.getTemperatureData().getItems().get(0).toString().contains("SECRET_OU_2"));
    Assert.assertFalse(temp.getTemperatureData().getItems().get(0).toString().contains("36.7"));

    Mockito.when(tpService.post(eq(url(GET_AUTH_INFO)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"device_list\":{\"item\":[{\"device_sn\":\"SECRET_SN_3\",\"remark_name\":\"SECRET_REMARK\",\"default_name\":\"Def\",\"model_name\":\"M1\",\"device_type\":1,\"device_ability\":5}]}}");
    WxCpDeviceAuthInfoResult authInfo = deviceDataService.getDeviceAuthInfo(10000L, "ww1");
    Assert.assertEquals(authInfo.getDeviceList().getItems().get(0).getDeviceAbility(), Integer.valueOf(5));
    Assert.assertFalse(authInfo.toString().contains("SECRET_SN_3"));
    Assert.assertFalse(authInfo.getDeviceList().getItems().get(0).toString().contains("SECRET_REMARK"));
  }

  @Test
  public void testAccessControlRulesCrud() throws WxErrorException {
    Mockito.when(tpService.post(eq(url(GET_ACCESS_CONTROL_RULE)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"pass_rule\":{\"items\":[{\"rule_id\":\"r1\",\"name\":\"n1\",\"rule_list\":[\"9:00-10:00 * * 1-5 *\"],\"effect_time\":1542874137,\"effect_open_userid_list\":[{\"open_userid\":\"SECRET_U1\",\"user_type\":0}]}]}}");
    WxCpAccessControlRuleGetResult getResult = deviceDataService.getAccessControlRule("SECRET_SN_1", "ww1");
    Assert.assertEquals(getResult.getPassRule().getItems().get(0).getRuleId(), "r1");
    Assert.assertFalse(getResult.toString().contains("SECRET_U1"));
    Assert.assertFalse(getResult.getPassRule().getItems().get(0).toString().contains("SECRET_U1"));

    WxCpAccessControlRuleRequest req = new WxCpAccessControlRuleRequest()
      .setDeviceSnList(Collections.singletonList("SECRET_SN_1"))
      .setRuleName("工作日门禁")
      .setPassRule(new WxCpAccessControlRuleRequest.PassRule()
        .setRuleList(Collections.singletonList("9:00-10:00 * * 1-5 *"))
        .setEffectOpenUserIdList(Collections.singletonList(
          new WxCpAccessControlRuleRequest.EffectOpenUser().setOpenUserId("SECRET_U1").setUserType(0))));
    Assert.assertFalse(req.toString().contains("SECRET_SN_1"));
    Assert.assertFalse(req.toString().contains("SECRET_U1"));

    Mockito.when(tpService.post(eq(url(ADD_ACCESS_CONTROL_RULE)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"rule_id\":\"r_new\",\"invalid_list\":[\"SECRET_INV\"]}");
    WxCpAccessControlRuleResult addRes = deviceDataService.addAccessControlRule(req, "ww1");
    Assert.assertEquals(addRes.getRuleId(), "r_new");
    Assert.assertFalse(addRes.toString().contains("SECRET_INV"));

    req.setRuleId("r_new");
    Mockito.when(tpService.post(eq(url(MOD_ACCESS_CONTROL_RULE)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"invalid_list\":[]}");
    WxCpAccessControlRuleResult modRes = deviceDataService.modAccessControlRule(req, "ww1");
    Assert.assertEquals(modRes.getErrcode(), Long.valueOf(0L));

    Mockito.when(tpService.post(eq(url(DEL_ACCESS_CONTROL_RULE)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxCpBaseResp delRes = deviceDataService.delAccessControlRule("r_new", "ww1");
    Assert.assertTrue(delRes.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectRuleWithoutPassAndRemoteRule() throws WxErrorException {
    deviceDataService.addAccessControlRule(new WxCpAccessControlRuleRequest()
      .setDeviceSnList(Collections.singletonList("SN1"))
      .setRuleName("empty"), "ww1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectModRuleWithoutRuleId() throws WxErrorException {
    deviceDataService.modAccessControlRule(new WxCpAccessControlRuleRequest()
      .setDeviceSnList(Collections.singletonList("SN1"))
      .setRuleName("mod")
      .setPassRule(new WxCpAccessControlRuleRequest.PassRule()), "ww1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankRuleIdOnDelete() throws WxErrorException {
    deviceDataService.delAccessControlRule(" ", "ww1");
  }

  @Test
  public void testSanitizeException() throws WxErrorException {
    Mockito.when(tpService.post(eq(url(GET_AUTH_INFO)), anyString(), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(60020).errorMsg("SECRET_DEVICE_ERR").build()));
    try {
      deviceDataService.getDeviceAuthInfo(10000L, "ww1");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 60020);
      Assert.assertFalse(e.getMessage().contains("SECRET_DEVICE_ERR"));
    }
  }

  @Test
  public void testDeviceCallbacksXmlAndRedaction() {
    String authChangeXml = "<xml>\n" +
      "  <SuiteId><![CDATA[wwSuite]]></SuiteId>\n" +
      "  <AuthCorpId><![CDATA[wwCorp]]></AuthCorpId>\n" +
      "  <InfoType><![CDATA[device_data_auth_change]]></InfoType>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "  <AgentID>1000001</AgentID>\n" +
      "</xml>";
    WxCpTpXmlMessage authMsg = WxCpTpXmlMessage.fromXml(authChangeXml);
    Assert.assertEquals(authMsg.getInfoType(), WxCpTpConsts.InfoType.DEVICE_DATA_AUTH_CHANGE);
    Assert.assertEquals(authMsg.getAgentID(), Integer.valueOf(1000001));

    String checkinXml = "<xml>\n" +
      "  <ToUserName><![CDATA[wwCorp]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[sys]]></FromUserName>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[device_checkin_data_report]]></Event>\n" +
      "  <TimeStamp>1673943021</TimeStamp>\n" +
      "  <CheckInDataList><Item><OpenUserId><![CDATA[SECRET_OU_CHK]]></OpenUserId><UserType>0</UserType><CheckinTime>1673943020</CheckinTime></Item></CheckInDataList>\n" +
      "  <DeviceSn><![CDATA[SECRET_SN_CHK]]></DeviceSn>\n" +
      "</xml>";
    WxCpTpXmlMessage checkinMsg = WxCpTpXmlMessage.fromXml(checkinXml);
    Assert.assertEquals(checkinMsg.getEvent(), WxCpConsts.EventType.DEVICE_CHECKIN_DATA_REPORT);
    Assert.assertEquals(checkinMsg.getDeviceSn(), "SECRET_SN_CHK");
    Assert.assertEquals(checkinMsg.getDeviceCheckInDataList().getItems().get(0).getOpenUserId(), "SECRET_OU_CHK");
    Assert.assertFalse(checkinMsg.toString().contains("SECRET_OU_CHK"));
    Assert.assertFalse(checkinMsg.toString().contains("SECRET_SN_CHK"));

    String accessXml = "<xml>\n" +
      "  <ToUserName><![CDATA[wwCorp]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[sys]]></FromUserName>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[device_accesscontrol_data_report]]></Event>\n" +
      "  <TimeStamp>1673943183</TimeStamp>\n" +
      "  <AccessDataList><Item><OpenUserId><![CDATA[SECRET_OU_ACC]]></OpenUserId><UserType>0</UserType><TimeStamp>1673943181</TimeStamp><PassType>1</PassType><PassMethod>1</PassMethod></Item></AccessDataList>\n" +
      "  <DeviceSn><![CDATA[SECRET_SN_ACC]]></DeviceSn>\n" +
      "</xml>";
    WxCpTpXmlMessage accessMsg = WxCpTpXmlMessage.fromXml(accessXml);
    Assert.assertEquals(accessMsg.getEvent(), WxCpConsts.EventType.DEVICE_ACCESSCONTROL_DATA_REPORT);
    Assert.assertEquals(accessMsg.getDeviceAccessDataList().getItems().get(0).getPassMethod(), Integer.valueOf(1));
    Assert.assertFalse(accessMsg.toString().contains("SECRET_OU_ACC"));

    String tempXml = "<xml>\n" +
      "  <ToUserName><![CDATA[wwCorp]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[sys]]></FromUserName>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[device_temperature_data_report]]></Event>\n" +
      "  <TimeStamp>1673943402</TimeStamp>\n" +
      "  <TemperatureDataList><Item><OpenUserId><![CDATA[SECRET_OU_TMP]]></OpenUserId><UserType>0</UserType><TimeStamp>1673943402</TimeStamp><Temperature><![CDATA[36.7]]></Temperature><Status>0</Status></Item></TemperatureDataList>\n" +
      "  <DeviceSn><![CDATA[SECRET_SN_TMP]]></DeviceSn>\n" +
      "</xml>";
    WxCpTpXmlMessage tempMsg = WxCpTpXmlMessage.fromXml(tempXml);
    Assert.assertEquals(tempMsg.getEvent(), WxCpConsts.EventType.DEVICE_TEMPERATURE_DATA_REPORT);
    Assert.assertEquals(tempMsg.getDeviceTemperatureDataList().getItems().get(0).getTemperature(), "36.7");
    Assert.assertFalse(tempMsg.toString().contains("SECRET_OU_TMP"));
    Assert.assertFalse(tempMsg.toString().contains("36.7"));
  }
}
