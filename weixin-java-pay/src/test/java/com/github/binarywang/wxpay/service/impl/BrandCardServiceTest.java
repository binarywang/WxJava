package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandcard.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandCardService;
import java.util.Arrays;
import java.util.Collections;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class BrandCardServiceTest {
  private MarketingApiTestClient client;
  private BrandCardService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getBrandCardService();
  }

  @Test
  public void exposesServiceOnV3Clients() {
    assertSame(client.getBrandCardService(), service);
    assertNotNull(new WxPayServiceHttpComponentsImpl().getBrandCardService());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedClient() {
    new WxPayServiceJoddHttpImpl().getBrandCardService();
  }

  private BrandCardConfig config() {
    return new BrandCardConfig().setBrandId("01").setBusinessCode("code_1")
      .setBrandCustomerService(new BrandCardConfig.CustomerService().setCustomerServiceType("WECOM")
        .setCustomerServicePath("https://example.com/support"));
  }

  private BrandCardConfig.ServiceItem web(String category) {
    return new BrandCardConfig.ServiceItem().setServiceClassifyName(category).setServiceName("帮助")
      .setServiceJumpType("JUMP_WEB_PAGE").setServiceJumpPath("https://example.com/help?a=1&b=2");
  }

  @Test
  public void submitsCompleteConfigInDisplayOrder() throws Exception {
    client.expect("POST", "/v3/brand/card/card-configs",
      "{\"business_code\":\"code_1\",\"applyment_id\":\"0002\",\"brand_id\":\"01\","
        + "\"card_preview_url\":\"https://example.com/preview\",\"url_expired_time\":\"2027-01-02T00:00:00Z\"}");
    BrandCardConfig.ServiceItem mini = web("自助").setServiceName("订单").setServiceJumpType("JUMP_MINI_PROGRAM")
      .setServiceJumpPath("pages/order").setAppid("app");
    BrandCardPreview result = service.submitConfig(config()
      .setBrandMiniProgramInfo(new BrandCardConfig.MiniProgram().setAppid("app").setDefaultJumpPath("pages/index")
        .setButtonText("前往")).setServiceList(Arrays.asList(web("自助"), mini)));
    assertEquals(client.body.getAsJsonObject("brand_customer_service").get("customer_service_type").getAsString(), "WECOM");
    assertEquals(client.body.getAsJsonObject("brand_mini_program_info").get("default_jump_path").getAsString(), "pages/index");
    assertEquals(client.body.getAsJsonArray("service_list").get(0).getAsJsonObject().get("service_jump_path").getAsString(),
      "https://example.com/help?a=1&b=2");
    assertEquals(client.body.getAsJsonArray("service_list").get(1).getAsJsonObject().get("appid").getAsString(), "app");
    assertEquals(result.getApplymentId(), "0002");
    assertEquals(result.getCardPreviewUrl(), "https://example.com/preview");
    assertEquals(result.getUrlExpiredTime(), "2027-01-02T00:00:00Z");
  }

  @Test
  public void allowsEmptyServicesAndPhoneSupport() throws Exception {
    client.expect("POST", "/v3/brand/card/card-configs", "{\"applyment_id\":\"1\"}");
    service.submitConfig(config().setBrandCustomerService(new BrandCardConfig.CustomerService().setCustomerServiceType("SERVICE_PHONE")
      .setCustomerServicePhone("000000")).setServiceList(Collections.<BrandCardConfig.ServiceItem>emptyList()));
    assertEquals(client.body.getAsJsonArray("service_list").size(), 0);
    assertFalse(client.body.has("brand_mini_program_info"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresCustomMiniProgramPath() throws Exception {
    service.submitConfig(config().setBrandCustomerService(new BrandCardConfig.CustomerService().setCustomerServiceType("CUSTOMIZE_MP")
      .setAppid("app")));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOneService() throws Exception {
    service.submitConfig(config().setServiceList(Collections.singletonList(web("1"))));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsFourthCategory() throws Exception {
    service.submitConfig(config().setServiceList(Arrays.asList(web("1"), web("2"), web("3"), web("4"))));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsSixthItemInCategory() throws Exception {
    service.submitConfig(config().setServiceList(Collections.nCopies(6, web("1"))));
  }

  private BrandCardApplication byCode() {
    return new BrandCardApplication().setBrandId("01").setBusinessCode("code_1");
  }

  private BrandCardApplication byId() {
    return new BrandCardApplication().setBrandId("01").setApplymentId("0002");
  }

  @Test
  public void submitsImmediateAndScheduledPublication() throws Exception {
    client.expect("POST", "/v3/brand/card/card-configs/publish",
      "{\"applyment_id\":\"0002\",\"brand_id\":\"01\",\"publish_type\":\"IMMEDIATE_PUBLISH\"}");
    assertEquals(service.publishConfig(byCode(), "IMMEDIATE_PUBLISH", null).getApplymentId(), "0002");
    assertEquals(client.body.toString(), "{\"business_code\":\"code_1\",\"brand_id\":\"01\","
      + "\"publish_type\":\"IMMEDIATE_PUBLISH\"}");
    String time = "2027-01-01T12:00:00+08:00";
    client.expect("POST", "/v3/brand/card/card-configs/publish",
      "{\"publish_type\":\"SCHEDULED_PUBLISH\",\"scheduled_publish_time\":\"" + time + "\"}");
    assertEquals(service.publishConfig(byId(), "SCHEDULED_PUBLISH", time).getScheduledPublishTime(), time);
    assertEquals(client.body.get("scheduled_publish_time").getAsString(), time);
    assertEquals(client.body.get("applyment_id").getAsString(), "0002");
    assertFalse(client.body.has("business_code"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresScheduledTime() throws Exception {
    service.publishConfig(byId(), "SCHEDULED_PUBLISH", null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsAmbiguousApplication() throws Exception {
    service.publishConfig(byCode().setApplymentId("0002"), "IMMEDIATE_PUBLISH", null);
  }

  @Test
  public void cancelsUnpublishedConfig() throws Exception {
    client.expect("POST", "/v3/brand/card/card-configs/cancel-applyment",
      "{\"business_code\":\"code_1\",\"applyment_id\":\"0002\",\"brand_id\":\"01\",\"applyment_state\":\"CANCELED\"}");
    BrandCardConfigStatus result = service.cancelConfig(byId());
    assertEquals(client.body.toString(), "{\"applyment_id\":\"0002\",\"brand_id\":\"01\"}");
    assertEquals(result.getBusinessCode(), "code_1");
    assertEquals(result.getApplymentState(), "CANCELED");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingApplicationIdAndCode() throws Exception {
    service.cancelConfig(new BrandCardApplication().setBrandId("01"));
  }

  @Test
  public void queriesConfigByEitherIdentifier() throws Exception {
    client.expect("GET", "/v3/brand/card/card-configs?brand_id=01&business_code=code_1",
      "{\"applyment_state\":\"AUDIT_REJECTED\",\"reject_reason\":\"资料不完整\"}");
    assertEquals(service.queryConfig(byCode()).getRejectReason(), "资料不完整");
    client.expect("GET", "/v3/brand/card/card-configs?brand_id=b%26c&applyment_id=01%2B2",
      "{\"applyment_state\":\"PUBLISHED\",\"scheduled_publish_time\":\"2027-01-01T10:00:00Z\","
        + "\"actual_publish_time\":\"2027-01-01T10:05:00Z\"}");
    BrandCardConfigStatus result = service.queryConfig(byId().setBrandId("b&c").setApplymentId("01+2"));
    assertEquals(result.getScheduledPublishTime(), "2027-01-01T10:00:00Z");
    assertEquals(result.getActualPublishTime(), "2027-01-01T10:05:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsBadBusinessCode() throws Exception {
    service.queryConfig(byCode().setBusinessCode("one&two"));
  }

  @Test
  public void refreshesPreviewBeforePublishing() throws Exception {
    client.expect("GET", "/v3/brand/card/card-configs/preview-url?brand_id=01&applyment_id=0002",
      "{\"card_preview_url\":\"https://example.com/new\",\"url_expired_time\":\"2027-01-01T12:00:00Z\"}");
    BrandCardPreview preview = service.getPreviewUrl(byId());
    assertEquals(preview.getCardPreviewUrl(), "https://example.com/new");
    assertEquals(preview.getUrlExpiredTime(), "2027-01-01T12:00:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresPreviewBrand() throws Exception {
    service.getPreviewUrl(byId().setBrandId(null));
  }
}
