package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.productcoupon.*;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.testng.Assert.assertEquals;

public class ProductCouponUserServiceTest {

  @Test
  public void sendCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"coupon_code\":\"code\"}");
    SendCouponRequest request = new SendCouponRequest()
      .setProductCouponId("product")
      .setStockId("stock")
      .setAppid("app")
      .setSendRequestNo("send")
      .setBrandId("brand")
      .setCouponTagInfo(new CouponTagInfo()
        .setCouponTagList(Collections.singletonList("tag")));
    UserCoupon result = client.getProductCouponService().sendCoupon("openid /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupons",
      "{\"product_coupon_id\":\"product\",\"stock_id\":\"stock\",\"appid\":\"app\","
      + "\"send_request_no\":\"send\",\"brand_id\":\"brand\","
      + "\"coupon_tag_info\":{\"coupon_tag_list\":[\"tag\"]}}");
    assertEquals(result.getCouponCode(), "code");
  }

  @Test
  public void confirmCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"coupon_code\":\"code\"}");
    ConfirmCouponRequest request = new ConfirmCouponRequest()
      .setProductCouponId("product")
      .setStockId("stock")
      .setAppid("app")
      .setOutRequestNo("request")
      .setBrandId("brand");
    UserCoupon result = client.getProductCouponService().confirmCoupon("openid /+", "coupon_code /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupons/coupon_code%20%2F%"
      + "2B/confirm",
      "{\"product_coupon_id\":\"product\",\"stock_id\":\"stock\",\"appid\":\"app\","
      + "\"out_request_no\":\"request\",\"brand_id\":\"brand\"}");
    assertEquals(result.getCouponCode(), "code");
  }

  @Test
  public void preSendCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"token\":\"token\"}");
    PreSendCouponRequest request = new PreSendCouponRequest()
      .setProductCouponId("product")
      .setStockId("stock")
      .setAppid("app")
      .setSendRequestNo("send")
      .setBrandId("brand");
    PreSendCouponResult result = client.getProductCouponService().preSendCoupon("openid /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/pre-send-coupon",
      "{\"product_coupon_id\":\"product\",\"stock_id\":\"stock\",\"appid\":\"app\","
      + "\"send_request_no\":\"send\",\"brand_id\":\"brand\"}");
    assertEquals(result.getToken(), "token");
  }

  @Test
  public void useCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"single_usage_detail\":{\"saved_amount\":500}}");
    UseCouponRequest request = new UseCouponRequest()
      .setProductCouponId("product")
      .setStockId("stock")
      .setAppid("app")
      .setUseTime("2026-01-01T00:00:00+08:00")
      .setOutRequestNo("request")
      .setBrandId("brand")
      .setAssociatedOrderInfo(new AssociatedOrderInfo()
        .setTransactionId("order"))
      .setSavedAmount(500L);
    UserCoupon result = client.getProductCouponService().useCoupon("openid /+", "coupon_code /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupons/coupon_code%20%2F%"
      + "2B/use",
      "{\"product_coupon_id\":\"product\",\"stock_id\":\"stock\",\"appid\":\"app\","
      + "\"use_time\":\"2026-01-01T00:00:00+08:00\",\"out_request_no\":\"request\",\"brand_id\":\"brand\","
      + "\"associated_order_info\":{\"transaction_id\":\"order\"},\"saved_amount\":500}");
    assertEquals(result.getSingleUsageDetail().getSavedAmount().longValue(), 500L);
  }

  @Test
  public void getUserCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"coupon_code\":\"code\"}");
    GetUserCouponRequest request = new GetUserCouponRequest()
      .setProductCouponId("product")
      .setStockId("stock")
      .setAppid("app")
      .setBrandId("brand");
    UserCoupon result = client.getProductCouponService().getUserCoupon("openid /+", "coupon_code /+", request);
    client.check("GET", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupons/coupon_code%20%2F%"
      + "2B?product_coupon_id=product&stock_id=stock&appid=app&brand_id=brand",
      null);
    assertEquals(result.getCouponCode(), "code");
  }

  @Test
  public void listUserCoupons() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"user_coupon_list\":[{\"coupon_code\":\"code\"}]}");
    ListUserCouponsRequest request = new ListUserCouponsRequest()
      .setAppid("app")
      .setCouponState("USED")
      .setPageSize(20)
      .setPageToken("下页 &+")
      .setBrandId("brand");
    UserCouponPage result = client.getProductCouponService().listUserCoupons("openid /+", request);
    client.check("GET", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupons?appid=app&"
      + "coupon_state=USED&page_size=20&page_token=%E4%B8%8B%E9%A1%B5%20%26%2B&brand_id=brand",
      null);
    assertEquals(result.getUserCouponList().get(0).getCouponCode(), "code");
  }

  @Test
  public void deactivateUserCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"coupon_code\":\"code\"}");
    DeactivateUserCouponRequest request = new DeactivateUserCouponRequest()
      .setProductCouponId("product")
      .setStockId("stock")
      .setAppid("app")
      .setOutRequestNo("request")
      .setDeactivateReason("expired")
      .setBrandId("brand");
    UserCoupon result = client.getProductCouponService().deactivateUserCoupon("openid /+", "coupon_code /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupons/coupon_code%20%2F%"
      + "2B/deactivate",
      "{\"product_coupon_id\":\"product\",\"stock_id\":\"stock\",\"appid\":\"app\","
      + "\"out_request_no\":\"request\",\"deactivate_reason\":\"expired\",\"brand_id\":\"brand\"}");
    assertEquals(result.getCouponCode(), "code");
  }

  @Test
  public void returnCoupon() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"coupon_code\":\"code\"}");
    ConfirmCouponRequest request = new ConfirmCouponRequest()
      .setProductCouponId("product")
      .setStockId("stock")
      .setAppid("app")
      .setOutRequestNo("request")
      .setBrandId("brand");
    UserCoupon result = client.getProductCouponService().returnCoupon("openid /+", "coupon_code /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/users/openid%20%2F%2B/coupons/coupon_code%20%2F%"
      + "2B/return",
      "{\"product_coupon_id\":\"product\",\"stock_id\":\"stock\",\"appid\":\"app\","
      + "\"out_request_no\":\"request\",\"brand_id\":\"brand\"}");
    assertEquals(result.getCouponCode(), "code");
  }
}
