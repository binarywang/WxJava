package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalPapayContract;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalPapayContractTest {

  @Test
  public void queriesByEncodedContractId() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"mchid\":\"merchant\",\"contract_id\":\"1/2\","
      + "\"out_contract_code\":\"code\",\"plan_id\":9,\"state\":\"SIGNED\",\"openid\":\"user\","
      + "\"signed_time\":\"2026-01-01T00:00:00+08:00\"}");
    GlobalPapayContract contract = client.getGlobalPapayService().queryContract("1/2", null);
    client.check("GET", "/v3/global/papay/contracts/1%2F2?appid=configured", null);
    assertEquals(contract.getContractId(), "1/2");
    assertEquals(contract.getOutContractCode(), "code");
    assertEquals(contract.getPlanId().intValue(), 9);
    assertEquals(contract.getOpenId(), "user");
    assertEquals(contract.getState(), "SIGNED");
    assertEquals(contract.getSignedTime(), "2026-01-01T00:00:00+08:00");
  }
}
