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
}
