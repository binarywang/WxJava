package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalPapayContract;
import com.github.binarywang.wxpay.bean.global.GlobalPapayMerchant;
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

  @Test
  public void queriesPartnerByCodeAndPlan() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"sp_mchid\":\"provider\",\"sub_mchid\":\"sub\","
      + "\"state\":\"TERMINATED\",\"termination_mode\":\"USER\",\"termination_note\":\"解约\"}");
    GlobalPapayMerchant merchant = new GlobalPapayMerchant().setAppId("unused").setSubMchId("sub")
      .setSpAppId("a+b").setSubAppId("child&1");
    GlobalPapayContract contract = client.getGlobalPapayService().queryContractByCode("a +#?", 7, merchant);
    client.check("GET", "/v3/global/papay/contracts/out-contract-code/a%20%2B%23%3F"
      + "?sp_appid=a%2Bb&sub_mchid=sub&sub_appid=child%261&plan_id=7", null);
    assertEquals(contract.getSubMchId(), "sub");
    assertEquals(contract.getSpMchId(), "provider");
    assertEquals(contract.getTerminationMode(), "USER");
    assertEquals(contract.getTerminationNote(), "解约");
    assertEquals(merchant.getAppId(), "unused");
  }

  @Test
  public void terminatesWithRequiredNoteAndNoResponseBody() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("");
    client.getGlobalPapayService().terminateContract("01+2", "解约", new GlobalPapayMerchant().setSubMchId("sub"));
    client.check("POST", "/v3/global/papay/contracts/01%2B2/terminate",
      "{\"sp_appid\":\"configured\",\"sub_mchid\":\"sub\",\"termination_note\":\"解约\"}");
  }
}
