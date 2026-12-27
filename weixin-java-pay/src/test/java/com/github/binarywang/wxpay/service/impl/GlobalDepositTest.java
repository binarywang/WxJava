package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalDepositOrder;
import com.github.binarywang.wxpay.bean.global.GlobalDepositResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalDepositTest {
  private GlobalDepositOrder order() {
    return new GlobalDepositOrder().setOutTradeNo("order/+").setSubMchId("sub");
  }

  @Test
  public void consumesWithStringAmountAndReturnsPendingState() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"consumption_state\":\"SETTLING\","
      + "\"total_amount\":\"10000\",\"total_amount_currency\":\"HKD\","
      + "\"transaction_id\":\"001\",\"out_trade_no\":\"order/+\",\"success_time\":\"2026-03-01T10:00:00+08:00\"}");
    GlobalDepositOrder order = order();
    GlobalDepositResult result = client.getGlobalTransactionService().consumeDeposit(order, "950", "HKD");
    client.check("POST", "/v3/global/settle/deposit-orders/order%2F%2B/consume",
      "{\"sp_appid\":\"configured\",\"sub_mchid\":\"sub\",\"consume_amount\":\"950\",\"consume_amount_currency\":\"HKD\"}");
    assertNull(order.getSpAppId());
    assertEquals(result.getConsumptionState(), "SETTLING");
    assertEquals(result.getTotalAmount(), "10000");
    assertEquals(result.getTotalAmountCurrency(), "HKD");
    assertEquals(result.getTransactionId(), "001");
    assertEquals(result.getOutTradeNo(), "order/+");
    assertEquals(result.getSuccessTime(), "2026-03-01T10:00:00+08:00");
    assertNull(result.getConsumeTime());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsFractionalMinorUnits() throws WxPayException {
    new GlobalPayTestClient("{}").getGlobalTransactionService().consumeDeposit(order(), "9.50", "HKD");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresSubMerchantForDeposit() throws WxPayException {
    new GlobalPayTestClient("{}").getGlobalTransactionService().consumeDeposit(order().setSubMchId(" "), "1", "HKD");
  }

  @Test
  public void queriesConsumptionWithEncodedMerchantParameters() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"consumption_state\":\"CONSUMED\","
      + "\"consume_amount\":\"950\",\"consume_amount_currency\":\"HKD\",\"consume_time\":\"2026-03-02T10:00:00+08:00\"}");
    GlobalDepositOrder order = order().setSpAppId("other").setSubAppId("child &+").setSubMchId("sub/");
    GlobalDepositResult result = client.getGlobalTransactionService().queryDeposit(order);
    client.check("GET", "/v3/global/settle/deposit-orders/order%2F%2B"
      + "?sp_appid=other&sub_appid=child%20%26%2B&sub_mchid=sub%2F", null);
    assertEquals(result.getConsumptionState(), "CONSUMED");
    assertEquals(result.getConsumeAmount(), "950");
    assertEquals(result.getConsumeAmountCurrency(), "HKD");
    assertEquals(result.getConsumeTime(), "2026-03-02T10:00:00+08:00");
  }

  @Test
  public void omitsBlankSubAppIdFromDepositQuery() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{}");
    client.getGlobalTransactionService().queryDeposit(order().setSubAppId(" "));
    client.check("GET", "/v3/global/settle/deposit-orders/order%2F%2B?sp_appid=configured&sub_mchid=sub", null);
  }

  @Test
  public void releasesUnusedDepositWithNoAmount() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"consumption_state\":\"REVERSED\","
      + "\"consume_time\":\"2026-03-01T12:00:00Z\"}");
    GlobalDepositResult result = client.getGlobalTransactionService().reverseDeposit(order().setSubAppId("child"));
    client.check("POST", "/v3/global/settle/deposit-orders/order%2F%2B/reverse",
      "{\"sp_appid\":\"configured\",\"sub_appid\":\"child\",\"sub_mchid\":\"sub\"}");
    assertEquals(result.getConsumptionState(), "REVERSED");
    assertEquals(result.getConsumeTime(), "2026-03-01T12:00:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingOriginalOrderNumber() throws WxPayException {
    new GlobalPayTestClient("{}").getGlobalTransactionService().reverseDeposit(order().setOutTradeNo(null));
  }
}
