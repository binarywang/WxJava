package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandmembercard.MemberCardNotifyResult;
import com.github.binarywang.wxpay.bean.brandmembercard.PointsExchangeEvent;
import com.github.binarywang.wxpay.bean.brandmembercard.PointsExchangeNotifyResult;
import com.github.binarywang.wxpay.bean.brandmembercard.PointsSyncNotifyResult;
import com.github.binarywang.wxpay.bean.brandmembercard.UserMembershipCard;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandMemberCardService;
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

public class BrandMemberCardNotifyTest {
  private static final String CREATE = "BRAND_MEMBER_CARD_SP.USER_CARD.CREATE";
  private static final String DELETE = "BRAND_MEMBER_CARD_SP.USER_CARD.DELETE";
  private static final String CARD = "user_card";
  private static final String IDENTITY = "{\"brand_id\":\"01\",\"card_id\":\"02\",\"openid\":\"user\",";
  private BrandMemberCardService service;

  @BeforeClass
  public void setUp() {
    WxPayServiceImpl client = new WxPayServiceImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(ApiTestModule.MOCK_API_V3_KEY);
    byte[] pem = ApiTestModule.getPlatformCertPem().getBytes(StandardCharsets.UTF_8);
    config.setVerifier(new CertificatesVerifier(Collections.singletonList(
      PemUtils.loadCertificate(new ByteArrayInputStream(pem)))));
    client.setConfig(config);
    service = client.getBrandMemberCardService();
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
  public void readsMerchantAllocatedCardWithoutCodeOrAssociatedData() throws Exception {
    String data = body(CREATE, CARD, null, IDENTITY + "\"user_card_state\":\"UNACTIVATED\","
      + "\"phone_number\":\"mock-phone\",\"attach\":\"trace\","
      + "\"user_information\":{\"common_field_list\":[{\"name\":\"NAME\",\"value\":\"测试\"}]}}");
    MemberCardNotifyResult notice = service.parseCardNotification(data, sign(data));
    assertEquals(notice.getRawData().getId(), "EV-MOCK-0001");
    assertEquals(notice.getRawData().getEventType(), CREATE);
    UserMembershipCard card = notice.getResult();
    assertNull(card.getUserCardCode());
    assertEquals(card.getBrandId(), "01");
    assertEquals(card.getCardId(), "02");
    assertEquals(card.getOpenId(), "user");
    assertEquals(card.getPhoneNumber(), "mock-phone");
    assertEquals(card.getAttach(), "trace");
    assertEquals(card.getUserInformation().getCommonFieldList().get(0).getValue(), "测试");
  }

  @Test
  public void readsDeletion() throws Exception {
    String data = body(DELETE, CARD, "test", IDENTITY
      + "\"user_card_code\":\"0003\",\"user_card_state\":\"INVALID\",\"invalid_reason\":\"用户删除\"}");
    MemberCardNotifyResult notice = service.parseCardNotification(data, sign(data));
    assertEquals(notice.getRawData().getEventType(), DELETE);
    assertEquals(notice.getResult().getUserCardCode(), "0003");
    assertEquals(notice.getResult().getInvalidReason(), "用户删除");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingHeader() throws Exception {
    service.parseCardNotification(body(CREATE, CARD, null, IDENTITY + "\"user_card_state\":\"EFFECTIVE\"}"), null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsChangedBody() throws Exception {
    String data = body(CREATE, CARD, null, IDENTITY + "\"user_card_state\":\"EFFECTIVE\"}");
    service.parseCardNotification(data + " ", sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOtherEvents() throws Exception {
    String data = body("OTHER.CREATE", CARD, null, IDENTITY + "\"user_card_state\":\"EFFECTIVE\"}");
    service.parseCardNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingMemberIdentity() throws Exception {
    String data = body(DELETE, CARD, null, "{\"user_card_state\":\"INVALID\"}");
    service.parseCardNotification(data, sign(data));
  }

  private static final String EXCHANGE = "BRAND_MEMBER_CARD_SP.POINT_EXCHANGE_COUPON";

  private String exchangeBody(String points) {
    return body(EXCHANGE, "point_coupon", null, IDENTITY
      + "\"user_card_code\":\"0003\",\"appid\":\"app\",\"record_id\":\"record\","
      + "\"exchange_coupon_template_id\":\"template\",\"product_coupon_id\":\"product\","
      + "\"product_coupon_stock_type\":\"PRODUCT_COUPON_STOCK_TYPE_BRAND_FAVOR\",\"stock_id\":\"stock\","
      + "\"deduct_points\":" + points + "}");
  }

  @Test
  public void readsFullUnsignedExchangePoints() throws Exception {
    String data = exchangeBody("18446744073709551615");
    PointsExchangeNotifyResult result = service.parsePointsExchangeNotification(data, sign(data));
    assertEquals(result.getRawData().getEventType(), EXCHANGE);
    PointsExchangeEvent event = result.getResult();
    assertEquals(event.getDeductPoints().toString(), "18446744073709551615");
    assertEquals(event.getStockId(), "stock");
    assertEquals(event.getRecordId(), "record");
    assertEquals(event.getAppid(), "app");
    assertEquals(event.getUserCardCode(), "0003");
    assertEquals(event.getExchangeCouponTemplateId(), "template");
    assertEquals(event.getProductCouponId(), "product");
    assertEquals(event.getProductCouponStockType(), "PRODUCT_COUPON_STOCK_TYPE_BRAND_FAVOR");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsExchangePointsOverflow() throws Exception {
    String data = exchangeBody("18446744073709551616");
    service.parsePointsExchangeNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidExchangeSignature() throws Exception {
    String data = exchangeBody("42");
    service.parsePointsExchangeNotification(data + " ", sign(data));
  }

  private static final String SYNC = "BRAND_MEMBER_CARD_SP.SYNC_USER_POINT";

  @Test
  public void readsBalanceQuery() throws Exception {
    String data = body(SYNC, "sync_user_point", "test", IDENTITY + "\"user_card_code\":\"0007\"}");
    PointsSyncNotifyResult result = service.parsePointsSyncNotification(data, sign(data));
    assertEquals(result.getRawData().getEventType(), SYNC);
    assertEquals(result.getResult().getBrandId(), "01");
    assertEquals(result.getResult().getCardId(), "02");
    assertEquals(result.getResult().getOpenId(), "user");
    assertEquals(result.getResult().getUserCardCode(), "0007");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresCodeForBalanceQuery() throws Exception {
    String data = body(SYNC, "sync_user_point", null, IDENTITY + "\"user_card_code\":null}");
    service.parsePointsSyncNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void distinguishesExchangeFromBalanceQuery() throws Exception {
    String data = exchangeBody("10");
    service.parsePointsSyncNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUnsignedBalanceQuery() throws Exception {
    String data = body(SYNC, "sync_user_point", null, IDENTITY + "\"user_card_code\":\"0007\"}");
    service.parsePointsSyncNotification(data, null);
  }
}
