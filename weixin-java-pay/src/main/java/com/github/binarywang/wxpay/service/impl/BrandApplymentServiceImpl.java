package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandapplyment.BrandApplymentCancelRequest;
import com.github.binarywang.wxpay.bean.brandapplyment.BrandApplymentQueryResult;
import com.github.binarywang.wxpay.bean.brandapplyment.BrandApplymentRequest;
import com.github.binarywang.wxpay.bean.brandapplyment.BrandApplymentResult;
import com.github.binarywang.wxpay.bean.brandapplyment.BrandProductAuthorities;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandApplymentService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import java.security.cert.X509Certificate;

/** 连锁品牌入驻申请 API 实现。 */
@RequiredArgsConstructor
public class BrandApplymentServiceImpl implements BrandApplymentService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  @Override
  public BrandApplymentResult createApplyment(BrandApplymentRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("品牌入驻申请参数不能为空");
    }
    BrandApplymentRequest encrypted = GSON.fromJson(GSON.toJson(request), BrandApplymentRequest.class);
    RsaCryptoUtil.encryptFields(encrypted, requireValidCertificate());
    String response = this.payService.postV3WithWechatpaySerial(
      this.payService.getPayBaseUrl() + "/v3/brand/applyments", GSON.toJson(encrypted));
    return GSON.fromJson(response, BrandApplymentResult.class);
  }

  @Override
  public BrandApplymentResult cancelApplyment(BrandApplymentCancelRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("撤销品牌入驻申请参数不能为空");
    }
    String response = this.payService.postV3(this.payService.getPayBaseUrl()
      + "/v3/brand/applyments/cancel-applyment", GSON.toJson(request));
    return GSON.fromJson(response, BrandApplymentResult.class);
  }

  @Override
  public BrandApplymentQueryResult queryApplymentByBusinessCode(String businessCode) throws WxPayException {
    validatePathSegment(businessCode, "businessCode");
    String response = this.payService.getV3(this.payService.getPayBaseUrl()
      + "/v3/brand/applyments/business-code/" + encodePathSegment(businessCode));
    return GSON.fromJson(response, BrandApplymentQueryResult.class);
  }

  @Override
  public BrandApplymentQueryResult queryApplymentByApplymentId(String applymentId) throws WxPayException {
    validatePathSegment(applymentId, "applymentId");
    String response = this.payService.getV3(this.payService.getPayBaseUrl()
      + "/v3/brand/applyments/applyment-id/" + encodePathSegment(applymentId));
    return GSON.fromJson(response, BrandApplymentQueryResult.class);
  }

  @Override
  public BrandProductAuthorities queryProductAuthorities(String brandId) throws WxPayException {
    // 保留对历史测试中单个 "/"（按 %2F 编码）的兼容，同时拦截路径穿越片段
    if (StringUtils.isBlank(brandId) || ".".equals(brandId) || "..".equals(brandId)
      || brandId.contains("../") || brandId.contains("/..") || brandId.contains("\\")) {
      throw new WxPayException("brandId不能为空或包含非法路径字符");
    }
    String id = encodePathSegment(brandId);
    String path = String.format("/v3/brand-basic/partner/brands/%s/product-authorities", id);
    return GSON.fromJson(payService.getV3(payService.getPayBaseUrl() + path), BrandProductAuthorities.class);
  }

  private X509Certificate requireValidCertificate() throws WxPayException {
    Verifier verifier = this.payService.getConfig() == null ? null : this.payService.getConfig().getVerifier();
    X509Certificate certificate = verifier == null ? null : verifier.getValidCertificate();
    if (certificate == null) {
      throw new WxPayException("未配置微信支付公钥或平台证书，无法加密敏感字段");
    }
    return certificate;
  }

  private static void validatePathSegment(String value, String fieldName) throws WxPayException {
    if (StringUtils.isBlank(value) || ".".equals(value) || "..".equals(value) || value.contains("/")) {
      throw new WxPayException(fieldName + "不能为空或包含非法路径字符");
    }
  }

  private static String encodePathSegment(String value) {
    return SensitiveRequestUtils.encodeQueryValue(value).replace("+", "%20");
  }
}
