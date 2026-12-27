package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.productcoupon.CouponNotifyConfig;
import com.github.binarywang.wxpay.bean.productcoupon.SetNotifyConfigRequest;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class ProductCouponNotifyServiceTest {
  @Test
  public void getNotifyConfig() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"notify_url\":\"url\"}");
    CouponNotifyConfig result = client.getProductCouponService().getNotifyConfig();
    client.check("GET", "/v3/marketing/partner/product-coupon/notify-configs",
      null);
    assertEquals(result.getNotifyUrl(), "url");
  }

  @Test
  public void setNotifyConfig() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"notify_url\":\"url\"}");
    SetNotifyConfigRequest request = new SetNotifyConfigRequest()
      .setNotifyUrl("https://notify.example");
    CouponNotifyConfig result = client.getProductCouponService().setNotifyConfig(request);
    client.check("POST", "/v3/marketing/partner/product-coupon/notify-configs",
      "{\"notify_url\":\"https://notify.example\"}");
    assertEquals(result.getNotifyUrl(), "url");
  }
}
