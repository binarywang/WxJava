package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalTransactionResult;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalTransactionTest {

  @Test
  public void queriesGlobalOrderWithProviderAndSubMerchant() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"0001\",\"sub_mchid\":\"sub\","
      + "\"payer\":{\"sub_openid\":\"user\"},\"amount\":{\"total\":900,\"currency\":\"HKD\","
      + "\"exchange_rate\":{\"type\":\"SETTLEMENT_RATE\",\"rate\":123456789}},\"promotion_detail\":[{"
      + "\"wechatpay_contribute_amount\":10,\"goods_detail\":[{\"discount_amount\":8}]}]}");
    GlobalTransactionResult result = client.getGlobalTransactionService().queryOrder("0001", "sub");
    client.check("GET", "/v3/global/transactions/id/0001?sp_mchid=merchant&sub_mchid=sub", null);
    assertEquals(result.getId(), "0001");
    assertEquals(result.getPayer().getSubOpenId(), "user");
    assertEquals(result.getAmount().getExchangeRate().getRate().longValue(), 123456789L);
    assertEquals(result.getPromotionDetail().get(0).getWechatpayContributeAmount().longValue(), 10L);
    assertEquals(result.getPromotionDetail().get(0).getGoodsDetail().get(0).getDiscountAmount().longValue(), 8L);
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedJoddClient() {
    new WxPayServiceJoddHttpImpl().getGlobalTransactionService();
  }

  @Test
  public void queriesMerchantNumberInDirectMode() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"out_trade_no\":\"order\",\"trade_state\":\"NOTPAY\"}");
    GlobalTransactionResult result = client.getGlobalTransactionService().queryOrderByOutTradeNo("a/b", null);
    client.check("GET", "/v3/global/transactions/out-trade-no/a%2Fb?mchid=merchant", null);
    assertEquals(result.getTradeState(), "NOTPAY");
    assertNull(result.getAmount());
  }

  @Test
  public void closesUnpaidOrderWithoutQueryString() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("");
    client.getGlobalTransactionService().closeOrder("001", "sub");
    client.check("POST", "/v3/global/transactions/out-trade-no/001/close",
      "{\"sp_mchid\":\"merchant\",\"sub_mchid\":\"sub\"}");
    client.getGlobalTransactionService().closeOrder("002", null);
    client.check("POST", "/v3/global/transactions/out-trade-no/002/close", "{\"mchid\":\"merchant\"}");
  }
}
