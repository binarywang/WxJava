package com.github.binarywang.wxpay.bean.result;

import com.github.binarywang.wxpay.constant.WxPayConstants;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

/**
 * @author m8cool
 */
public class WxPayBillResultTest {
  private static final String PAY_BILL_RESULT_ALL_CONTENT = "交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率,订单金额,申请退款金额,费率备注\n" +
    "`2019-07-25 08:35:41,`WWWW,`XXXXXXXX,`0,`,`XXXXXXXXXXXXX,`XXXXXXXXXX,`XXXXXXXXXXX,`JSAPI,`SUCCESS,`PSBC_DEBIT,`CNY,`6.00,`0.00,`0,`0,`0.00,`0.00,`,`,`XXXXXX,`XXXXXXX,`0.04000,`0.60%,`6.00,`0.00,`\n" +
    "总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额\n" +
    "`48,`5.76,`1.42,`0.00,`0.01000,`5.76,`1.42\n";
  private static final String PAY_BILL_RESULT_ALL_CONTENT_1 = "交易时间,公众账号ID,商户号,子商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,总金额,代金券或立减优惠金额,微信退款单号,商户退款单号,退款金额,代金券或立减优惠退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率\n" +
    "`2014-11-10 16：33：45,`wx2421b1c4370ec43b,`10000100,`0,`1000,`1001690740201411100005734289,`1415640626,`085e9858e3ba5186aafcbaed1,`MICROPAY,`SUCCESS,`OTHERS,`CNY,`0.01,`0.0,`0,`0,`0,`0,`,`,`被扫支付测试,`订单额外描述,`0,`0.60%\n" +
    "`2014-11-10 16：46：14,`wx2421b1c4370ec43b,`10000100,`0,`1000,`1002780740201411100005729794,`1415635270,`085e9858e90ca40c0b5aee463,`MICROPAY,`SUCCESS,`OTHERS,`CNY,`0.01,`0.0,`0,`0,`0,`0,`,`,`被扫支付测试,`订单额外描述,`0,`0.60%\n" +
    "总交易单数,总交易额,总退款金额,总代金券或立减优惠退款金额,手续费总金额\n" +
    "`2,`0.02,`0.0,`0.0,`0";

  private static final String PAY_BILL_RESULT_SUCCESS_CONTENT = "交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,商品名称,商户数据包,手续费,费率,订单金额,费率备注\n" +
    "`2019-07-23 18:46:41,`XXXX,`XXX,`XXX,`,`XXX,`XXX,`XXX,`JSAPI,`SUCCESS,`CFT,`CNY,`0.01,`0.00,`XXX,`XXXX,`0.00000,`0.60%,`0.01,`\n" +
    "总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额\n" +
    "`31,`3.05,`0.00,`0.00,`0.02000,`3.05,`0.00";
  private static final String PAY_BILL_RESULT_REFUND_CONTENT = "交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,退款申请时间,退款成功时间,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率,订单金额,申请退款金额,费率备注\n" +
    "`2019-07-23 20:53:36,`xxx,`xxx,`xxx,`,`xxx,`xxxx,`xxxxx,`JSAPI,`REFUND,`CFT,`CNY,`0.00,`0.00,`2019-07-23 20:53:36,`2019-07-23 20:53:40,`xxxx,`xxx,`0.01,`0.00,`ORIGINAL,`SUCCESS,`xxxx,`xxxx,`0.00000,`0.60%,`0.00,`0.01,`\n" +
    "总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额\n" +
    "`4,`0.00,`2.02,`0.00,`-0.02000,`0.00,`2.02";


