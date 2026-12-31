package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.applyment.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.Applyment4SubService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import java.security.cert.X509Certificate;

@Slf4j
@RequiredArgsConstructor
public class Applyment4SubServiceImpl implements Applyment4SubService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  private void encryptFiled(Object request) throws WxPayException {
    Verifier verifier = payService.getConfig().getVerifier();
    X509Certificate validCertificate = verifier == null ? null : verifier.getValidCertificate();
    if (validCertificate == null) {
      throw new WxPayException("未配置微信支付公钥或平台证书，无法加密敏感字段");
    }
    RsaCryptoUtil.encryptFields(request, validCertificate);
  }


  @Override
  public WxPayApplymentCreateResult createApply(WxPayApplyment4SubCreateRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("特约商户进件申请参数不能为空");
    }
    String url = String.format("%s/v3/applyment4sub/applyment/", this.payService.getPayBaseUrl());
    WxPayApplyment4SubCreateRequest payload = GSON.fromJson(
      GSON.toJsonTree(request), WxPayApplyment4SubCreateRequest.class);
    encryptFiled(payload);

    String result = payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, WxPayApplymentCreateResult.class);
  }

  @Override
  public ApplymentStateQueryResult queryApplyStatusByBusinessCode(String businessCode) throws WxPayException {
    validatePathSegment(businessCode, "businessCode");
    String url = String.format("%s/v3/applyment4sub/applyment/business_code/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(businessCode));
    String result = payService.getV3(url);
    return GSON.fromJson(result, ApplymentStateQueryResult.class);
  }

  @Override
  public ApplymentStateQueryResult queryApplyStatusByApplymentId(String applymentId) throws WxPayException {
    validatePathSegment(applymentId, "applymentId");
    String url = String.format("%s/v3/applyment4sub/applyment/applyment_id/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(applymentId));
    String result = payService.getV3(url);
    return GSON.fromJson(result, ApplymentStateQueryResult.class);
  }

  @Override
  public SettlementInfoResult querySettlementBySubMchid(String subMchid) throws WxPayException {
    return querySettlementBySubMchid(subMchid, null);
  }

  @Override
  public SettlementInfoResult querySettlementBySubMchid(String subMchid, String accountNumberRule) throws WxPayException {
    validatePathSegment(subMchid, "subMchid");
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/apply4sub/sub_merchants/")
      .append(encodePathSegment(subMchid))
      .append("/settlement");
    if (StringUtils.isNotBlank(accountNumberRule)) {
      url.append("?account_number_rule=").append(SensitiveRequestUtils.encodeQueryValue(accountNumberRule));
    }
    String result = payService.getV3(url.toString());
    return GSON.fromJson(result, SettlementInfoResult.class);
  }

  @Override
  public String modifySettlement(String subMchid, ModifySettlementRequest request) throws WxPayException {
    validatePathSegment(subMchid, "subMchid");
    if (request == null) {
      throw new WxPayException("修改结算账户参数不能为空");
    }
    String url = String.format("%s/v3/apply4sub/sub_merchants/%s/modify-settlement",
      this.payService.getPayBaseUrl(), encodePathSegment(subMchid));
    ModifySettlementRequest payload = GSON.fromJson(GSON.toJsonTree(request), ModifySettlementRequest.class);
    encryptFiled(payload);
    return payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
  }

  @Override
  public SettlementModifyStateQueryResult querySettlementModifyStatusByApplicationNo(String subMchid, String applicationNo) throws WxPayException {
    return querySettlementModifyStatusByApplicationNo(subMchid, applicationNo, null);
  }

  @Override
  public SettlementModifyStateQueryResult querySettlementModifyStatusByApplicationNo(
    String subMchid, String applicationNo, String accountNumberRule) throws WxPayException {
    validatePathSegment(subMchid, "subMchid");
    validatePathSegment(applicationNo, "applicationNo");
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/apply4sub/sub_merchants/")
      .append(encodePathSegment(subMchid))
      .append("/application/")
      .append(encodePathSegment(applicationNo));
    if (StringUtils.isNotBlank(accountNumberRule)) {
      url.append("?account_number_rule=").append(SensitiveRequestUtils.encodeQueryValue(accountNumberRule));
    }
    String result = payService.getV3(url.toString());
    return GSON.fromJson(result, SettlementModifyStateQueryResult.class);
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
