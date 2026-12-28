package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleNotification;
import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleRefundEvent;
import com.github.binarywang.wxpay.bean.businesscircle.PaidResult;
import com.github.binarywang.wxpay.bean.businesscircle.PointsAuthorizationEvent;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BusinessCircleService;
import com.github.binarywang.wxpay.testbase.ApiTestModule;
import com.github.binarywang.wxpay.v3.auth.CertificatesVerifier;
import com.github.binarywang.wxpay.v3.util.PemUtils;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import static org.testng.Assert.*;

public class BusinessCircleNotificationTest {
  private static final String AUTH = "MALL_AUTH.ACTIVATE_CARD";
  private static final String CARD = "discount_card";
  private BusinessCircleService service;

  @BeforeClass
  public void setUp() {
    WxPayServiceImpl client = new WxPayServiceImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(ApiTestModule.MOCK_API_V3_KEY);
    byte[] pem = ApiTestModule.getPlatformCertPem().getBytes(StandardCharsets.UTF_8);
    config.setVerifier(new CertificatesVerifier(Collections.singletonList(
      PemUtils.loadCertificate(new ByteArrayInputStream(pem)))));
    client.setConfig(config);
    service = client.getBusinessCircleService();
  }

  private String body(String event, String type, String associated, String json) {
    String encrypted = ApiTestModule.buildEncryptedV3Notify(associated, json);
    JsonObject notice = new Gson().fromJson(encrypted, JsonObject.class);
    notice.addProperty("event_type", event);
    JsonObject resource = notice.getAsJsonObject("resource");
    resource.addProperty("original_type", type);
    if (associated == null) {
      resource.remove("associated_data");
    }
    return notice.toString();
  }

  private SignatureHeader sign(String data) {
    String time = Long.toString(System.currentTimeMillis() / 1000);
    String signature = ApiTestModule.signV3Message(time + "\nnonce\n" + data + "\n");
    return new SignatureHeader(time, "nonce", signature, ApiTestModule.getPlatformCertSerial());
  }

  @Test
  public void distinguishesRegistrationAndAuthorization() throws Exception {
    for (String type : new String[]{"REGISTERED_MODE", "REGISTERED_AND_AUTHORIZATION_MODE"}) {
      String data = body(AUTH, CARD, null,
        "{\"openid\":\"user\",\"code\":\"0003\",\"mchid\":\"001\",\"auth_type\":\"" + type + "\"}");
      BusinessCircleNotification<PointsAuthorizationEvent> notice = service.parseAuthorizationNotification(data, sign(data));
      assertEquals(notice.getRawData().getId(), "EV-MOCK-0001");
      assertEquals(notice.getResult().getOpenId(), "user");
      assertEquals(notice.getResult().getCode(), "0003");
      assertEquals(notice.getResult().getMchid(), "001");
      assertEquals(notice.getResult().getAuthType(), type);
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUnsignedNotification() throws Exception {
    service.parseAuthorizationNotification("{}", null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsChangedBody() throws Exception {
    String data = body(AUTH, CARD, null,
      "{\"openid\":\"user\",\"code\":\"03\",\"mchid\":\"001\",\"auth_type\":\"REGISTERED_MODE\"}");
    service.parseAuthorizationNotification(data + " ", sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsIncompleteAuthorization() throws Exception {
    String data = body(AUTH, CARD, "test", "{\"openid\":\"user\"}");
    service.parseAuthorizationNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOtherResource() throws Exception {
    String data = body(AUTH, "transaction", null,
      "{\"openid\":\"user\",\"code\":\"03\",\"mchid\":\"001\",\"auth_type\":\"REGISTERED_MODE\"}");
    service.parseAuthorizationNotification(data, sign(data));
  }

  private static final String PAYMENT = "{\"mchid\":\"001\",\"merchant_name\":\"商户\",\"shop_name\":\"门店\","
    + "\"shop_number\":\"03\",\"appid\":\"app\",\"openid\":\"user\",\"time_end\":\"2026-01-01T00:00:00Z\","
    + "\"transaction_id\":\"tx\",\"amount\":135}";

  @Test
  public void readsManualAndAutomaticPayments() throws Exception {
    String event = "MALL_TRANSACTION.SUCCESS";
    String data = body(event, CARD, null, PAYMENT);
    BusinessCircleNotification<PaidResult> notice = service.parsePaymentNotification(data, sign(data));
    assertNull(notice.getResult().getCommitTag());
    assertEquals(notice.getResult().getTransactionId(), "tx");
    assertEquals(notice.getResult().getAmount().intValue(), 135);
    assertEquals(service.decryptPaidNotifyDataResource(notice.getRawData()).getShopNumber(), "03");
    String manual = body(event, CARD, "test", PAYMENT.replace("}", ",\"commit_tag\":\"manual\"}"));
    assertEquals(service.parsePaymentNotification(manual, sign(manual)).getResult().getCommitTag(), "manual");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMisroutedPayment() throws Exception {
    String data = body(AUTH, CARD, null, PAYMENT);
    service.parsePaymentNotification(data, sign(data));
  }

  private static final String REFUND = "{\"mchid\":\"001\",\"merchant_name\":\"商户\",\"shop_name\":\"门店\","
    + "\"shop_number\":\"0003\",\"appid\":\"app\",\"openid\":\"user\",\"refund_time\":\"2026-01-01T01:00:00Z\","
    + "\"transaction_id\":\"tx\",\"refund_id\":\"rf\",\"pay_amount\":4000000000,\"refund_amount\":3000000000}";

  @Test
  public void readsBothDocumentedRefundResourceTypesAndLongAmounts() throws Exception {
    for (String type : new String[]{"mall_refund", CARD}) {
      String data = body("MALL_REFUND.SUCCESS", type, null, REFUND);
      BusinessCircleRefundEvent refund = service.parseRefundNotification(data, sign(data)).getResult();
      assertEquals(refund.getRefundId(), "rf");
      assertEquals(refund.getShopNumber(), "0003");
      assertEquals(refund.getTransactionId(), "tx");
      assertEquals(refund.getPayAmount().longValue(), 4000000000L);
      assertEquals(refund.getRefundAmount().longValue(), 3000000000L);
    }
  }

  @Test
  public void preservesLegacyRefundApiWithOptionalAssociatedData() throws Exception {
    String data = body("MALL_REFUND.SUCCESS", CARD, null, REFUND.replace("000000000", "00"));
    Integer amount = service.decryptRefundNotifyDataResource(service.parseNotifyData(data, sign(data))).getRefundAmount();
    assertEquals(amount.intValue(), 300);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMisroutedRefund() throws Exception {
    String data = body("MALL_TRANSACTION.SUCCESS", CARD, "test", REFUND);
    service.parseRefundNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresRefundResource() throws Exception {
    String data = body("MALL_REFUND.SUCCESS", "transaction", "test", REFUND);
    service.parseRefundNotification(data, sign(data));
  }
}
