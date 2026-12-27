package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.productcoupon.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.ProductCouponService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import lombok.RequiredArgsConstructor;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RequiredArgsConstructor
public class ProductCouponServiceImpl implements ProductCouponService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private static String encode(String value) {
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }

  private String url(String path, String... identifiers) {
    Object[] encoded = new Object[identifiers.length];
    for (int i = 0; i < identifiers.length; i++) {
      encoded[i] = encode(identifiers[i]);
    }
    return payService.getPayBaseUrl() + String.format(path, encoded);
  }

  private String withQuery(String url, Object request) {
    StringBuilder result = new StringBuilder(url);
    char separator = '?';
    for (Map.Entry<String, JsonElement> field : GSON.toJsonTree(request).getAsJsonObject().entrySet()) {
      result.append(separator).append(field.getKey()).append('=').append(encode(field.getValue().getAsString()));
      separator = '&';
    }
    return result.toString();
  }

  @Override
  public ProductCoupon createCoupon(CreateCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons");
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), ProductCoupon.class);
  }

  @Override
  public ProductCoupon updateCoupon(String productCouponId, UpdateCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s",
      productCouponId);
    return GSON.fromJson(payService.patchV3(url, GSON.toJson(request)), ProductCoupon.class);
  }

  @Override
  public ProductCoupon getCoupon(String productCouponId, GetCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s",
      productCouponId);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), ProductCoupon.class);
  }

  @Override
  public ProductCoupon deactivateCoupon(String productCouponId, DeactivateCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/deactivate",
      productCouponId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), ProductCoupon.class);
  }
}
