package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.compliance.InactiveMerchantIdentityVerificationCreateResult;
import com.github.binarywang.wxpay.bean.compliance.InactiveMerchantIdentityVerificationResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.InactiveMerchantIdentityService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 微信支付不活跃商户身份核实 API 实现.
 */
@RequiredArgsConstructor
public class InactiveMerchantIdentityServiceImpl implements InactiveMerchantIdentityService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public InactiveMerchantIdentityVerificationCreateResult createVerification(String subMchid) throws WxPayException {
    validatePathId(subMchid, "subMchid");
    JsonObject body = new JsonObject();
    body.addProperty("sub_mchid", subMchid);
    String url = this.payService.getPayBaseUrl() + "/v3/compliance/inactive-merchant-identity-verification/merchants";
    String response = this.payService.postV3(url, GSON.toJson(body));
    return GSON.fromJson(response, InactiveMerchantIdentityVerificationCreateResult.class);
  }

  @Override
  public InactiveMerchantIdentityVerificationResult queryVerification(String subMchid, String verificationId)
    throws WxPayException {
    validatePathId(subMchid, "subMchid");
    validatePathId(verificationId, "verificationId");
    String url = String.format(
      "%s/v3/compliance/inactive-merchant-identity-verification/merchants/%s/verifications/%s",
      this.payService.getPayBaseUrl(), encodePath(subMchid), encodePath(verificationId));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, InactiveMerchantIdentityVerificationResult.class);
  }

  private static String encodePath(String value) {
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }

  protected static void validatePathId(String value, String name) throws WxPayException {
    if (StringUtils.isBlank(value) || value.length() > 32 || ".".equals(value) || "..".equals(value)) {
      throw new WxPayException(name + "不能为空且长度不能超过32");
    }
  }
}
