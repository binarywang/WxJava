package com.github.binarywang.wxpay.service.impl;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalProfitSharingTest {

  @Test
  public void marksBeforePaymentInBothMerchantModes() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient(null);
    client.getGlobalProfitSharingService().mark("order-01", "sub");
    client.check("POST", "/v3/global/profit-sharing/transactions/mark",
      "{\"sub_mchid\":\"sub\",\"out_trade_no\":\"order-01\",\"currency\":\"CNY\"}");
    client.getGlobalProfitSharingService().mark("order-02", null);
    client.check("POST", "/v3/global/profit-sharing/transactions/mark",
      "{\"out_trade_no\":\"order-02\",\"currency\":\"CNY\"}");
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedJoddClient() {
    new WxPayServiceJoddHttpImpl().getGlobalProfitSharingService();
  }
}
