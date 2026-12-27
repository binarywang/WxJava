package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalPapayChargeRequest;
import com.github.binarywang.wxpay.bean.global.GlobalPapayContract;
import com.github.binarywang.wxpay.bean.global.GlobalPapayContractEvent;
import com.github.binarywang.wxpay.bean.global.GlobalPapayContractNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalPapayMerchant;
import com.github.binarywang.wxpay.bean.global.GlobalPapaySignRequest;
import com.github.binarywang.wxpay.bean.global.GlobalPapaySignResult;
import com.github.binarywang.wxpay.bean.global.GlobalPapayTransaction;
import com.github.binarywang.wxpay.bean.global.GlobalPapayTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalPapayService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/** 境外委托代扣。 */
@RequiredArgsConstructor
public class GlobalPapayServiceImpl implements GlobalPapayService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private JsonObject signBody(GlobalPapaySignRequest request) {
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    setMerchant(body);
    return body;
  }

  private void setMerchant(JsonObject body) {
    boolean partner = body.has("sub_mchid") && StringUtils.isNotBlank(body.get("sub_mchid").getAsString());
    String appKey = partner ? "sp_appid" : "appid";
    if (!body.has(appKey) || StringUtils.isBlank(body.get(appKey).getAsString())) {
      body.addProperty(appKey, payService.getConfig().getAppId());
    }
    if (partner) {
      body.remove("appid");
    } else {
      body.remove("sp_appid");
      body.remove("sub_mchid");
      body.remove("sub_appid");
    }
  }

  private GlobalPapaySignResult sign(String path, JsonObject body) throws WxPayException {
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path;
    return GSON.fromJson(payService.postV3WithWechatpaySerial(url, body.toString()), GlobalPapaySignResult.class);
  }

  @Override
  public GlobalPapaySignResult preSignMiniProgram(GlobalPapaySignRequest request) throws WxPayException {
    JsonObject body = signBody(request);
    body.remove("return_appid");
    body.remove("return_url");
    return sign("/v3/global/papay/contracts/miniprogram-pre-entrust-sign", body);
  }

  @Override
  public GlobalPapaySignResult preSignH5(GlobalPapaySignRequest request) throws WxPayException {
    JsonObject body = signBody(request);
    body.remove("openid");
    return sign("/v3/global/papay/contracts/h5-pre-entrust-sign", body);
  }

  @Override
  public GlobalPapaySignResult preSignJsapi(GlobalPapaySignRequest request) throws WxPayException {
    JsonObject body = signBody(request);
    body.remove("return_appid");
    body.remove("user_client_ip");
    return sign("/v3/global/papay/contracts/jsapi-pre-entrust-sign", body);
  }

  @Override
  public GlobalPapaySignResult preSignWeb(GlobalPapaySignRequest request) throws WxPayException {
    JsonObject body = signBody(request);
    body.remove("openid");
    body.remove("return_appid");
    body.remove("user_client_ip");
    return sign("/v3/global/papay/contracts/web-pre-entrust-sign", body);
  }

  @Override
  public GlobalPapaySignResult preSignApp(GlobalPapaySignRequest request) throws WxPayException {
    JsonObject body = signBody(request);
    body.remove("return_appid");
    body.remove("return_url");
    return sign("/v3/global/papay/contracts/app-pre-entrust-sign", body);
  }

  private JsonObject merchantParams(GlobalPapayMerchant merchant) {
    JsonObject params = merchant == null ? new JsonObject() : GSON.toJsonTree(merchant).getAsJsonObject();
    setMerchant(params);
    return params;
  }

  private GlobalPapayContract getContract(String path, JsonObject params) throws WxPayException {
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(params);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalPapayContract.class);
  }

  @Override
  public GlobalPapayContract queryContract(String contractId, GlobalPapayMerchant merchant)
    throws WxPayException {
    String path = String.format("/v3/global/papay/contracts/%s", GlobalPayUtils.encode(contractId));
    return getContract(path, merchantParams(merchant));
  }

  @Override
  public GlobalPapayContract queryContractByCode(
    String outContractCode, int planId, GlobalPapayMerchant merchant) throws WxPayException {
    String path = String.format("/v3/global/papay/contracts/out-contract-code/%s",
      GlobalPayUtils.encode(outContractCode));
    JsonObject params = merchantParams(merchant);
    params.addProperty("plan_id", planId);
    return getContract(path, params);
  }

  @Override
  public void terminateContract(String contractId, String terminationNote, GlobalPapayMerchant merchant)
    throws WxPayException {
    String path = String.format("/v3/global/papay/contracts/%s/terminate", GlobalPayUtils.encode(contractId));
    JsonObject body = merchantParams(merchant);
    body.addProperty("termination_note", terminationNote);
    payService.postV3WithWechatpaySerial(GlobalPayUtils.baseUrl(payService.getConfig()) + path, body.toString());
  }

  @Override
  public GlobalPapayTransaction charge(GlobalPapayChargeRequest request) throws WxPayException {
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    setMerchant(body);
    if (StringUtils.isBlank(request.getNotifyUrl())) {
      body.addProperty("notify_url", payService.getConfig().getNotifyUrl());
    }
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/papay/transactions";
    return GSON.fromJson(payService.postV3WithWechatpaySerial(url, body.toString()), GlobalPapayTransaction.class);
  }

  private GlobalPapayTransaction getTransaction(String path, String subMchId) throws WxPayException {
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path;
    if (StringUtils.isNotBlank(subMchId)) {
      url += "?sub_mchid=" + GlobalPayUtils.encode(subMchId);
    }
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalPapayTransaction.class);
  }

  @Override
  public GlobalPapayTransaction queryTransaction(String transactionId, String subMchId) throws WxPayException {
    String path = String.format("/v3/global/papay/transactions/%s", GlobalPayUtils.encode(transactionId));
    return getTransaction(path, subMchId);
  }

  @Override
  public GlobalPapayTransaction queryTransactionByOutTradeNo(String outTradeNo, String subMchId)
    throws WxPayException {
    String path = String.format("/v3/global/papay/transactions/out-trade-no/%s",
      GlobalPayUtils.encode(outTradeNo));
    return getTransaction(path, subMchId);
  }

  @Override
  public void reverse(String outTradeNo, String subMchId) throws WxPayException {
    String path = String.format("/v3/global/papay/transactions/out-trade-no/%s/reverse",
      GlobalPayUtils.encode(outTradeNo));
    JsonObject body = new JsonObject();
    if (StringUtils.isNotBlank(subMchId)) {
      body.addProperty("sub_mchid", subMchId);
    }
    payService.postV3WithWechatpaySerial(GlobalPayUtils.baseUrl(payService.getConfig()) + path, body.toString());
  }

  @Override
  public GlobalPapayContractNotifyResult parseContractNotify(String notifyData, SignatureHeader header)
    throws WxPayException {
    GlobalPayUtils.requireSignature(header);
    GlobalPapayContractNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, GlobalPapayContractNotifyResult.class, GlobalPapayContractEvent.class);
    String event = notify.getRawData().getEventType();
    if (notify.getResult() == null || !("PAPAY.SIGN".equals(event) || "PAPAY.TERMINATE".equals(event))) {
      throw new WxPayException("境外签约与解约通知类型或数据不符合预期");
    }
    return notify;
  }

  @Override
  public GlobalPapayTransactionNotifyResult parseTransactionNotify(String notifyData, SignatureHeader header)
    throws WxPayException {
    GlobalPayUtils.requireSignature(header);
    GlobalPapayTransactionNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, GlobalPapayTransactionNotifyResult.class, GlobalPapayTransaction.class);
    String event = notify.getRawData().getEventType();
    if (notify.getResult() == null || !"TRANSACTION.SUCCESS".equals(event)
      || StringUtils.isBlank(notify.getResult().getContractId())) {
      throw new WxPayException("境外扣款结果通知类型或数据不符合预期");
    }
    return notify;
  }
}
