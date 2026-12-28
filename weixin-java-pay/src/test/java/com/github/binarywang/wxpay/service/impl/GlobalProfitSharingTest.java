package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingAmount;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingBalance;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingRefundableAmounts;
import com.github.binarywang.wxpay.exception.WxPayException;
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

  @Test
  public void readsUnsplitAmountAndEncodesIdentities() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"transaction_id\":\"tx/1\","
      + "\"currency\":\"CNY\",\"unsplit_amount\":3200000000}");
    GlobalProfitSharingAmount result = client.getGlobalProfitSharingService().queryRemainingAmount("tx/1", "a+b");
    client.check("GET", "/v3/global/profit-sharing/transactions/tx%2F1/amounts?sub_mchid=a%2Bb", null);
    assertEquals(result.getCurrency(), "CNY");
    assertEquals(result.getTransactionId(), "tx/1");
    assertEquals(result.getUnsplitAmount().longValue(), 3200000000L);
    client.getGlobalProfitSharingService().queryRemainingAmount("0001", null);
    client.check("GET", "/v3/global/profit-sharing/transactions/0001/amounts", null);
  }

  @Test
  public void readsBothRefundSources() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"transaction_id\":\"tx\","
      + "\"currency\":\"CNY\",\"refundable_amount\":999,\"funds_refundable_amount\":\"120\"}");
    GlobalProfitSharingRefundableAmounts result = client.getGlobalProfitSharingService()
      .queryRefundableAmounts("tx", "sub");
    client.check("GET", "/v3/global/profit-sharing/transactions/tx/refundable-amounts?sub_mchid=sub", null);
    assertEquals(result.getRefundableAmount().longValue(), 999L);
    assertEquals(result.getFundsRefundableAmount().longValue(), 120L);
  }

  @Test
  public void readsSponsorBalanceWithoutParameters() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"sponsor_mchid\":\"001\",\"balance\":100,\"currency\":\"CNY\"}");
    GlobalProfitSharingBalance result = client.getGlobalProfitSharingService().queryRefundableBalance();
    client.check("GET", "/v3/global/profit-sharing/refunds/refundable-balance", null);
    assertEquals(result.getSponsorMchId(), "001");
    assertEquals(result.getBalance().longValue(), 100L);
    assertEquals(result.getCurrency(), "CNY");
  }

  @Test
  public void returnsSharingBillUrlIntact() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"download_url\":\"https://example.com/a?key=a%2Bb\"}");
    String url = client.getGlobalProfitSharingService().getBillDownloadUrl("2026-01-02", "sub");
    client.check("GET", "/v3/global/profit-sharing/bill-download-url?sub_mchid=sub&bill_date=2026-01-02", null);
    assertEquals(url, "https://example.com/a?key=a%2Bb");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void failsWhenDownloadAddressIsMissing() throws Exception {
    new GlobalPayTestClient("{}").getGlobalProfitSharingService().getBillDownloadUrl("2026-01-02", null);
  }

  @Test
  public void requestsCombinedOrSingleSubMerchantRefundBill() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"download_url\":\"https://example.com/refund\"}");
    String url = client.getGlobalProfitSharingService().getRefundBillDownloadUrl("2026-01-03", null);
    client.check("GET", "/v3/global/profit-sharing/refunds/bill-download-url?bill_date=2026-01-03", null);
    assertEquals(url, "https://example.com/refund");
    client.getGlobalProfitSharingService().getRefundBillDownloadUrl("2026-01-03", "a+b");
    client.check("GET", "/v3/global/profit-sharing/refunds/bill-download-url?sub_mchid=a%2Bb&bill_date=2026-01-03", null);
  }
}
