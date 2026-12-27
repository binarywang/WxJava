package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterQueryResult;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRequest;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterResult;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRevokeResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MerchantSubjectAlterService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.common.net.UrlEscapers;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;

/** 商家主体资料变更。 */
@RequiredArgsConstructor
public class MerchantSubjectAlterServiceImpl implements MerchantSubjectAlterService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private static String encode(String value) {
    return UrlEscapers.urlFormParameterEscaper().escape(value).replace("+", "%20");
  }

  @Override
  public MerchantSubjectAlterResult submit(MerchantSubjectAlterRequest request) throws WxPayException {
    MerchantSubjectAlterRequest copy = GSON.fromJson(GSON.toJsonTree(request), MerchantSubjectAlterRequest.class);
    RsaCryptoUtil.encryptFields(copy, payService.getConfig().getVerifier().getValidCertificate());
    String url = payService.getPayBaseUrl() + "/v3/mchalterapply/mchsubjectalterapplyment";
    return GSON.fromJson(payService.postV3WithWechatpaySerial(url, GSON.toJson(copy)), MerchantSubjectAlterResult.class);
  }

  @Override
  public MerchantSubjectAlterRevokeResult revoke(String applyId) throws WxPayException {
    String path = String.format("/v3/mchalterapply/mchsubjectalterapplyment/%s/revoke", encode(applyId));
    String response = payService.postV3(payService.getPayBaseUrl() + path, "");
    return GSON.fromJson(response, MerchantSubjectAlterRevokeResult.class);
  }

  @Override
  public MerchantSubjectAlterQueryResult queryByOutRequestNo(String merchantCode, String outRequestNo) throws WxPayException {
    String path = String.format("/v3/mchalterapply/mchsubjectalterapplyment/merchant/%s/out-request-no/%s",
      encode(merchantCode), encode(outRequestNo));
    return GSON.fromJson(payService.getV3(payService.getPayBaseUrl() + path), MerchantSubjectAlterQueryResult.class);
  }

  @Override
  public MerchantSubjectAlterQueryResult queryByApplyId(String applyId) throws WxPayException {
    String path = String.format("/v3/mchalterapply/mchsubjectalterapplyment/%s", encode(applyId));
    return GSON.fromJson(payService.getV3(payService.getPayBaseUrl() + path), MerchantSubjectAlterQueryResult.class);
  }
}
