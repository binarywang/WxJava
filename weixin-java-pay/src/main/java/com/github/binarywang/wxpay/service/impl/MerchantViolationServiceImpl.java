package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.merchantviolation.MerchantViolationNotifyUrl;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MerchantViolationService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;

/** 管理存量商户平台处置通知。 */
@RequiredArgsConstructor
public class MerchantViolationServiceImpl implements MerchantViolationService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  @Override
  public MerchantViolationNotifyUrl getNotifyUrl() throws WxPayException {
    String url = payService.getPayBaseUrl() + "/v3/merchant-risk-manage/violation-notifications";
    return GSON.fromJson(payService.getV3(url), MerchantViolationNotifyUrl.class);
  }

  @Override
  public void deleteNotifyUrl() throws WxPayException {
    String url = payService.getPayBaseUrl() + "/v3/merchant-risk-manage/violation-notifications";
    payService.deleteV3(url);
  }
}
