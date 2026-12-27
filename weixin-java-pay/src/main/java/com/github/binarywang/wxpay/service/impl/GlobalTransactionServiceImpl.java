package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalTransactionResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalTransactionService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;

/** 境外订单及付款码支付。 */
@RequiredArgsConstructor
public class GlobalTransactionServiceImpl implements GlobalTransactionService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private GlobalTransactionResult getOrder(String path, String subMchId) throws WxPayException {
    JsonObject params = GlobalPayUtils.merchant(payService.getConfig(), subMchId);
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(params);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalTransactionResult.class);
  }

  @Override
  public GlobalTransactionResult queryOrder(String transactionId, String subMchId) throws WxPayException {
    String path = String.format("/v3/global/transactions/id/%s", GlobalPayUtils.encode(transactionId));
    return getOrder(path, subMchId);
  }

  @Override
  public GlobalTransactionResult queryOrderByOutTradeNo(String outTradeNo, String subMchId)
    throws WxPayException {
    String path = String.format("/v3/global/transactions/out-trade-no/%s", GlobalPayUtils.encode(outTradeNo));
    return getOrder(path, subMchId);
  }

  private void postMerchant(String path, String subMchId) throws WxPayException {
    JsonObject body = GlobalPayUtils.merchant(payService.getConfig(), subMchId);
    payService.postV3WithWechatpaySerial(GlobalPayUtils.baseUrl(payService.getConfig()) + path, body.toString());
  }

  @Override
  public void closeOrder(String outTradeNo, String subMchId) throws WxPayException {
    String path = String.format("/v3/global/transactions/out-trade-no/%s/close",
      GlobalPayUtils.encode(outTradeNo));
    postMerchant(path, subMchId);
  }
}
