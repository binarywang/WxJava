package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmCreateRequest;
import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmCreateResult;
import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmMerchantStateQueryResult;
import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmStateQueryResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.Apply4SubjectConfirmService;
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


/**
 * <pre>
 * 商户开户意愿确认
 * 产品文档：<a href="https://pay.weixin.qq.com/wiki/doc/apiv3_partner/open/pay/chapter6_1_1.shtml">商户开户意愿确认流程</a>
 * </pre>
 *
 * @author <a href="https://github.com/wslongchen">Mr.Pan</a>
 */
@Slf4j
@RequiredArgsConstructor
public class Apply4SubjectConfirmServiceImpl implements Apply4SubjectConfirmService {

  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  /**
   * <pre>
   * 提交申请单
   * 详情请见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012722388">间连商户开户意愿确认（提交申请单）</a>
   * </pre>
   *
   * @param request 申请请求参数
   * @return 审核结果
   * @throws WxPayException 异常
   */
  @Override
  public ApplySubjectConfirmCreateResult applyment(ApplySubjectConfirmCreateRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("开户意愿确认申请参数不能为空");
    }
    String url = String.format("%s/v3/apply4subject/applyment", this.payService.getPayBaseUrl());
    ApplySubjectConfirmCreateRequest payload = GSON.fromJson(
      GSON.toJsonTree(request), ApplySubjectConfirmCreateRequest.class);
    RsaCryptoUtil.encryptFields(payload, requireValidCertificate());
    String result = payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, ApplySubjectConfirmCreateResult.class);
  }

  /**
   * <pre>
   * 查询申请单审核结果
   * 详情请见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012697715">查询申请单审核结果</a>
   * </pre>
   *
   * @param businessCode 业务申请编号
   * @return 审核结果
   * @throws WxPayException 异常
   */
  @Override
  public ApplySubjectConfirmStateQueryResult queryApplyStatusByBusinessCode(String businessCode) throws WxPayException {
    if (StringUtils.isBlank(businessCode)) {
      throw new WxPayException("businessCode不能为空");
    }
    String url = String.format("%s/v3/apply4subject/applyment?business_code=%s",
      this.payService.getPayBaseUrl(), SensitiveRequestUtils.encodeQueryValue(businessCode));
    String result = payService.getV3(url);
    return GSON.fromJson(result, ApplySubjectConfirmStateQueryResult.class);
  }

  /**
   * <pre>
   * 查询申请单审核结果
   * 详情请见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012697715">查询申请单审核结果</a>
   * </pre>
   *
   * @param applymentId 申请编号
   * @return 审核结果
   * @throws WxPayException 异常
   */
  @Override
  public ApplySubjectConfirmStateQueryResult queryApplyStatusByApplymentId(String applymentId) throws WxPayException {
    if (StringUtils.isBlank(applymentId)) {
      throw new WxPayException("applymentId不能为空");
    }
    String url = String.format("%s/v3/apply4subject/applyment?applyment_id=%s",
      this.payService.getPayBaseUrl(), SensitiveRequestUtils.encodeQueryValue(applymentId));
    String result = payService.getV3(url);
    return GSON.fromJson(result, ApplySubjectConfirmStateQueryResult.class);
  }

  /**
   * <pre>
   * 获取商户开户意愿确认状态
   * 详情请见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012467549">获取商户开户意愿确认状态API</a>
   * </pre>
   *
   * @param subMchId 微信支付分配的特约商户的唯一标识。
   * @return 确认状态结果
   * @throws WxPayException 异常
   */
  @Override
  public ApplySubjectConfirmMerchantStateQueryResult queryMerchantApplyStatusByMchId(String subMchId) throws WxPayException {
    validatePathSegment(subMchId, "subMchId");
    String url = String.format("%s/v3/apply4subject/applyment/merchants/%s/state",
      this.payService.getPayBaseUrl(), encodePathSegment(subMchId));
    String result = payService.getV3(url);
    return GSON.fromJson(result, ApplySubjectConfirmMerchantStateQueryResult.class);
  }

  /**
   * <pre>
   * 撤销申请单
   * 详情请见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012697627">撤销申请单API</a>
   * </pre>
   *
   * @param businessCode 业务申请编号
   * @throws WxPayException 异常
   */
  @Override
  public void cancelApplyByBusinessCode(String businessCode) throws WxPayException {
    validatePathSegment(businessCode, "businessCode");
    String url = String.format("%s/v3/apply4subject/applyment/%s/cancel",
      this.payService.getPayBaseUrl(), encodePathSegment(businessCode));
    payService.postV3WithWechatpaySerial(url, "");
  }

  /**
   * <pre>
   * 撤销申请单
   * 详情请见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012697627">撤销申请单API</a>
   * </pre>
   *
   * @param applymentId 申请编号
   * @throws WxPayException 异常
   */
  @Override
  public void cancelApplyByApplymentId(String applymentId) throws WxPayException {
    validatePathSegment(applymentId, "applymentId");
    String url = String.format("%s/v3/apply4subject/applyment/%s/cancel",
      this.payService.getPayBaseUrl(), encodePathSegment(applymentId));
    payService.postV3WithWechatpaySerial(url, "");
  }

  private X509Certificate requireValidCertificate() throws WxPayException {
    Verifier verifier = this.payService.getConfig().getVerifier();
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
