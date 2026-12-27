package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalRefundBalance;
import com.github.binarywang.wxpay.bean.global.GlobalRefundEvent;
import com.github.binarywang.wxpay.bean.global.GlobalRefundFunding;
import com.github.binarywang.wxpay.bean.global.GlobalRefundNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalRefundPage;
import com.github.binarywang.wxpay.bean.global.GlobalRefundRequest;
import com.github.binarywang.wxpay.bean.global.GlobalRefundResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalRefundService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.HashSet;
import java.util.Set;

/** 境外交易退款。 */
@RequiredArgsConstructor
public class GlobalRefundServiceImpl implements GlobalRefundService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private static void checkOrder(String transactionId, String outTradeNo) throws WxPayException {
    if (StringUtils.isBlank(transactionId) == StringUtils.isBlank(outTradeNo)) {
      throw new WxPayException("微信支付订单号和商户订单号必须且只能指定一个");
    }
  }

  private static void checkAmount(GlobalRefundRequest.Amount amount) throws WxPayException {
    if (amount == null || amount.getRefund() == null || amount.getTotal() == null
      || amount.getRefund() <= 0 || amount.getRefund() > amount.getTotal() || StringUtils.isBlank(amount.getCurrency())) {
      throw new WxPayException("请提供有效的退款金额、原订单金额和标价币种");
    }
    if (amount.getFrom() == null) {
      return;
    }
    Set<String> sources = new HashSet<>();
    long remaining = amount.getRefund();
    for (GlobalRefundFunding funding : amount.getFrom()) {
      if (funding == null || StringUtils.isBlank(funding.getFundSource()) || !sources.add(funding.getFundSource())
        || funding.getAmount() == null || funding.getAmount() < 0 || funding.getAmount() > remaining) {
        throw new WxPayException("退款出资来源重复或出资金额无效");
      }
      remaining -= funding.getAmount();
    }
    if (remaining != 0) {
      throw new WxPayException("退款出资金额之和必须等于退款金额");
    }
  }

  @Override
  public GlobalRefundResult refund(GlobalRefundRequest request) throws WxPayException {
    checkOrder(request.getTransactionId(), request.getOutTradeNo());
    checkAmount(request.getAmount());
    if (request.getAmount().getFrom() != null && StringUtils.isNotBlank(request.getSource())) {
      throw new WxPayException("分账退款出资明细与普通退款资金来源不可同时指定");
    }
    if (StringUtils.isBlank(request.getOutRefundNo())) {
      throw new WxPayException("商户退款单号不能为空");
    }
    WxPayConfig config = payService.getConfig();
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    body.remove(StringUtils.isBlank(request.getTransactionId()) ? "transaction_id" : "out_trade_no");
    if (StringUtils.isNotBlank(request.getSubMchId())) {
      body.remove("mchid");
      body.remove("appid");
      body.addProperty("sp_mchid", StringUtils.defaultIfBlank(request.getSpMchId(), config.getMchId()));
      body.addProperty("sp_appid", StringUtils.defaultIfBlank(request.getSpAppId(), config.getAppId()));
    } else {
      body.remove("sp_mchid");
      body.remove("sp_appid");
      body.remove("sub_mchid");
      body.remove("sub_appid");
      body.addProperty("mchid", StringUtils.defaultIfBlank(request.getMchId(), config.getMchId()));
      body.addProperty("appid", StringUtils.defaultIfBlank(request.getAppId(), config.getAppId()));
    }
    String url = GlobalPayUtils.baseUrl(config) + "/v3/global/refunds";
    return GSON.fromJson(payService.postV3WithWechatpaySerial(url, body.toString()), GlobalRefundResult.class);
  }

  private GlobalRefundResult getRefund(String path, String subMchId) throws WxPayException {
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path + GlobalPayUtils.query(
      GlobalPayUtils.merchant(payService.getConfig(), subMchId));
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalRefundResult.class);
  }

  @Override
  public GlobalRefundResult queryRefund(String refundId, String subMchId) throws WxPayException {
    String path = String.format("/v3/global/refunds/id/%s", GlobalPayUtils.encode(refundId));
    return getRefund(path, subMchId);
  }

  @Override
  public GlobalRefundResult queryRefundByOutRefundNo(String outRefundNo, String subMchId)
    throws WxPayException {
    String path = String.format("/v3/global/refunds/out-refund-no/%s", GlobalPayUtils.encode(outRefundNo));
    return getRefund(path, subMchId);
  }

  @Override
  public GlobalRefundPage queryRefunds(
    String transactionId, String outTradeNo, String subMchId, int offset, int count)
    throws WxPayException {
    checkOrder(transactionId, outTradeNo);
    if (offset < 0 || count <= 0 || count > 20) {
      throw new WxPayException("退款分页起始位置不能为负数，每页笔数应在 1 至 20 之间");
    }
    JsonObject query = GlobalPayUtils.merchant(payService.getConfig(), subMchId);
    if (StringUtils.isNotBlank(transactionId)) {
      query.addProperty("transaction_id", transactionId);
    } else {
      query.addProperty("out_trade_no", outTradeNo);
    }
    query.addProperty("offset", offset);
    query.addProperty("count", count);
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/refunds" + GlobalPayUtils.query(query);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalRefundPage.class);
  }

  @Override
  public GlobalRefundNotifyResult parseRefundNotify(String notifyData, SignatureHeader header)
    throws WxPayException {
    GlobalPayUtils.requireSignature(header);
    GlobalRefundNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, GlobalRefundNotifyResult.class, GlobalRefundEvent.class);
    String event = notify.getRawData().getEventType();
    if (notify.getResult() == null || !("REFUND.SUCCESS".equals(event) || "REFUND.CLOSED".equals(event))) {
      throw new WxPayException("境外退款通知类型或数据不符合预期");
    }
    return notify;
  }

  @Override
  public GlobalRefundBalance queryRechargeBalance() throws WxPayException {
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/refund/recharge-balance";
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalRefundBalance.class);
  }

  @Override
  public GlobalRefundBalance querySubMerchantRechargeBalance(String subMchId) throws WxPayException {
    String path = String.format("/v3/global/refund/partner/recharge-balance/sub-mchid/%s",
      GlobalPayUtils.encode(subMchId));
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + path;
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalRefundBalance.class);
  }
}
