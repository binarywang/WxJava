package com.github.binarywang.wxpay.bean.request;

import com.github.binarywang.wxpay.bean.entpay.EntPayRedpackRequest;
import com.github.binarywang.wxpay.bean.entwxpay.EntWxEmpPayRequest;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.util.XmlConfig;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 快速模式（{@link XmlConfig#fastMode}）下生成的请求 XML 与签名应与默认（反射）模式一致.
 */
public class WxPayRequestFastModeTest {

  @DataProvider
  public Object[][] requests() {
    return new Object[][]{
      {(Supplier<BaseWxPayRequest>) () -> WxPaySendRedpackRequest.newBuilder()
        .mchBillNo("bill-no")
        .sendName("sender")
        .reOpenid("openid")
        .totalAmount(100)
        .totalNum(1)
        .wishing("wishing")
        .clientIp("127.0.0.1")
        .actName("act")
        .remark("remark")
        .msgAppid("msg-app-id")
        .sceneId("PRODUCT_1")
        .riskInfo("posttime%3d123123412%26clientversion%3d234134")
        .consumeMchId("consume-mch-id")
        .build()},
      {(Supplier<BaseWxPayRequest>) () -> WxPayQueryExchangeRateRequest.builder()
        .feeType("USD")
        .date("20260101")
        .build()},
      {(Supplier<BaseWxPayRequest>) () -> WxPayMicropayRequest.newBuilder()
        .deviceInfo("device")
        .body("body")
        .outTradeNo("out-trade-no")
        .totalFee(100)
        .spbillCreateIp("127.0.0.1")
        .authCode("120061098828009406")
        .receipt("Y")
        .build()},
      {(Supplier<BaseWxPayRequest>) () -> WxPayRefundRequest.newBuilder()
        .outTradeNo("out-trade-no")
        .outRefundNo("out-refund-no")
        .totalFee(100)
        .refundFee(100)
        .detail("{\"goods_detail\":[{\"goods_id\":\"1\",\"refund_amount\":100,\"refund_quantity\":1}]}")
        .build()},
      {(Supplier<BaseWxPayRequest>) () -> {
        EntPayRedpackRequest request = EntPayRedpackRequest.newBuilder()
          .mchBillNo("bill-no")
          .wxAppId("wx-app-id")
          .senderName("sender")
          .agentId("1000001")
          .reOpenid("openid")
          .totalAmount(100)
          .wishing("wishing")
          .actName("act")
          .remark("remark")
          .build();
        request.setWorkWxSign("WORK-WX-SIGN");
        return request;
      }},
      {(Supplier<BaseWxPayRequest>) () -> {
        EntWxEmpPayRequest request = EntWxEmpPayRequest.newBuilder()
          .partnerTradeNo("trade-no")
          .openid("openid")
          .checkName("NO_CHECK")
          .amount(100)
          .description("desc")
          .spbillCreateIp("127.0.0.1")
          .wwMsgType("NORMAL_MSG")
          .actName("act")
          .approvalType(1)
          .agentId(1000001)
          .build();
        request.setWorkWxSign("WORK-WX-SIGN");
        return request;
      }},
    };
  }

  @Test(dataProvider = "requests")
  public void fastModeXmlMatchesDefaultXml(Supplier<BaseWxPayRequest> requestSupplier) throws Exception {
    Map<String, String> defaultXml = toXmlElements(requestSupplier, false);
    Map<String, String> fastXml = toXmlElements(requestSupplier, true);

    assertThat(fastXml).isEqualTo(defaultXml);
  }

  private static Map<String, String> toXmlElements(Supplier<BaseWxPayRequest> requestSupplier, boolean fastMode)
    throws Exception {
    boolean oldFastMode = XmlConfig.fastMode;
    XmlConfig.fastMode = fastMode;
    try {
      WxPayConfig config = new WxPayConfig();
      config.setAppId("wx-app-id");
      config.setMchId("mch-id");
      config.setMchKey("mch-key");

      BaseWxPayRequest request = requestSupplier.get();
      request.setNonceStr("nonce");
      request.checkAndSign(config);

      Document document = DocumentHelper.parseText(request.toXML());
      Map<String, String> elements = new TreeMap<>();
      for (Element element : document.getRootElement().elements()) {
        elements.put(element.getName(), element.getText());
      }
      return elements;
    } finally {
      XmlConfig.fastMode = oldFastMode;
    }
  }
}
