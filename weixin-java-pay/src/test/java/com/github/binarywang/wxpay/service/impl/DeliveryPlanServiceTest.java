package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.deliveryplan.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.DeliveryPlanService;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class DeliveryPlanServiceTest {
  private MarketingApiTestClient client;
  private DeliveryPlanService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getDeliveryPlanService();
  }

  @Test
  public void exposesServiceOnV3Clients() {
    assertSame(client.getDeliveryPlanService(), service);
    assertNotNull(new WxPayServiceHttpComponentsImpl().getDeliveryPlanService());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedClient() {
    new WxPayServiceJoddHttpImpl().getDeliveryPlanService();
  }

  private CreateDeliveryPlanRequest request() {
    return new CreateDeliveryPlanRequest().setOutRequestNo("test_1").setBrandId("b").setProductCouponId("p")
      .setReuseCouponConfig(true).setStockId("s");
  }

  @Test
  public void createsSingleCouponPlanWithDefaults() throws Exception {
    client.expect("POST", "/v3/marketing/partner/delivery-plan/delivery-plans",
      "{\"plan\":{\"plan_id\":\"001\",\"plan_state\":\"CREATED\",\"stock_id\":\"s\",\"reuse_coupon_config\":true}}");
    DeliveryPlan plan = service.create(request()).getPlan();
    assertEquals(client.body.toString(), "{\"out_request_no\":\"test_1\",\"brand_id\":\"b\","
      + "\"product_coupon_id\":\"p\",\"stock_id\":\"s\",\"reuse_coupon_config\":true}");
    assertEquals(plan.getPlanId(), "001");
    assertEquals(plan.getPlanState(), "CREATED");
    assertTrue(plan.getReuseCouponConfig());
  }

  @Test
  public void sendsCustomBundleConfiguration() throws Exception {
    client.expect("POST", "/v3/marketing/partner/delivery-plan/delivery-plans",
      "{\"plan\":{\"stock_bundle_id\":\"g\",\"total_count\":3000000000,\"exclude_expired_coupon_from_limit\":false}}");
    CreateDeliveryPlanRequest custom = request().setStockId(null).setUsageMode("PROGRESSIVE_BUNDLE")
      .setStockBundleId("g").setReuseCouponConfig(false).setPlanName("春日").setTotalCount(3000000000L)
      .setExcludeExpiredCouponFromLimit(false);
    DeliveryPlan plan = service.create(custom).getPlan();
    assertFalse(client.body.has("stock_id"));
    assertFalse(client.body.has("user_limit"));
    assertFalse(client.body.has("delivery_start_time"));
    assertEquals(client.body.get("stock_bundle_id").getAsString(), "g");
    assertFalse(client.body.get("reuse_coupon_config").getAsBoolean());
    assertFalse(client.body.get("exclude_expired_coupon_from_limit").getAsBoolean());
    assertEquals(plan.getTotalCount().longValue(), 3000000000L);
    assertFalse(plan.getExcludeExpiredCouponFromLimit());
    service.create(custom.setUserLimit(2L).setDailyLimit(100L).setRecommendWord("推荐")
      .setDeliveryStartTime("2027-01-01T00:00:00+08:00").setDeliveryEndTime("2027-02-01T00:00:00+08:00"));
    assertEquals(client.body.get("daily_limit").getAsLong(), 100L);
    assertEquals(client.body.get("delivery_end_time").getAsString(), "2027-02-01T00:00:00+08:00");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsConflictingStockIds() throws Exception {
    service.create(request().setUsageMode("PROGRESSIVE_BUNDLE").setStockBundleId("g"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresSingleStockIdByDefault() throws Exception {
    service.create(request().setStockId(null));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresCustomPlanNameAndCount() throws Exception {
    service.create(request().setReuseCouponConfig(false));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresValidRequestNo() throws Exception {
    service.create(request().setOutRequestNo("x"));
  }

  @Test
  public void listsByBrandAndOptionalFilters() throws Exception {
    String path = "/v3/marketing/partner/delivery-plan/delivery-plans/b%2F1/delivery-plans";
    client.expect("GET", path, "{\"total_count\":0}");
    assertNull(service.list("b/1", null).getPlanList());
    client.expect("GET", path + "?page_size=50&offset=0&plan_state=DELIVERING&audit_state=AUDIT_PASSED&plan_id=p%2B1",
      "{\"total_count\":1,\"plan_list\":[{\"plan_id\":\"p+1\",\"daily_limit\":5}]}");
    DeliveryPlanPage page = service.list("b/1", new DeliveryPlanQuery().setPageSize(50).setOffset(0)
      .setPlanState("DELIVERING").setAuditState("AUDIT_PASSED").setPlanId("p+1"));
    assertEquals(page.getTotalCount().longValue(), 1L);
    assertEquals(page.getPlanList().get(0).getDailyLimit().longValue(), 5L);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOversizedPage() throws Exception {
    service.list("brand", new DeliveryPlanQuery().setPageSize(51));
  }

  @Test
  public void patchesOnlySpecifiedFields() throws Exception {
    client.expect("PATCH", "/v3/marketing/partner/delivery-plan/delivery-plans/p%201",
      "{\"plan\":{\"plan_id\":\"p 1\",\"recommend_word\":\"春日\"}}");
    DeliveryPlan plan = service.update("p 1", "test-2", new DeliveryPlanChanges().setRecommendWord("春日")).getPlan();
    assertEquals(client.body.toString(), "{\"modify_content\":{\"recommend_word\":\"春日\"},\"out_request_no\":\"test-2\"}");
    assertEquals(plan.getRecommendWord(), "春日");
    service.update("p 1", "test-3", new DeliveryPlanChanges().setPlanName("新版").setTotalCount(123456L)
      .setUserLimit(5L).setDailyLimit(50L).setDeliveryEndTime("2027-01-01T00:00:00Z"));
    assertEquals(client.body.getAsJsonObject("modify_content").get("total_count").getAsLong(), 123456L);
    assertEquals(client.body.getAsJsonObject("modify_content").size(), 5);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsEmptyChanges() throws Exception {
    service.update("p", "test-4", new DeliveryPlanChanges());
  }

  @Test
  public void terminatesWithoutBodyOrResponse() throws Exception {
    client.expect("POST", "/v3/marketing/partner/delivery-plan/delivery-plans/123/terminate", "");
    service.terminate("123");
    assertNull(client.body);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingPlanId() throws Exception {
    service.terminate(" ");
  }

  @Test
  public void setsServiceProviderNotifyUrl() throws Exception {
    String url = "https://example.com/notify";
    client.expect("POST", "/v3/marketing/partner/delivery-plan/001/notify-url",
      "{\"notify_url\":\"https://example.com/notify\"}");
    assertEquals(service.setNotifyUrl("001", url).getNotifyUrl(), url);
    assertEquals(client.body.get("notify_url").getAsString(), url);
    assertEquals(client.body.size(), 1);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsBlankNotifyUrl() throws Exception {
    service.setNotifyUrl("001", "");
  }
}
