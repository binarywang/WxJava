package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationResult;
import com.github.binarywang.wxpay.bean.customs.CustomsV2QueryRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2QueryResult;
import com.github.binarywang.wxpay.bean.customs.CustomsV2RedeclareRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2RedeclareResult;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.util.SignUtils;
import com.github.binarywang.wxpay.util.XmlConfig;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.*;

public class CustomDeclarationV2Test {
  private static final String KEY = "test-merchant-key";

  private static class Client extends WxPayServiceImpl {
    private String path;
    private String response = "";
    private boolean signed = true;
    private Map<String, String> sent;

    Client() {
      WxPayConfig config = new WxPayConfig();
      config.setMchId("merchant");
      config.setAppId("app");
      config.setMchKey(KEY);
      config.setSignType("HMAC-SHA256");
      config.setSubMchId("not-sent");
      config.setSubAppId("not-sent");
      setConfig(config);
    }

    @Override
    public String post(String url, String requestStr, boolean useKey, String mimeType) {
      assertFalse(useKey);
      assertEquals(mimeType, "text/xml");
      assertEquals(url, "https://api.mch.weixin.qq.com" + path);
      sent = BaseWxPayResult.fromXML(requestStr, CustomsV2DeclarationResult.class).toMap();
      assertTrue(SignUtils.checkSign(sent, "MD5", KEY));
      assertEquals(sent.get("appid"), "app");
      assertEquals(sent.get("mch_id"), "merchant");
      assertFalse(sent.containsKey("nonce_str"));
      assertFalse(sent.containsKey("sub_mch_id"));
      assertFalse(sent.containsKey("sub_appid"));
      String content = "<return_code>SUCCESS</return_code><result_code>SUCCESS</result_code>"
        + "<appid>app</appid><mch_id>merchant</mch_id>" + response;
      String sign = SignUtils.createSign(BaseWxPayResult.fromXML("<xml>" + content + "</xml>",
        CustomsV2DeclarationResult.class).toMap(), KEY);
      return "<xml>" + content + (signed ? "<sign>" + sign + "</sign>" : "") + "</xml>";
    }
  }

  private CustomsV2DeclarationRequest order() {
    return new CustomsV2DeclarationRequest().setOutTradeNo("order-1").setTransactionId("tx")
      .setCustoms("NINGBO").setMchCustomsNo("registered");
  }

