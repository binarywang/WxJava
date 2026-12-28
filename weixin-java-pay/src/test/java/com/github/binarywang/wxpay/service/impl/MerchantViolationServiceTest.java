package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.MerchantViolationNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MerchantViolationService;
import com.github.binarywang.wxpay.testbase.ApiTestModule;
import com.github.binarywang.wxpay.v3.auth.CertificatesVerifier;
import com.github.binarywang.wxpay.v3.util.PemUtils;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class MerchantViolationServiceTest {
  private MarketingApiTestClient client;
  private MerchantViolationService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getMerchantViolationService();
  }

  @Test
  public void exposesServiceOnV3Clients() {
    assertSame(client.getMerchantViolationService(), service);
    assertNotNull(new WxPayServiceHttpComponentsImpl().getMerchantViolationService());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedClient() {
    new WxPayServiceJoddHttpImpl().getMerchantViolationService();
  }

  @Test
  public void readsExistingAddress() throws Exception {
    client.expect("GET", "/v3/merchant-risk-manage/violation-notifications", "{\"notify_url\":\"https://example.test/notify\"}");
    assertEquals(service.getNotifyUrl().getNotifyUrl(), "https://example.test/notify");
    assertNull(client.body);
  }

  @Test
  public void acceptsMissingAddress() throws Exception {
    client.expect("GET", "/v3/merchant-risk-manage/violation-notifications", "{}");
    assertNull(service.getNotifyUrl().getNotifyUrl());
  }

  @Test
  public void deletesWithoutRequestOrResponseBody() throws Exception {
    client.expect("DELETE", "/v3/merchant-risk-manage/violation-notifications", "");
    service.deleteNotifyUrl();
    assertNull(client.body);
  }

  private MerchantViolationService parser;

  @BeforeClass
  public void setUpParser() {
    WxPayServiceImpl pay = new WxPayServiceImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(ApiTestModule.MOCK_API_V3_KEY);
    byte[] pem = ApiTestModule.getPlatformCertPem().getBytes(StandardCharsets.UTF_8);
    config.setVerifier(new CertificatesVerifier(Collections.singletonList(
      PemUtils.loadCertificate(new ByteArrayInputStream(pem)))));
    pay.setConfig(config);
    parser = pay.getMerchantViolationService();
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

  private static final String RECORD = "{\"sub_mchid\":\"0002\",\"company_name\":\"测试商户\","
    + "\"record_id\":\"r1\",\"punish_plan\":\"方案\",\"punish_time\":\"2026-01-01T00:00:00+08:00\","
    + "\"punish_description\":\"说明\",\"risk_type\":\"TEST\",\"risk_description\":\"测试\"}";

  @Test
  public void verifiesAndDecryptsDispositionEvents() throws Exception {
    for (String type : new String[]{"VIOLATION.PUNISH", "VIOLATION.INTERCEPT", "VIOLATION.APPEAL"}) {
      String data = body(type, "violation", null, RECORD);
      MerchantViolationNotifyResult notify = parser.parseNotification(data, sign(data));
      assertEquals(notify.getRawData().getEventType(), type);
      assertEquals(notify.getResult().getSubMchId(), "0002");
      assertEquals(notify.getResult().getCompanyName(), "测试商户");
      assertEquals(notify.getResult().getRecordId(), "r1");
      assertEquals(notify.getResult().getPunishPlan(), "方案");
      assertEquals(notify.getResult().getPunishTime(), "2026-01-01T00:00:00+08:00");
      assertEquals(notify.getResult().getPunishDescription(), "说明");
      assertEquals(notify.getResult().getRiskType(), "TEST");
      assertEquals(notify.getResult().getRiskDescription(), "测试");
    }
  }

  @Test
  public void supportsResourceTypeInFieldDescription() throws Exception {
    String data = body("VIOLATION.PUNISH", "complaint", "test", RECORD);
    assertEquals(parser.parseNotification(data, sign(data)).getResult().getRecordId(), "r1");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUnrelatedComplaint() throws Exception {
    String data = body("COMPLAINT.CREATE", "complaint", null, RECORD);
    parser.parseNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingHeader() throws Exception {
    parser.parseNotification(body("VIOLATION.INTERCEPT", "violation", null, RECORD), null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsChangedBody() throws Exception {
    String data = body("VIOLATION.APPEAL", "violation", null, RECORD);
    parser.parseNotification(data + " ", sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresRecordId() throws Exception {
    String data = body("VIOLATION.PUNISH", "violation", null, "{\"sub_mchid\":\"0002\"}");
    parser.parseNotification(data, sign(data));
  }
}
