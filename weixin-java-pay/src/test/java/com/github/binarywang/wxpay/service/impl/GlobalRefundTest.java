package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalRefundBalance;
import com.github.binarywang.wxpay.bean.global.GlobalRefundFunding;
import com.github.binarywang.wxpay.bean.global.GlobalRefundPage;
import com.github.binarywang.wxpay.bean.global.GlobalRefundRequest;
import com.github.binarywang.wxpay.bean.global.GlobalRefundResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import java.util.Arrays;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalRefundTest {

  @Test
  public void submitsDirectRefundWithoutAssumingFinalStatus() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"001\",\"out_refund_no\":\"refund-1\","
      + "\"create_time\":\"2026-01-02T10:20:00+08:00\",\"amount\":{\"refund\":50,\"settlement_refund\":56,"
      + "\"exchange_rate\":{\"type\":\"SETTLEMENT_RATE\",\"rate\":1234000000}},"
      + "\"detail\":[{\"promotion_id\":\"p1\",\"refund_amount\":3}]}");
    GlobalRefundRequest request = request().setTransactionId("tx").setSpMchId("unused")
      .setSource("REFUND_SOURCE_UNSETTLED_FUNDS").setReason("退款").setNotifyUrl("https://example.org/refund");
    GlobalRefundResult result = client.getGlobalRefundService().refund(request);
    client.check("POST", "/v3/global/refunds", "{\"mchid\":\"merchant\",\"appid\":\"configured\","
      + "\"transaction_id\":\"tx\",\"out_refund_no\":\"refund-1\",\"amount\":{\"refund\":50,\"total\":100,\"currency\":\"HKD\"},"
      + "\"source\":\"REFUND_SOURCE_UNSETTLED_FUNDS\",\"reason\":\"退款\",\"notify_url\":\"https://example.org/refund\"}");
    assertNull(request.getAppId());
    assertEquals(result.getId(), "001");
    assertNull(result.getStatus());
    assertEquals(result.getAmount().getExchangeRate().getRate().longValue(), 1234000000L);
    assertEquals(result.getDetail().get(0).getRefundAmount().longValue(), 3L);
  }

  private GlobalRefundRequest request() {
    return new GlobalRefundRequest().setOutRefundNo("refund-1")
      .setAmount(new GlobalRefundRequest.Amount().setTotal(100L).setRefund(50L).setCurrency("HKD"));
  }

  @Test
  public void sendsPartnerFundingInsideAmount() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"r\",\"amount\":{\"from\":["
      + "{\"fund_source\":\"ORDER_REFUNDABLE_BALANCE\",\"amount\":50}]}}");
    GlobalRefundRequest request = request().setOutTradeNo("order").setSubMchId("sub").setSubAppId("child");
    request.getAmount().setFrom(Arrays.asList(
      new GlobalRefundFunding().setFundSource("ORDER_REFUNDABLE_BALANCE").setAmount(30L),
      new GlobalRefundFunding().setFundSource("FUNDS_REFUNDABLE_BALANCE").setAmount(20L)));
    GlobalRefundResult result = client.getGlobalRefundService().refund(request);
    client.check("POST", "/v3/global/refunds", "{\"sp_mchid\":\"merchant\",\"sp_appid\":\"configured\","
      + "\"sub_mchid\":\"sub\",\"sub_appid\":\"child\",\"out_trade_no\":\"order\",\"out_refund_no\":\"refund-1\","
      + "\"amount\":{\"refund\":50,\"total\":100,\"currency\":\"HKD\",\"from\":["
      + "{\"fund_source\":\"ORDER_REFUNDABLE_BALANCE\",\"amount\":30},"
      + "{\"fund_source\":\"FUNDS_REFUNDABLE_BALANCE\",\"amount\":20}]}}");
    assertEquals(result.getAmount().getFrom().get(0).getAmount().longValue(), 50L);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsBothOrderIdentifiers() throws Exception {
    new GlobalPayTestClient("{}").getGlobalRefundService()
      .refund(request().setTransactionId("tx").setOutTradeNo("order"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsIncorrectFundingTotal() throws Exception {
    GlobalRefundRequest request = request().setTransactionId("tx");
    request.getAmount().setFrom(Arrays.asList(new GlobalRefundFunding().setFundSource("one").setAmount(20L)));
    new GlobalPayTestClient("{}").getGlobalRefundService().refund(request);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsDuplicateFundingSources() throws Exception {
    GlobalRefundRequest request = request().setTransactionId("tx");
    GlobalRefundFunding first = new GlobalRefundFunding().setFundSource("one").setAmount(25L);
    request.getAmount().setFrom(Arrays.asList(first, first));
    new GlobalPayTestClient("{}").getGlobalRefundService().refund(request);
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedJoddClient() {
    new WxPayServiceJoddHttpImpl().getGlobalRefundService();
  }

  @Test
  public void queriesSingleRefundForDirectMerchant() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"0001\",\"transaction_id\":\"t\","
      + "\"status\":\"SUCCESS\",\"recv_account\":\"account\",\"channel\":\"ORIGINAL\","
      + "\"amount\":{\"refund\":500,\"currency\":\"HKD\",\"payer_refund\":300,\"payer_currency\":\"CNY\"}}");
    GlobalRefundResult result = client.getGlobalRefundService().queryRefund("0001", null);
    client.check("GET", "/v3/global/refunds/id/0001?mchid=merchant", null);
    assertEquals(result.getStatus(), "SUCCESS");
    assertEquals(result.getRecvAccount(), "account");
    assertEquals(result.getAmount().getPayerRefund().longValue(), 300L);
  }

  @Test
  public void queriesPartnerRefundByMerchantNumber() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"out_refund_no\":\"AB|1@\",\"status\":\"PROCESSING\"}");
    GlobalRefundResult result = client.getGlobalRefundService().queryRefundByOutRefundNo("AB|1@", "sub");
    client.check("GET", "/v3/global/refunds/out-refund-no/AB%7C1%40?sp_mchid=merchant&sub_mchid=sub", null);
    assertEquals(result.getOutRefundNo(), "AB|1@");
    assertEquals(result.getStatus(), "PROCESSING");
  }

  @Test
  public void pagesByEitherOriginalOrderNumber() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"tx\",\"total_num\":21,\"current_total_num\":1,"
      + "\"amount\":{\"total\":990,\"currency\":\"CNY\"},\"data\":[{\"id\":\"r\",\"status\":\"SUCCESS\","
      + "\"amount\":{\"refund\":5,\"from\":[{\"fund_source\":\"ORDER_REFUNDABLE_BALANCE\",\"amount\":5}]}}]}");
    GlobalRefundPage page = client.getGlobalRefundService().queryRefunds(null, "trade +1", "sub", 20, 20);
    client.check("GET", "/v3/global/refunds?sp_mchid=merchant&sub_mchid=sub&out_trade_no=trade%20%2B1"
      + "&offset=20&count=20", null);
    assertEquals(page.getId(), "tx");
    assertEquals(page.getTotalNum().intValue(), 21);
    assertEquals(page.getCurrentTotalNum().intValue(), 1);
    assertEquals(page.getAmount().getTotal().longValue(), 990L);
    assertEquals(page.getData().get(0).getId(), "r");
    assertEquals(page.getData().get(0).getAmount().getFrom().get(0).getAmount().longValue(), 5L);
    client.getGlobalRefundService().queryRefunds("tx", null, null, 0, 10);
    client.check("GET", "/v3/global/refunds?mchid=merchant&transaction_id=tx&offset=0&count=10", null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOversizedPage() throws Exception {
    new GlobalPayTestClient("{}").getGlobalRefundService().queryRefunds("tx", null, null, 0, 21);
  }

  @Test
  public void readsOwnRechargeBalanceInSmallestUnits() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"remaining_amount\":4000000000,\"currency\":\"HKD\"}");
    GlobalRefundBalance balance = client.getGlobalRefundService().queryRechargeBalance();
    client.check("GET", "/v3/global/refund/recharge-balance", null);
    assertEquals(balance.getRemainingAmount().longValue(), 4000000000L);
    assertEquals(balance.getCurrency(), "HKD");
  }

  @Test
  public void queriesSubMerchantBalanceWithoutExposingIdInQueryString() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"remaining_amount\":0,\"currency\":\"USD\"}");
    GlobalRefundBalance result = client.getGlobalRefundService().querySubMerchantRechargeBalance("sub+01");
    client.check("GET", "/v3/global/refund/partner/recharge-balance/sub-mchid/sub%2B01", null);
    assertEquals(result.getRemainingAmount().longValue(), 0L);
  }
}
