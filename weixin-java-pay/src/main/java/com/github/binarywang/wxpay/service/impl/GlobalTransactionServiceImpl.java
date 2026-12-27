package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalDepositOrder;
import com.github.binarywang.wxpay.bean.global.GlobalDepositRequest;
import com.github.binarywang.wxpay.bean.global.GlobalDepositResult;
import com.github.binarywang.wxpay.bean.global.GlobalMicropayBase;
import com.github.binarywang.wxpay.bean.global.GlobalMicropayRequest;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalTransactionService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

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

  private GlobalTransactionResult pay(GlobalMicropayBase request) throws WxPayException {
    WxPayConfig config = payService.getConfig();
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    if (StringUtils.isNotBlank(request.getSubMchId())) {
      body.remove("appid");
      body.remove("mchid");
      body.addProperty("sp_appid", StringUtils.defaultIfBlank(request.getSpAppId(), config.getAppId()));
      body.addProperty("sp_mchid", StringUtils.defaultIfBlank(request.getSpMchId(), config.getMchId()));
    } else {
      body.remove("sp_appid");
      body.remove("sp_mchid");
      body.remove("sub_appid");
      body.remove("sub_mchid");
      body.addProperty("appid", StringUtils.defaultIfBlank(request.getAppId(), config.getAppId()));
      body.addProperty("mchid", StringUtils.defaultIfBlank(request.getMchId(), config.getMchId()));
    }
    body.addProperty("trade_type", "MICROPAY");
    String url = GlobalPayUtils.baseUrl(config) + "/v3/global/micropay/transactions/pay";
    return GSON.fromJson(payService.postV3WithWechatpaySerial(url, body.toString()), GlobalTransactionResult.class);
  }

  @Override
  public GlobalTransactionResult micropay(GlobalMicropayRequest request) throws WxPayException {
    return pay(request);
  }

  @Override
  public GlobalTransactionResult deposit(GlobalDepositRequest request) throws WxPayException {
    return pay(request);
  }

  @Override
  public void reverseMicropay(String transactionId, String subMchId) throws WxPayException {
    String path = String.format("/v3/global/micropay/transactions/id/%s/reverse",
      GlobalPayUtils.encode(transactionId));
    postMerchant(path, subMchId);
  }

  @Override
  public void reverseMicropayByOutTradeNo(String outTradeNo, String subMchId) throws WxPayException {
    String path = String.format("/v3/global/micropay/transactions/out-trade-no/%s/reverse",
      GlobalPayUtils.encode(outTradeNo));
    postMerchant(path, subMchId);
  }

  @Override
  public GlobalTransactionNotifyResult parseTransactionNotify(String notifyData, SignatureHeader header)
    throws WxPayException {
    GlobalPayUtils.requireSignature(header);
    GlobalTransactionNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, GlobalTransactionNotifyResult.class, GlobalTransactionResult.class);
    String event = notify.getRawData().getEventType();
    if (notify.getResult() == null || !"TRANSACTION.SUCCESS".equals(event)
      || StringUtils.isBlank(notify.getResult().getId())) {
      throw new WxPayException("境外普通支付结果通知类型或数据不符合预期");
    }
    return notify;
  }

  private JsonObject depositMerchant(GlobalDepositOrder order) throws WxPayException {
    if (order == null || StringUtils.isAnyBlank(order.getOutTradeNo(), order.getSubMchId())) {
      throw new WxPayException("押金订单须提供原商户订单号和子商户号");
    }
    String appId = StringUtils.defaultIfBlank(order.getSpAppId(), payService.getConfig().getAppId());
    if (StringUtils.isBlank(appId)) {
      throw new WxPayException("押金订单须提供机构应用 ID");
    }
    JsonObject params = new JsonObject();
    params.addProperty("sp_appid", appId);
    if (StringUtils.isNotBlank(order.getSubAppId())) {
      params.addProperty("sub_appid", order.getSubAppId());
    }
    params.addProperty("sub_mchid", order.getSubMchId());
    return params;
  }

  @Override
  public GlobalDepositResult consumeDeposit(GlobalDepositOrder order, String consumeAmount, String currency)
    throws WxPayException {
    JsonObject body = depositMerchant(order);
    if (consumeAmount == null || !consumeAmount.matches("0*[1-9][0-9]*")
      || currency == null || !currency.matches("[A-Z]{3}")) {
      throw new WxPayException("请提供有效的押金消费金额和标价币种");
    }
    body.addProperty("consume_amount", consumeAmount);
    body.addProperty("consume_amount_currency", currency);
    String path = String.format("/v3/global/settle/deposit-orders/%s/consume",
      GlobalPayUtils.encode(order.getOutTradeNo()));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path;
    return GSON.fromJson(payService.postV3WithWechatpaySerial(url, body.toString()), GlobalDepositResult.class);
  }

  @Override
  public GlobalDepositResult queryDeposit(GlobalDepositOrder order) throws WxPayException {
    JsonObject params = depositMerchant(order);
    String path = String.format("/v3/global/settle/deposit-orders/%s", GlobalPayUtils.encode(order.getOutTradeNo()));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(params);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalDepositResult.class);
  }

  @Override
  public GlobalDepositResult reverseDeposit(GlobalDepositOrder order) throws WxPayException {
    JsonObject body = depositMerchant(order);
    String path = String.format("/v3/global/settle/deposit-orders/%s/reverse",
      GlobalPayUtils.encode(order.getOutTradeNo()));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path;
    return GSON.fromJson(payService.postV3WithWechatpaySerial(url, body.toString()), GlobalDepositResult.class);
  }
}
