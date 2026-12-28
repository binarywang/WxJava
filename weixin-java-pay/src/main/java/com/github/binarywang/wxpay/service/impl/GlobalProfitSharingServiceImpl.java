package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingAmount;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingBalance;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingRefundableAmounts;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalProfitSharingService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/** 境外分账。 */
@RequiredArgsConstructor
public class GlobalProfitSharingServiceImpl implements GlobalProfitSharingService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private static JsonObject merchant(String subMchId) {
    JsonObject params = new JsonObject();
    if (StringUtils.isNotBlank(subMchId)) {
      params.addProperty("sub_mchid", subMchId);
    }
    return params;
  }

  @Override
  public void mark(String outTradeNo, String subMchId) throws WxPayException {
    JsonObject body = merchant(subMchId);
    body.addProperty("out_trade_no", outTradeNo);
    body.addProperty("currency", "CNY");
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/transactions/mark";
    payService.postV3WithWechatpaySerial(url, body.toString());
  }

  @Override
  public GlobalProfitSharingAmount queryRemainingAmount(String transactionId, String subMchId)
    throws WxPayException {
    String path = String.format("/v3/global/profit-sharing/transactions/%s/amounts",
      GlobalPayUtils.encode(transactionId));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(merchant(subMchId));
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingAmount.class);
  }

  @Override
  public GlobalProfitSharingRefundableAmounts queryRefundableAmounts(String transactionId, String subMchId)
    throws WxPayException {
    String path = String.format("/v3/global/profit-sharing/transactions/%s/refundable-amounts",
      GlobalPayUtils.encode(transactionId));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(merchant(subMchId));
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingRefundableAmounts.class);
  }

  @Override
  public GlobalProfitSharingBalance queryRefundableBalance() throws WxPayException {
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/profit-sharing/refunds/refundable-balance";
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalProfitSharingBalance.class);
  }

  private String billUrl(String path, String billDate, String subMchId) throws WxPayException {
    JsonObject params = merchant(subMchId);
    params.addProperty("bill_date", billDate);
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(params);
    JsonObject result = GSON.fromJson(payService.getV3WithWechatPaySerial(url), JsonObject.class);
    if (result == null || !result.has("download_url") || result.get("download_url").isJsonNull()
      || StringUtils.isBlank(result.get("download_url").getAsString())) {
      throw new WxPayException("未返回境外分账账单下载地址");
    }
    return result.get("download_url").getAsString();
  }

  @Override
  public String getBillDownloadUrl(String billDate, String subMchId) throws WxPayException {
    return billUrl("/v3/global/profit-sharing/bill-download-url", billDate, subMchId);
  }

  @Override
  public String getRefundBillDownloadUrl(String billDate, String subMchId) throws WxPayException {
    return billUrl("/v3/global/profit-sharing/refunds/bill-download-url", billDate, subMchId);
  }
}