  @Test
  public void signsSubmitAndModificationInBothXmlModes() throws Exception {
    boolean previous = XmlConfig.fastMode;
    try {
      for (boolean fast : new boolean[]{false, true}) {
        XmlConfig.fastMode = fast;
        Client client = new Client();
        client.path = "/cgi-bin/mch/customs/customdeclareorder";
        client.response = "<state>PROCESSING</state><sub_order_id>0001</sub_order_id>"
          + "<cert_check_result>SAME</cert_check_result><verify_department>UNIONPAY</verify_department>"
          + "<verify_department_trade_id>0002</verify_department_trade_id>";
        CustomsV2DeclarationRequest request = order().setSubOrderNo("part").setFeeType("CNY")
          .setOrderFee(120).setProductFee(100).setTransportFee(20).setDuty(10)
          .setCertType("IDCARD").setCertId("test-id").setName("测试<&>");
        CustomsV2DeclarationResult result = client.getCustomDeclarationV2Service().declare(request);
        assertEquals(client.sent.get("name"), "测试<&>");
        assertEquals(client.sent.get("cert_id"), "test-id");
        assertEquals(client.sent.get("order_fee"), "120");
        assertEquals(client.sent.get("duty"), "10");
        assertFalse(client.sent.containsKey("action_type"));
        assertFalse(request.toString().contains("test-id"));
        assertEquals(result.getState(), "PROCESSING");
        assertEquals(result.getSubOrderId(), "0001");
        assertEquals(result.getCertCheckResult(), "SAME");
        assertEquals(result.getVerifyDepartmentTradeId(), "0002");
        client.getCustomDeclarationV2Service().declare(order().setActionType("MODIFY"));
        assertEquals(client.sent.get("action_type"), "MODIFY");
        assertFalse(client.sent.containsKey("order_fee"));
        assertEquals(client.getConfig().getSignType(), "HMAC-SHA256");
      }
    } finally {
      XmlConfig.fastMode = previous;
    }
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*签名.*")
  public void refusesUnsignedSuccess() throws Exception {
    Client client = new Client();
    client.path = "/cgi-bin/mch/customs/customdeclareorder";
    client.signed = false;
    client.getCustomDeclarationV2Service().declare(order());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidSplitTotal() throws Exception {
    new Client().getCustomDeclarationV2Service().declare(order().setSubOrderNo("part").setFeeType("CNY")
      .setOrderFee(120).setProductFee(110).setTransportFee(20));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsCostsWithoutSplit() throws Exception {
    new Client().getCustomDeclarationV2Service().declare(order().setOrderFee(100));
  }

  @Test
  public void readsIndexedDetailsAndAllQueryKeys() throws Exception {
    boolean previous = XmlConfig.fastMode;
    try {
      for (boolean fast : new boolean[]{false, true}) {
        XmlConfig.fastMode = fast;
        Client client = new Client();
        client.path = "/cgi-bin/mch/customs/customdeclarequery";
        client.response = "<count>2</count><transaction_id>tx</transaction_id>"
          + "<state_0>SUCCESS</state_0><sub_order_id_0>0001</sub_order_id_0><order_fee_0>120</order_fee_0>"
          + "<transport_fee_0>0</transport_fee_0><verify_department>NETSUNION</verify_department>"
          + "<state_1>FAIL</state_1><explanation_1>失败</explanation_1><cert_check_result_1>DIFFERENT</cert_check_result_1>";
        CustomsV2QueryRequest request = new CustomsV2QueryRequest().setCustoms("NINGBO")
          .setSubOrderId("0001").setSubOrderNo("part").setTransactionId("tx").setOutTradeNo("order");
        CustomsV2QueryResult result = client.getCustomDeclarationV2Service().query(request);
        assertEquals(client.sent.get("sub_order_id"), "0001");
        assertEquals(client.sent.get("out_trade_no"), "order");
        assertEquals(result.getVerifyDepartment(), "NETSUNION");
        assertEquals(result.getDetails().size(), 2);
        assertEquals(result.getDetails().get(0).getSubOrderId(), "0001");
        assertEquals(result.getDetails().get(0).getOrderFee().intValue(), 120);
        assertEquals(result.getDetails().get(0).getTransportFee().intValue(), 0);
        assertNull(result.getDetails().get(1).getOrderFee());
        assertEquals(result.getDetails().get(1).getExplanation(), "失败");
        assertEquals(result.getDetails().get(1).getCertCheckResult(), "DIFFERENT");
        client.response = "<count>1</count><state_1>PROCESSING</state_1>";
        assertEquals(client.getCustomDeclarationV2Service().query(request).getDetails().get(0).getState(), "PROCESSING");
      }
    } finally {
      XmlConfig.fastMode = previous;
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void boundsIndexedRecordsBeforeAllocation() throws Exception {
    Client client = new Client();
    client.path = "/cgi-bin/mch/customs/customdeclarequery";
    client.response = "<count>2147483647</count>";
    client.getCustomDeclarationV2Service().query(new CustomsV2QueryRequest()
      .setCustoms("NINGBO").setOutTradeNo("order")).getDetails();
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingQueryKey() throws Exception {
    new Client().getCustomDeclarationV2Service().query(new CustomsV2QueryRequest().setCustoms("NINGBO"));
  }

  @Test
  public void resubmitsSplitOrderAndReturnsExplanation() throws Exception {
    Client client = new Client();
    client.path = "/cgi-bin/mch/newcustoms/customdeclareredeclare";
    client.response = "<state>EXCEPT</state><explanation>待处理</explanation><modify_time>20260102030405</modify_time>";
    CustomsV2RedeclareRequest request = new CustomsV2RedeclareRequest().setOutTradeNo("order")
      .setCustoms("NINGBO").setMchCustomsNo("registered").setSubOrderId("0001");
    CustomsV2RedeclareResult result = client.getCustomDeclarationV2Service().redeclare(request);
    assertEquals(client.sent.get("sub_order_id"), "0001");
    assertEquals(client.sent.get("mch_customs_no"), "registered");
    assertEquals(result.getState(), "EXCEPT");
    assertEquals(result.getExplanation(), "待处理");
    assertEquals(result.getModifyTime(), "20260102030405");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresParentOrderForResubmission() throws Exception {
    new Client().getCustomDeclarationV2Service().redeclare(new CustomsV2RedeclareRequest()
      .setCustoms("NINGBO").setMchCustomsNo("registered").setSubOrderId("0001"));
  }
}
