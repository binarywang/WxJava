package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.productcoupon.*;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.testng.Assert.assertEquals;

public class ProductCouponBundleServiceTest {

  @Test
  public void createStockBundle() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_list\":[{\"stock_id\":\"stock\"}]}");
    CreateStockBundleRequest request = new CreateStockBundleRequest()
      .setOutRequestNo("request")
      .setStockBundle(new StockBundleSettings()
        .setProgressiveBundleUsageRule(new ProgressiveBundleRuleSettings()
          .setNormalCouponList(Collections.singletonList(new NormalCoupon()
            .setDiscountAmount(100L)))))
      .setBrandId("brand");
    StockBundleResult result = client.getProductCouponService().createStockBundle("product_coupon_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "-bundles",
      "{\"out_request_no\":\"request\","
      + "\"stock_bundle\":{\"progressive_bundle_usage_rule\":{\"normal_coupon_list\":[{\"discount_amo"
      + "unt\":100}]}},\"brand_id\":\"brand\"}");
    assertEquals(result.getStockList().get(0).getStockId(), "stock");
  }

  @Test
  public void updateStockBundle() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_list\":[{\"stock_id\":\"stock\"}]}");
    UpdateStockRequest request = new UpdateStockRequest()
      .setOutRequestNo("request")
      .setRemark("bundle")
      .setBrandId("brand");
    StockBundleResult result = client.getProductCouponService().updateStockBundle("product_coupon_id /+", "stock_bundle_id /+", request);
    client.check("PATCH", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "-bundles/stock_bundle_id%20%2F%2B",
      "{\"out_request_no\":\"request\",\"remark\":\"bundle\",\"brand_id\":\"brand\"}");
    assertEquals(result.getStockList().get(0).getStockId(), "stock");
  }

  @Test
  public void updateStockBundleBudget() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_list\":[{\"stock_id\":\"stock\"}]}");
    UpdateStockBudgetRequest request = new UpdateStockBudgetRequest()
      .setOutRequestNo("request")
      .setUpdateMode("INCREASE")
      .setTargetMaxCountPerDay(99L)
      .setBrandId("brand");
    StockBundleResult result = client.getProductCouponService().updateStockBundleBudget("product_coupon_id /+", "stock_bundle_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "-bundles/stock_bundle_id%20%2F%2B/update-budget",
      "{\"out_request_no\":\"request\",\"update_mode\":\"INCREASE\",\"target_max_count_per_day\":99,"
      + "\"brand_id\":\"brand\"}");
    assertEquals(result.getStockList().get(0).getStockId(), "stock");
  }

  @Test
  public void associateBundleStores() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"failed_store_list\":[{\"code\":\"fail\"}]}");
    AssociateStoresRequest request = new AssociateStoresRequest()
      .setStoreList(Collections.singletonList(new CouponStore()
        .setStoreId("shop")))
      .setBrandId("brand");
    StoreAssociationResult result = client.getProductCouponService().associateBundleStores("product_coupon_id /+", "stock_bundle_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "-bundles/stock_bundle_id%20%2F%2B/associate-stores",
      "{\"store_list\":[{\"store_id\":\"shop\"}],\"brand_id\":\"brand\"}");
    assertEquals(result.getFailedStoreList().get(0).getCode(), "fail");
  }

  @Test
  public void disassociateBundleStores() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"failed_store_list\":[{\"code\":\"fail\"}]}");
    AssociateStoresRequest request = new AssociateStoresRequest()
      .setStoreList(Collections.singletonList(new CouponStore()
        .setStoreId("shop")))
      .setBrandId("brand");
    StoreAssociationResult result = client.getProductCouponService().disassociateBundleStores("product_coupon_id /+", "stock_bundle_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "-bundles/stock_bundle_id%20%2F%2B/disassociate-stores",
      "{\"store_list\":[{\"store_id\":\"shop\"}],\"brand_id\":\"brand\"}");
    assertEquals(result.getFailedStoreList().get(0).getCode(), "fail");
  }

  @Test
  public void sendCouponBundle() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"user_product_coupon_list\":[{\"coupon_code\":\"code\"}]}");
    SendCouponBundleRequest request = new SendCouponBundleRequest()
      .setProductCouponId("product")
      .setStockBundleId("bundle")
      .setAppid("app")
      .setSendRequestNo("send")
      .setBrandId("brand");
    UserCouponBundle result = client.getProductCouponService().sendCouponBundle("openid /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupon-bundles",
      "{\"product_coupon_id\":\"product\",\"stock_bundle_id\":\"bundle\",\"appid\":\"app\","
      + "\"send_request_no\":\"send\",\"brand_id\":\"brand\"}");
    assertEquals(result.getUserProductCouponList().get(0).getCouponCode(), "code");
  }

  @Test
  public void preSendCouponBundle() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"token\":\"token\"}");
    PreSendCouponBundleRequest request = new PreSendCouponBundleRequest()
      .setProductCouponId("product")
      .setStockBundleId("bundle")
      .setAppid("app")
      .setSendRequestNo("send")
      .setBrandId("brand");
    PreSendCouponResult result = client.getProductCouponService().preSendCouponBundle("openid /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/pre-send-coupon-bundle",
      "{\"product_coupon_id\":\"product\",\"stock_bundle_id\":\"bundle\",\"appid\":\"app\","
      + "\"send_request_no\":\"send\",\"brand_id\":\"brand\"}");
    assertEquals(result.getToken(), "token");
  }

  @Test
  public void deactivateCouponBundle() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"user_product_coupon_list\":[{\"coupon_code\":\"code\"}]}");
    DeactivateCouponBundleRequest request = new DeactivateCouponBundleRequest()
      .setProductCouponId("product")
      .setStockBundleId("bundle")
      .setAppid("app")
      .setOutRequestNo("request")
      .setDeactivateReason("expired")
      .setBrandId("brand");
    UserCouponBundle result = client.getProductCouponService().deactivateCouponBundle("openid /+", "user_coupon_bundle_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupon-bundles/user_coupon"
      + "_bundle_id%20%2F%2B/deactivate",
      "{\"product_coupon_id\":\"product\",\"stock_bundle_id\":\"bundle\",\"appid\":\"app\","
      + "\"out_request_no\":\"request\",\"deactivate_reason\":\"expired\",\"brand_id\":\"brand\"}");
    assertEquals(result.getUserProductCouponList().get(0).getCouponCode(), "code");
  }
}
