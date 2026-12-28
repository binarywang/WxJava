package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandmembercard.MemberCardNotifyResult;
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
}
