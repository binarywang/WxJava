package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandapplyment.BrandProductAuthorities;
import com.github.binarywang.wxpay.exception.WxPayException;
import org.testng.annotations.Test;

import java.util.Arrays;

import static org.testng.Assert.*;

public class BrandProductAuthoritiesTest {
  @Test
  public void queriesPartialAuthorizationAndPreservesUnknownProducts() throws Exception {
    MarketingApiTestClient client = new MarketingApiTestClient();
    client.expect("GET", "/v3/brand-basic/partner/brands/b%2F1%20%2B/product-authorities",
      "{\"brand_id\":\"b/1 +\",\"authorization_type\":\"AUTHORIZATION_TYPE_PARTLY\","
        + "\"authorization_product\":[\"BRAND_PRODUCT_AUTHORITY_MERCHANT_CARD\",\"FUTURE_PRODUCT\"],"
        + "\"update_time\":\"2027-01-01T12:00:00+08:00\"}");
    BrandProductAuthorities result = client.getBrandApplymentService().queryProductAuthorities("b/1 +");
    assertEquals(result.getBrandId(), "b/1 +");
    assertEquals(result.getAuthorizationType(), "AUTHORIZATION_TYPE_PARTLY");
    assertEquals(result.getAuthorizationProduct(), Arrays.asList("BRAND_PRODUCT_AUTHORITY_MERCHANT_CARD", "FUTURE_PRODUCT"));
    assertEquals(result.getUpdateTime(), "2027-01-01T12:00:00+08:00");
  }

  @Test
  public void preservesAbsentProductList() throws Exception {
    MarketingApiTestClient client = new MarketingApiTestClient();
    client.expect("GET", "/v3/brand-basic/partner/brands/01/product-authorities",
      "{\"brand_id\":\"01\",\"authorization_type\":\"AUTHORIZATION_TYPE_HOSTING\"}");
    assertNull(client.getBrandApplymentService().queryProductAuthorities("01").getAuthorizationProduct());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresBrandId() throws Exception {
    new MarketingApiTestClient().getBrandApplymentService().queryProductAuthorities(" ");
  }
}
