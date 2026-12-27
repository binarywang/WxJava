package com.github.binarywang.wxpay.util;

import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import me.chanjar.weixin.common.util.xml.WxXmlReader;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryResult;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.expectThrows;

public class WxXmlPaymentTest {
  @Test
  public void signingUsesWireNames() {
    WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
    request.setMchId("merchant");
    request.setOutTradeNo("order");
    request.setTotalFee(123);
    Map<String, String> params = SignUtils.xmlBean2Map(request);
    assertEquals(params.get("mch_id"), "merchant");
    assertEquals(params.get("out_trade_no"), "order");
    assertEquals(params.get("total_fee"), "123");
  }

  @Test
  public void responsePreservesText() {
    String message = "a  b\n中文]]>c";
    String xml = WxPayNotifyResponse.successResp(message);
    assertEquals(WxXmlReader.read(xml).getElementsByTagName("return_msg").item(0).getTextContent(), message);
    assertEquals(WxPayOrderNotifyResult.fromXML("<xml/>").getCouponList().size(), 0);
  }

  @Test
  public void indexedRecordsAreBoundedBeforeAllocation() {
    expectThrows(IllegalArgumentException.class, () -> WxPayOrderNotifyResult.fromXML(
      "<xml><coupon_count>4097</coupon_count></xml>"));
    WxPayRefundQueryResult result = BaseWxPayResult.fromXML(
      "<xml><refund_count>1</refund_count><coupon_refund_count_0>4097</coupon_refund_count_0></xml>",
      WxPayRefundQueryResult.class);
    expectThrows(IllegalArgumentException.class, result::composeRefundRecords);
  }
}
