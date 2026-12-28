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

  private BrandCardLink link(String scene) {
    return new BrandCardLink().setBrandId("01").setPaymentScene(scene);
  }

  @Test
  public void submitsSceneSpecificCardLinks() throws Exception {
    client.expect("POST", "/v3/brand/card/card-links",
      "{\"business_code\":\"order_1\",\"brand_id\":\"01\",\"payment_scene\":\"MINI_PROGRAM\","
        + "\"appid\":\"app\",\"card_link_mchid\":\"0002\"}");
    BrandCardLinkApplication result = service.applyLink("order_1", link("MINI_PROGRAM").setAppid("app").setCardLinkMchid("0002"));
    assertEquals(client.body.toString(), "{\"brand_id\":\"01\",\"payment_scene\":\"MINI_PROGRAM\","
      + "\"appid\":\"app\",\"card_link_mchid\":\"0002\",\"business_code\":\"order_1\"}");
    assertEquals(result.getCardLinkMchid(), "0002");
    assertEquals(result.getBusinessCode(), "order_1");
    service.applyLink("order_2", link("APP").setAppid("app"));
    assertFalse(client.body.has("card_link_mchid"));
    service.applyLink("order_3", link("PAYMENT_CODE").setCardLinkMchid("0003"));
    assertFalse(client.body.has("appid"));
    String serviceId = "00000000000000000000000000000001";
    service.applyLink("order_4", link("PAYMENT_SCORE").setServiceId(serviceId));
    assertEquals(client.body.get("service_id").getAsString(), serviceId);
    assertFalse(client.body.has("appid"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsAppMerchantNumber() throws Exception {
    service.applyLink("order_1", link("APP").setAppid("app").setCardLinkMchid("02"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresScoreServiceId() throws Exception {
    service.applyLink("order_1", link("PAYMENT_SCORE").setServiceId("1"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresPaymentCodeMerchant() throws Exception {
    service.applyLink("order_1", link("PAYMENT_CODE"));
  }

  @Test
  public void unbindsEffectiveLinkWithoutApplicationFields() throws Exception {
    client.expect("POST", "/v3/brand/card/card-links/unbind-card-link",
      "{\"brand_id\":\"01\",\"payment_scene\":\"APP\",\"appid\":\"app\"}");
    BrandCardLink rule = new BrandCardLinkApplication().setBusinessCode("old_1")
      .setBrandId("01").setPaymentScene("APP").setAppid("app");
    assertEquals(service.unbindLink(rule).getAppid(), "app");
    assertEquals(client.body.toString(), "{\"brand_id\":\"01\",\"payment_scene\":\"APP\",\"appid\":\"app\"}");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresMiniProgramIdToUnbind() throws Exception {
    service.unbindLink(link("MINI_PROGRAM").setCardLinkMchid("002"));
  }

  @Test
  public void cancelsPendingLinkByBusinessCode() throws Exception {
    client.expect("POST", "/v3/brand/card/card-links/cancel-applyment", "{\"business_code\":\"pending_1\",\"brand_id\":\"01\"}");
    BrandCardLinkApplication result = service.cancelLink("01", "pending_1");
    assertEquals(client.body.toString(), "{\"business_code\":\"pending_1\",\"brand_id\":\"01\"}");
    assertEquals(result.getBusinessCode(), "pending_1");
    assertEquals(result.getBrandId(), "01");
    assertNull(result.getPaymentScene());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresPendingApplicationCode() throws Exception {
    service.cancelLink("01", null);
  }

  @Test
  public void listsCurrentLinksWithAppIdGroups() throws Exception {
    String path = "/v3/brand/card/card-links?brand_id=01";
    client.expect("GET", path, "{\"total_num\":0,\"brand_id\":\"01\"}");
    assertNull(service.listActiveLinks("01", null, null, null).getActiveLinkList());
    client.expect("GET", path + "&payment_scene=MINI_PROGRAM&page_index=1&page_size=50",
      "{\"brand_id\":\"01\",\"total_num\":1,\"page_index\":1,\"page_size\":50,"
        + "\"active_link_list\":[{\"payment_scene\":\"MINI_PROGRAM\",\"appid_list\":[\"a\",\"b\"],"
        + "\"card_link_mchid\":\"0003\"}]}");
    BrandCardLinkPage page = service.listActiveLinks("01", "MINI_PROGRAM", 1, 50);
    assertEquals(page.getTotalNum().longValue(), 1L);
    assertEquals(page.getPageSize().intValue(), 50);
    assertEquals(page.getActiveLinkList().get(0).getAppidList(), Arrays.asList("a", "b"));
    assertEquals(page.getActiveLinkList().get(0).getCardLinkMchid(), "0003");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsZeroPage() throws Exception {
    service.listActiveLinks("01", null, 0, 20);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsLargePage() throws Exception {
    service.listActiveLinks("01", null, 1, 51);
  }

  @Test
  public void queriesLinkApplicationByBusinessCode() throws Exception {
    client.expect("GET", "/v3/brand/card/card-links/business-code/code_1?brand_id=b%2B1",
      "{\"configuration_state\":\"AUDIT_REJECT\",\"payment_scene\":\"APP\",\"appid\":\"app\","
        + "\"brand_id\":\"b+1\",\"business_code\":\"code_1\",\"reject_reason\":\"不符合要求\"}");
    BrandCardLinkApplication result = service.queryLinkApplication("b+1", "code_1");
    assertEquals(result.getConfigurationState(), "AUDIT_REJECT");
    assertEquals(result.getRejectReason(), "不符合要求");
    assertEquals(result.getAppid(), "app");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsNonIdentifierPath() throws Exception {
    service.queryLinkApplication("01", "a/b");
  }
}
