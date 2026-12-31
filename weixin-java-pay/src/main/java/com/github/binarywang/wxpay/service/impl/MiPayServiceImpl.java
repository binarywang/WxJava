package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.mipay.MedInsOrdersRequest;
import com.github.binarywang.wxpay.bean.mipay.MedInsOrdersResult;
import com.github.binarywang.wxpay.bean.mipay.MedInsRefundNotifyRequest;
import com.github.binarywang.wxpay.bean.notify.MiPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MiPayService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.security.cert.X509Certificate;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012503131">医保相关接口</a>
 * 医保相关接口
 * @author xgl
 * @date 2025/12/20
 */
@RequiredArgsConstructor
public class MiPayServiceImpl implements MiPayService {

  private final WxPayService payService;
  private static final Gson GSON = new GsonBuilder().create();


  @Override
  public MedInsOrdersResult medInsOrders(MedInsOrdersRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("医保混合下单请求参数不能为空");
    }
    Verifier verifier = this.payService.getConfig() == null ? null : this.payService.getConfig().getVerifier();
    X509Certificate validCertificate = verifier == null ? null : verifier.getValidCertificate();
    if (validCertificate == null) {
      throw new WxPayException("未配置微信支付公钥或平台证书，无法加密医保敏感字段");
    }
    MedInsOrdersRequest payload = GSON.fromJson(GSON.toJsonTree(request), MedInsOrdersRequest.class);
    RsaCryptoUtil.encryptFields(payload, validCertificate);

    String url = String.format("%s/v3/med-ins/orders", this.payService.getPayBaseUrl());
    String result = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, MedInsOrdersResult.class);
  }

  @Override
  public MedInsOrdersResult getMedInsOrderByMixTradeNo(String mixTradeNo, String subMchid) throws WxPayException {
    validatePathSegment(mixTradeNo, "mixTradeNo");
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/med-ins/orders/mix-trade-no/")
      .append(encodePathSegment(mixTradeNo));
    if (StringUtils.isNotBlank(subMchid)) {
      url.append("?sub_mchid=").append(SensitiveRequestUtils.encodeQueryValue(subMchid));
    }
    String result = this.payService.getV3(url.toString());
    return GSON.fromJson(result, MedInsOrdersResult.class);
  }

  @Override
  public MedInsOrdersResult getMedInsOrderByOutTradeNo(String outTradeNo, String subMchid) throws WxPayException {
    validatePathSegment(outTradeNo, "outTradeNo");
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/med-ins/orders/out-trade-no/")
      .append(encodePathSegment(outTradeNo));
    if (StringUtils.isNotBlank(subMchid)) {
      url.append("?sub_mchid=").append(SensitiveRequestUtils.encodeQueryValue(subMchid));
    }
    String result = this.payService.getV3(url.toString());
    return GSON.fromJson(result, MedInsOrdersResult.class);
  }

  @Override
  public MiPayNotifyV3Result parseMiPayNotifyV3Result(String notifyData, SignatureHeader header) throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header, MiPayNotifyV3Result.class, MiPayNotifyV3Result.DecryptNotifyResult.class);
  }

  @Override
  public void medInsRefundNotify(MedInsRefundNotifyRequest request, String mixTradeNo) throws WxPayException {
    if (request == null) {
      throw new WxPayException("医保退款通知请求参数不能为空");
    }
    if (StringUtils.isBlank(mixTradeNo)) {
      throw new WxPayException("mixTradeNo不能为空");
    }
    String url = String.format("%s/v3/med-ins/refunds/notify?mix_trade_no=%s",
      this.payService.getPayBaseUrl(), SensitiveRequestUtils.encodeQueryValue(mixTradeNo));
    this.payService.postV3(url, GSON.toJson(request));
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
