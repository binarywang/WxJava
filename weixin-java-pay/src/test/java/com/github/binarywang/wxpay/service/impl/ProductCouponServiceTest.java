package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.productcoupon.*;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.testng.Assert.assertEquals;

public class ProductCouponServiceTest {

  @Test
  public void createCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock\":{\"stock_id\":\"id\"}}");
    CreateCouponRequest request = new CreateCouponRequest()
      .setOutRequestNo("request")
      .setScope("ALL")
      .setType("NORMAL")
      .setUsageMode("SINGLE")
      .setDisplayInfo(new DisplayInfo()
        .setName("测试")
        .setBackgroundUrl("bg"))
      .setStock(new StockSettings()
        .setStockSendRule(new StockSendRule()
          .setMaxCount(5000000000L)))
      .setBrandId("brand");
    ProductCoupon result = client.getProductCouponService().createCoupon(request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons",
      "{\"out_request_no\":\"request\",\"scope\":\"ALL\",\"type\":\"NORMAL\",\"usage_mode\":\"SINGLE\","
      + "\"display_info\":{\"name\":\"测试\",\"background_url\":\"bg\"},"
      + "\"stock\":{\"stock_send_rule\":{\"max_count\":5000000000}},\"brand_id\":\"brand\"}");
    assertEquals(result.getStock().getStockId(), "id");
  }

  @Test
  public void updateCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"product_coupon_id\":\"product\"}");
    UpdateCouponRequest request = new UpdateCouponRequest()
      .setOutRequestNo("request")
      .setBrandId("brand")
      .setAvailableProductNoList(Collections.singletonList("item"));
    ProductCoupon result = client.getProductCouponService().updateCoupon("product_coupon_id /+", request);
    client.check("PATCH", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B",
      "{\"out_request_no\":\"request\",\"brand_id\":\"brand\",\"available_product_no_list\":[\"item\"]}");
    assertEquals(result.getProductCouponId(), "product");
  }

  @Test
  public void getCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"product_coupon_id\":\"product\"}");
    GetCouponRequest request = new GetCouponRequest()
      .setBrandId("brand");
    ProductCoupon result = client.getProductCouponService().getCoupon("product_coupon_id /+", request);
    client.check("GET", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B?brand"
      + "_id=brand",
      null);
    assertEquals(result.getProductCouponId(), "product");
  }

  @Test
  public void deactivateCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"product_coupon_id\":\"product\"}");
    DeactivateCouponRequest request = new DeactivateCouponRequest()
      .setOutRequestNo("request")
      .setDeactivateReason("expired")
      .setBrandId("brand");
    ProductCoupon result = client.getProductCouponService().deactivateCoupon("product_coupon_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/deact"
      + "ivate",
      "{\"out_request_no\":\"request\",\"deactivate_reason\":\"expired\",\"brand_id\":\"brand\"}");
    assertEquals(result.getProductCouponId(), "product");
  }

  @Test
  public void createProgressiveBundle() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient(
      "{\"stock_bundle\":{\"stock_bundle_id\":\"bundle\",\"stock_list\":[{\"stock_id\":\"stock\"}]}}");
    CreateCouponRequest request = new CreateCouponRequest()
      .setUsageMode("PROGRESSIVE_BUNDLE")
      .setProgressiveBundleUsageInfo(new ProgressiveBundleUsageInfo().setCount(2))
      .setStockBundle(new StockBundleSettings().setRemark("bundle"));
    ProductCoupon result = client.getProductCouponService().createCoupon(request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons",
      "{\"usage_mode\":\"PROGRESSIVE_BUNDLE\",\"progressive_bundle_usage_info\":{\"count\":2},"
        + "\"stock_bundle\":{\"remark\":\"bundle\"}}");
    assertEquals(result.getStockBundle().getStockList().get(0).getStockId(), "stock");
  }

  @Test(expectedExceptions = UnsupportedOperationException.class, expectedExceptionsMessageRegExp = ".*APIv3 商品券.*")
  public void rejectUnsupportedJoddClient() {
    new WxPayServiceJoddHttpImpl().getProductCouponService();
  }
}
