package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.customs.DeclarationRequest;
import com.github.binarywang.wxpay.bean.customs.DeclarationResult;
import com.github.binarywang.wxpay.bean.customs.VerifyCertificateRequest;
import com.github.binarywang.wxpay.service.impl.WxPayServiceJoddHttpImpl;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.testng.Assert.*;

public class GlobalCustomDeclarationTest {
  private DeclarationRequest order() {
    return DeclarationRequest.builder().outTradeNo("order").transactionId("tx")
      .customs("NINGBO").merchantCustomsNo("merchant-no").subOrderNo("part")
      .feeType("CNY").orderFee(500).transportFee(50).productFee(450).duty(10).build();
  }

  @Test
  public void declaresThroughConfiguredGatewayWithSplitAmounts() throws Exception {
    RecordingV3PayService client = new RecordingV3PayService();
    client.getConfig().setApiHostUrl("https://example.com");
    client.getConfig().setApiHostUrlPath("/proxy");
    client.getConfig().setMchId("merchant");
    client.getConfig().setAppId("configured");
    DeclarationRequest request = order().setAppid("app");
    client.response = "{\"out_trade_no\":\"order\",\"sub_order_id\":\"0002\",\"state\":\"PROCESSING\","
      + "\"verify_department\":\"UNIONPAY\",\"verify_department_trade_id\":\"0001\"}";
    DeclarationResult result = client.getCustomDeclarationService().declare(request);
    assertEquals(client.method, "POST");
    assertEquals(client.url, "https://example.com/proxy/v3/global/customs/orders");
    assertEquals(client.json().get("appid").getAsString(), "app");
    assertEquals(client.json().get("mchid").getAsString(), "merchant");
    assertEquals(client.json().get("merchant_customs_no").getAsString(), "merchant-no");
    assertEquals(client.json().get("order_fee").getAsInt(), 500);
    assertEquals(client.json().get("fee_type").getAsString(), "CNY");
    assertNull(request.getMchid());
    assertEquals(result.getOutTradeNo(), "order");
    assertEquals(result.getSubOrderId(), "0002");
    assertEquals(result.getVerifyDepartmentTradeId(), "0001");
  }

  @Test
  public void stillReadsPreviouslySerializedMerchantOrderNumber() throws Exception {
    RecordingV3PayService client = new RecordingV3PayService();
    client.response = "{\"20150806125346\":\"legacy\"}";
    assertEquals(client.getCustomDeclarationService().declare(order()).getOutTradeNo(), "legacy");
    assertEquals(client.url, CustomDeclarationService.DECLARATION_BASE_URL + "/orders");
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsJoddBeforeSending() {
    new WxPayServiceJoddHttpImpl().getCustomDeclarationService();
  }

  @Test
  public void verifiesTwiceWithoutChangingOriginalIdentityFields() throws Exception {
    RecordingV3PayService client = new RecordingV3PayService();
    client.response = "{\"certificate_check_result\":\"SAME\"}";
    VerifyCertificateRequest request = new VerifyCertificateRequest();
    request.setAppid("app");
    request.setMchid("merchant");
    request.setOutTradeNo("order");
    request.setTransactionId("tx");
    request.setCustoms("NINGBO");
    request.setMerchantCustomsNo("merchant-no");
    request.setCertificateType("IDCARD");
    request.setCertificateId("test-id");
    request.setCertificateName("测试姓名");
    Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
    cipher.init(Cipher.DECRYPT_MODE, client.getConfig().getPrivateKey());
    for (int i = 0; i < 2; i++) {
      assertEquals(client.getCustomDeclarationService().verifyCertificate(request).getCertificateCheckResult(), "SAME");
      assertEquals(client.url, "https://apihk.mch.weixin.qq.com/v3/global/customs/verify-certificate");
      assertEquals(client.method, "POST_SERIAL");
      for (String key : new String[]{"certificate_id", "certificate_name"}) {
        byte[] encrypted = Base64.getDecoder().decode(client.json().get(key).getAsString());
        assertEquals(new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8),
          "certificate_id".equals(key) ? "test-id" : "测试姓名");
      }
      assertEquals(request.getCertificateId(), "test-id");
      assertEquals(request.getCertificateName(), "测试姓名");
      assertFalse(request.toString().contains("测试姓名"));
      assertFalse(request.toString().contains("test-id"));
    }
  }
}
