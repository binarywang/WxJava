package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpCityService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.cityservice.WxMpCityServiceSendChannelMsgRequest;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.fail;

/**
 * 城市服务与微信就医助手接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxMpCityServiceImplTest {

  private WxMpService mockMpServiceWithAppId(String appId) {
    WxMpService mpService = mock(WxMpService.class);
    WxMpConfigStorage config = mock(WxMpConfigStorage.class);
    when(config.getAppId()).thenReturn(appId);
    when(mpService.getWxMpConfigStorage()).thenReturn(config);
    return mpService;
  }

  @Test
  public void testServiceGetterIsThreadSafeSingletonOnBaseService() {
    WxMpServiceHttpClientImpl service = new WxMpServiceHttpClientImpl();
    WxMpCityService first = service.getCityService();
    WxMpCityService second = service.getCityService();
    assertNotNull(first);
    assertSame(first, second);
  }

  @Test
  public void testSendChannelMsgAutoFillsAppIdAndBusinessId() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx23dde3xd34569cba");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMpCityService cityService = new WxMpCityServiceImpl(mpService);
    WxMpCityServiceSendChannelMsgRequest request = WxMpCityServiceSendChannelMsgRequest.builder()
      .status(1501001)
      .openId("oMedicalSecretOpenId")
      .orderId("order_123456")
      .msgId("msg_0001")
      .businessId(null)
      .businessInfo(WxMpCityServiceSendChannelMsgRequest.BusinessInfo.builder()
        .patHospitalId("CARD_998877")
        .patName("李*龙")
        .docName("王小二")
        .departmentName("门诊3楼五官科")
        .departmentLocation("A栋3楼")
        .appointmentTime("2023-06-07 10:30-11:00")
        .memo("请携带身份证")
        .redirectPage(WxMpCityServiceSendChannelMsgRequest.RedirectPage.builder()
          .pageType("web")
          .url("https://hospital.example.com/guahao?order_id=order1")
          .build())
        .elderRedirectPage(WxMpCityServiceSendChannelMsgRequest.RedirectPage.builder()
          .pageType("mini_program")
          .appId("wx_miniapp_id")
          .fullpath("/pages/elder/detail?id=1")
          .build())
        .build())
      .build();

    assertFalse(request.toString().contains("oMedicalSecretOpenId"));
    assertFalse(request.toString().contains("CARD_998877"));
    assertFalse(request.toString().contains("李*龙"));

    cityService.sendChannelMsg(request);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/cityservice/sendchannelmsg");
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("status").getAsInt(), 1501001);
    assertEquals(sent.get("open_id").getAsString(), "oMedicalSecretOpenId");
    assertEquals(sent.get("order_id").getAsString(), "order_123456");
    assertEquals(sent.get("msg_id").getAsString(), "msg_0001");
    assertEquals(sent.get("app_id").getAsString(), "wx23dde3xd34569cba");
    assertEquals(sent.get("business_id").getAsInt(), 150);
    assertNull(request.getAppId());

    JsonObject sentBiz = sent.getAsJsonObject("business_info");
    assertEquals(sentBiz.get("pat_hospital_id").getAsString(), "CARD_998877");
    assertEquals(sentBiz.get("pat_name").getAsString(), "李*龙");
    assertEquals(sentBiz.getAsJsonObject("redirect_page").get("page_type").getAsString(), "web");
    assertEquals(sentBiz.getAsJsonObject("elder_redirect_page").get("page_type").getAsString(), "mini_program");
  }

  @Test
  public void testSendChannelMsgSanitizesFailure() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx23dde3xd34569cba");
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "invalid open_id=oMedicalSecretOpenId")));

    WxMpCityService cityService = new WxMpCityServiceImpl(mpService);
    WxMpCityServiceSendChannelMsgRequest request = WxMpCityServiceSendChannelMsgRequest.builder()
      .status(1501001)
      .openId("oMedicalSecretOpenId")
      .orderId("order_1")
      .msgId("msg_1")
      .build();

    try {
      cityService.sendChannelMsg(request);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("oMedicalSecretOpenId"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSendChannelMsgRejectsInvalidBusinessId() throws WxErrorException {
    WxMpCityService cityService = new WxMpCityServiceImpl(mockMpServiceWithAppId("wx123"));
    cityService.sendChannelMsg(WxMpCityServiceSendChannelMsgRequest.builder()
      .status(1501001)
      .openId("o1")
      .orderId("ord1")
      .msgId("m1")
      .businessId(999)
      .build());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSendChannelMsgRejectsInvalidRedirectPage() throws WxErrorException {
    WxMpCityService cityService = new WxMpCityServiceImpl(mockMpServiceWithAppId("wx123"));
    cityService.sendChannelMsg(WxMpCityServiceSendChannelMsgRequest.builder()
      .status(1501001)
      .openId("o1")
      .orderId("ord1")
      .msgId("m1")
      .businessInfo(WxMpCityServiceSendChannelMsgRequest.BusinessInfo.builder()
        .patHospitalId("H1")
        .patName("张*")
        .departmentName("内科")
        .appointmentTime("2026-01-01 09:00-09:30")
        .redirectPage(WxMpCityServiceSendChannelMsgRequest.RedirectPage.builder()
          .pageType("web")
          .build())
        .build())
      .build());
  }

  @Test
  public void testSendChannelMsgAllowsOtherStatusWithoutAppointmentFields() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx23dde3xd34569cba");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMpCityService cityService = new WxMpCityServiceImpl(mpService);
    cityService.sendChannelMsg(WxMpCityServiceSendChannelMsgRequest.builder()
      .status(1501002)
      .openId("oMedicalOtherOpenId")
      .orderId("order_1501002")
      .msgId("msg_0002")
      .businessInfo(WxMpCityServiceSendChannelMsgRequest.BusinessInfo.builder()
        .memo("已取号")
        .build())
      .build());

    verify(mpService).post(any(WxMpApiUrl.class), anyString());
  }
}