  /**
   * 测试微信返回类型为ALL时，解析结果是否正确
   */
  @Test
  public void testFromRawBillResultStringAll() {
    WxPayBillResult result = WxPayBillResult.fromRawBillResultString(PAY_BILL_RESULT_ALL_CONTENT, WxPayConstants.BillType.ALL);

    assertEquals(result.getTotalRecord(), "48");
    assertEquals(result.getTotalFee(), "5.76");
    assertEquals(result.getTotalRefundFee(), "1.42");
    assertEquals(result.getTotalCouponFee(), "0.00");
    assertEquals(result.getTotalPoundageFee(), "0.01000");
    assertEquals(result.getTotalAmount(), "5.76");
    assertEquals(result.getTotalAppliedRefundFee(), "1.42");
    assertEquals(result.getBillInfoList().get(0).getTotalAmount(), "6.00");
    assertEquals(result.getBillInfoList().get(0).getAppliedRefundAmount(), "0.00");
    assertEquals(result.getBillInfoList().get(0).getFeeRemark(), "");

    result = WxPayBillResult.fromRawBillResultString(PAY_BILL_RESULT_ALL_CONTENT_1, WxPayConstants.BillType.ALL);

    assertEquals(result.getTotalRecord(), "2");
    assertEquals(result.getTotalFee(), "0.02");
    assertEquals(result.getTotalRefundFee(), "0.0");
    assertEquals(result.getTotalCouponFee(), "0.0");
    assertEquals(result.getTotalPoundageFee(), "0");
    assertNull(result.getTotalAmount());
    assertNull(result.getTotalAppliedRefundFee());
    assertNull(result.getBillInfoList().get(0).getTotalAmount());
    assertNull(result.getBillInfoList().get(0).getAppliedRefundAmount());
    assertNull(result.getBillInfoList().get(0).getFeeRemark());

  }

  /**
   * 测试微信返回类型为SUCCESS时，解析结果是否正确
   */
  @Test
  public void testFromRawBillResultStringSuccess() {
    WxPayBillResult result = WxPayBillResult.fromRawBillResultString(PAY_BILL_RESULT_SUCCESS_CONTENT, WxPayConstants.BillType.SUCCESS);

    assertEquals(result.getTotalRecord(), "31");
    assertEquals(result.getTotalFee(), "3.05");
    assertEquals(result.getTotalRefundFee(), "0.00");
    assertEquals(result.getTotalCouponFee(), "0.00");
    assertEquals(result.getTotalPoundageFee(), "0.02000");
    assertEquals(result.getTotalAmount(), "3.05");
    assertEquals(result.getTotalAppliedRefundFee(), "0.00");
    assertEquals(result.getBillInfoList().get(0).getTotalAmount(), "0.01");
    assertEquals(result.getBillInfoList().get(0).getFeeRemark(), "");

  }

  @Test(dataProvider = "billSamples", expectedExceptions = IllegalArgumentException.class)
  public void testTruncatedSummary(String type, String sample) {
    int header = sample.indexOf("总交易单数");
    String truncated = sample.substring(0, sample.indexOf('\n', header) + 1) + "`1,`2,`3,`4,`5";
    WxPayBillResult.fromRawBillResultString(truncated, type);
  }

  @Test(dataProvider = "billSamples", expectedExceptions = IllegalArgumentException.class)
  public void testBlankSummaryValue(String type, String sample) {
    int start = sample.indexOf('\n', sample.indexOf("总交易单数")) + 1;
    WxPayBillResult.fromRawBillResultString(sample.substring(0, start) + "`1,`2,`3,`4,`5,`  ,`7", type);
  }

  @Test(dataProvider = "billSamples", expectedExceptions = IllegalArgumentException.class,
    expectedExceptionsMessageRegExp = ".*第 1 条.*")
  public void testTwoTruncatedRowsWithCompleteCombinedWidth(String type, String sample) {
    String[] lines = sample.split("\n");
    int split = lines[1].indexOf(",`");
    for (int i = 1; i < lines[0].split(",").length / 2; i++) {
      split = lines[1].indexOf(",`", split + 2);
    }
    String input = String.join("\r\n", lines[0], lines[1].substring(0, split),
      lines[1].substring(split + 1), lines[2], lines[3]);
    WxPayBillResult.fromRawBillResultString(input, type);
  }

