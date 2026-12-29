package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.fundstooversea.AvailableAbroadAmountResult;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaBillDownloadUrlResult;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaOrderRequest;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaOrderResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.FundsToOverseaService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 微信支付平台收付通 - 跨境付款 API 实现.
 */
@RequiredArgsConstructor
public class FundsToOverseaServiceImpl implements FundsToOverseaService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public AvailableAbroadAmountResult getAvailableAbroadAmount(String transactionId, String subMchid)
    throws WxPayException {
    validateRequiredId(transactionId, "transactionId", 32);
    validateRequiredId(subMchid, "subMchid", 32);
    String url = String.format(
      "%s/v3/funds-to-oversea/transactions/%s/available_abroad_amounts?sub_mchid=%s",
      this.payService.getPayBaseUrl(), encode(transactionId), encode(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, AvailableAbroadAmountResult.class);
  }

  @Override
  public FundsToOverseaOrderResult createOrder(FundsToOverseaOrderRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getOutOrderId(), request.getSubMchid(),
      request.getTransactionId(), request.getForeignCurrency())
      || request.getAmount() == null || request.getAmount() <= 0
      || request.getSellerInfo() == null || request.getPayeeInfo() == null
      || StringUtils.isBlank(request.getPayeeInfo().getPayeeId())
      || StringUtils.isAnyBlank(request.getSellerInfo().getOverseaBusinessName(),
      request.getSellerInfo().getOverseaShopName(), request.getSellerInfo().getSellerId())) {
      throw new WxPayException("申请资金出境必填参数不能为空且出境金额须大于0");
    }
    if (request.getGoodsInfo() != null && request.getGoodsInfo().size() > 10) {
      throw new WxPayException("商品信息数量不能超过10个");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/funds-to-oversea/orders";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, FundsToOverseaOrderResult.class);
  }

  @Override
  public FundsToOverseaOrderResult queryOrder(String outOrderId, String subMchid, String transactionId)
    throws WxPayException {
    validateRequiredId(outOrderId, "outOrderId", 64);
    validateRequiredId(subMchid, "subMchid", 64);
    validateRequiredId(transactionId, "transactionId", 64);
    String url = String.format(
      "%s/v3/funds-to-oversea/orders/%s?sub_mchid=%s&transaction_id=%s",
      this.payService.getPayBaseUrl(), encode(outOrderId), encode(subMchid), encode(transactionId));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, FundsToOverseaOrderResult.class);
  }

  @Override
  public FundsToOverseaBillDownloadUrlResult getBillDownloadUrl(String billDate, String subMchid)
    throws WxPayException {
    validateRequiredId(billDate, "billDate", 10);
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/funds-to-oversea/bill-download-url?bill_date=")
      .append(encode(billDate));
    if (StringUtils.isNotBlank(subMchid)) {
      if (subMchid.length() > 20) {
        throw new WxPayException("subMchid长度不能超过20");
      }
      url.append("&sub_mchid=").append(encode(subMchid));
    }
    String response = this.payService.getV3(url.toString());
    return GSON.fromJson(response, FundsToOverseaBillDownloadUrlResult.class);
  }

  protected static void validateRequiredId(String value, String name, int maxLen) throws WxPayException {
    if (StringUtils.isBlank(value) || value.length() > maxLen || ".".equals(value) || "..".equals(value)) {
      throw new WxPayException(name + "不能为空且长度不能超过" + maxLen);
    }
  }

  protected static String encode(String value) {
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }
}
