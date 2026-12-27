package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalPapaySignRequest;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalPapaySignTest {
  private static final String COMMON = "{\"plan_id\":23,\"out_contract_code\":\"c1\",\"user_display_name\":\"姓名\","
    + "\"success_notify_url\":\"https://example.org/notify\",";

  private GlobalPapaySignRequest request() {
    return new GlobalPapaySignRequest().setPlanId(23).setOutContractCode("c1").setUserDisplayName("姓名")
      .setSuccessNotifyUrl("https://example.org/notify");
  }

  @Test
  public void miniProgramUsesDirectAppAndLeavesInputUntouched() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"session_id\":\"00123\"}");
    GlobalPapaySignRequest request = request().setSpAppId("unused").setSubAppId("unused")
      .setOpenId("open").setUserClientIp("192.0.2.1").setReturnUrl("unused");
    assertEquals(client.getGlobalPapayService().preSignMiniProgram(request).getSessionId(), "00123");
    client.check("POST", "/v3/global/papay/contracts/miniprogram-pre-entrust-sign",
      COMMON + "\"appid\":\"configured\",\"openid\":\"open\",\"user_client_ip\":\"192.0.2.1\"}");
    assertNull(request.getAppId());
    assertEquals(request.getSubAppId(), "unused");
    assertEquals(request.getReturnUrl(), "unused");
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedJoddClient() {
    new WxPayServiceJoddHttpImpl().getGlobalPapayService();
  }

  @Test
  public void h5SendsPartnerAndRedirectSettings() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"sign_url\":\"https://example.org/h5\"}");
    GlobalPapaySignRequest request = request().setAppId("unused").setSubMchId("sub").setSubAppId("child")
      .setReturnAppId("back").setReturnUrl("https://example.org/done").setOpenId("unused").setUserClientIp("192.0.2.2");
    assertEquals(client.getGlobalPapayService().preSignH5(request).getSignUrl(), "https://example.org/h5");
    client.check("POST", "/v3/global/papay/contracts/h5-pre-entrust-sign",
      COMMON + "\"sp_appid\":\"configured\",\"sub_mchid\":\"sub\",\"sub_appid\":\"child\",\"user_client_ip\":\"192.0.2.2\","
        + "\"return_appid\":\"back\",\"return_url\":\"https://example.org/done\"}");
    assertEquals(request.getAppId(), "unused");
  }

  @Test
  public void jsapiUsesConfiguredGatewayAndExplicitApp() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"sign_url\":\"https://example.org/js\"}");
    client.getConfig().setApiHostUrl("https://proxy.test/");
    client.getConfig().setApiHostUrlPath("/gateway/");
    GlobalPapaySignRequest request = request().setAppId("app").setOpenId("u").setUserClientIp("unused")
      .setReturnUrl("https://example.org/done").setExpiredTime("2027-01-01T12:00:00+08:00");
    assertEquals(client.getGlobalPapayService().preSignJsapi(request).getSignUrl(), "https://example.org/js");
    client.check("POST", "https://proxy.test/gateway/v3/global/papay/contracts/jsapi-pre-entrust-sign",
      COMMON + "\"appid\":\"app\",\"openid\":\"u\",\"return_url\":\"https://example.org/done\","
        + "\"expired_time\":\"2027-01-01T12:00:00+08:00\"}");
  }

  @Test
  public void webReadsDisplayPageInsteadOfSignUrl() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"show_code_url\":\"https://example.org/show\"}");
    GlobalPapaySignRequest request = request().setSpAppId("provider").setSubMchId("sub")
      .setOpenId("unused").setUserClientIp("unused").setReturnAppId("unused").setReturnUrl("https://example.org");
    assertEquals(client.getGlobalPapayService().preSignWeb(request).getShowCodeUrl(), "https://example.org/show");
    client.check("POST", "/v3/global/papay/contracts/web-pre-entrust-sign",
      COMMON + "\"sp_appid\":\"provider\",\"sub_mchid\":\"sub\",\"return_url\":\"https://example.org\"}");
  }

  @Test
  public void appReadsSessionWithoutOpenId() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"session_id\":\"session\"}");
    assertEquals(client.getGlobalPapayService().preSignApp(request()).getSessionId(), "session");
    client.check("POST", "/v3/global/papay/contracts/app-pre-entrust-sign", COMMON + "\"appid\":\"configured\"}");
  }
}