  @Test
  public void testLegacySummaryWithCrLf() {
    WxPayBillResult bill = WxPayBillResult.fromRawBillResultString(
      PAY_BILL_RESULT_ALL_CONTENT_1.replace("\n", "\r\n"), "ALL");
    assertEquals(bill.getTotalRecord(), "2");
    assertEquals(bill.getTotalPoundageFee(), "0");
  }

  @DataProvider
  public Object[][] billSamples() {
    return new Object[][]{
      {"ALL", PAY_BILL_RESULT_ALL_CONTENT},
      {"SUCCESS", PAY_BILL_RESULT_SUCCESS_CONTENT},
      {"REFUND", PAY_BILL_RESULT_REFUND_CONTENT},
      {"RECHARGE_REFUND", PAY_BILL_RESULT_REFUND_CONTENT}
    };
  }

  @Test(dataProvider = "billSamples")
  public void testIncompleteBill(String type, String sample) {
    assertEquals(WxPayBillResult.fromRawBillResultString(sample, type).getBillInfoList().size(), 1);
    String details = sample.substring(0, sample.indexOf("总交易单数"));
    String summary = sample.substring(details.length());
    for (String input : new String[]{null, "", details, details + "总交易单数\n`1",
      details + "`partial,`row\n" + summary, "a,b\n`1,`2\n" + summary}) {
      try {
        WxPayBillResult.fromRawBillResultString(input, type);
        org.testng.Assert.fail("应拒绝残缺账单");
      } catch (IllegalArgumentException expected) {
        org.testng.Assert.assertTrue(expected.getMessage().contains(type));
      }
    }
  }

  @Test
  public void testMultipleRechargeRefundRows() {
    String[] lines = PAY_BILL_RESULT_REFUND_CONTENT.split("\n");
    String second = lines[1].replace("`0.00,`0.01,`", "`1.23,`0.45,`");
    String input = String.join("\r\n", lines[0], lines[1], second, lines[2], lines[3]);
    WxPayBillResult result = WxPayBillResult.fromRawBillResultString(input, "RECHARGE_REFUND");
    assertEquals(result.getBillInfoList().size(), 2);
    assertEquals(result.getBillInfoList().get(0).getAppliedRefundAmount(), "0.01");
    assertEquals(result.getBillInfoList().get(1).getTotalAmount(), "1.23");
    assertEquals(result.getBillInfoList().get(1).getAppliedRefundAmount(), "0.45");
  }

  @Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = ".*第 1 条.*")
  public void testUnbalancedRows() {
    String[] lines = PAY_BILL_RESULT_SUCCESS_CONTENT.split("\n");
    int split = lines[1].lastIndexOf(",`");
    String input = String.join("\n", lines[0], lines[1].substring(0, split),
      lines[1] + lines[1].substring(split), lines[2], lines[3]);
    WxPayBillResult.fromRawBillResultString(input, "SUCCESS");
  }

  @Test(dataProvider = "billSamples", expectedExceptions = IllegalArgumentException.class,
    expectedExceptionsMessageRegExp = ".*第 2 条.*")
  public void testTruncatedSecondRowWithCrLf(String type, String sample) {
    String[] lines = sample.split("\n");
    String truncated = lines[1].substring(0, lines[1].lastIndexOf(",`"));
    String input = String.join("\r\n", lines[0], lines[1], truncated, lines[2], lines[3]);
    WxPayBillResult.fromRawBillResultString(input, type);
  }

  @Test
  public void testManyRowsAndTrailingEmptyField() {
    String[] lines = PAY_BILL_RESULT_SUCCESS_CONTENT.split("\n");
    StringBuilder input = new StringBuilder(lines[0]).append('\n');
    for (int i = 0; i < 10000; i++) {
      input.append(lines[1]).append('\n');
    }
    input.append(lines[2]).append('\n').append(lines[3]);
    WxPayBillResult result = WxPayBillResult.fromRawBillResultString(input.toString(), "SUCCESS");
    assertEquals(result.getBillInfoList().size(), 10000);
    assertEquals(result.getBillInfoList().get(9999).getFeeRemark(), "");
  }
}
