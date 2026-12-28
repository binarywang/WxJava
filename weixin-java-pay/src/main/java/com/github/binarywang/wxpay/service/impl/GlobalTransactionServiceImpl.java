package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalCertificates;
import com.github.binarywang.wxpay.bean.global.GlobalDepositOrder;
import com.github.binarywang.wxpay.bean.global.GlobalDepositRequest;
import com.github.binarywang.wxpay.bean.global.GlobalDepositResult;
import com.github.binarywang.wxpay.bean.global.GlobalMicropayBase;
import com.github.binarywang.wxpay.bean.global.GlobalMicropayRequest;
import com.github.binarywang.wxpay.bean.global.GlobalSettlementRequest;
import com.github.binarywang.wxpay.bean.global.GlobalSettlementResult;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalTransactionService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.AesUtils;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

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

  private LocalDate settlementDate(String value) throws WxPayException {
    if (value == null || !value.matches("[0-9]{8}")) {
      throw new WxPayException("结算日期应为 yyyyMMdd");
    }
    try {
      return LocalDate.parse(value, DateTimeFormatter.BASIC_ISO_DATE);
    } catch (DateTimeParseException e) {
      throw new WxPayException("结算日期无效", e);
    }
  }

  @Override
  public GlobalSettlementResult querySettlements(GlobalSettlementRequest request) throws WxPayException {
    if (request == null || request.getLimit() == null || request.getLimit() < 1 || request.getLimit() > 30
      || request.getOffset() == null || request.getOffset() < 0 || request.getOffset() > 0xffffffffL) {
      throw new WxPayException("结算查询须指定 1 至 30 的条数和非负的 uint32 起始位置");
    }
    boolean settled = "SETTLED".equals(request.getSettleState());
    if (!settled && !"UNSETTLE".equals(request.getSettleState())) {
      throw new WxPayException("结算状态须为 SETTLED 或 UNSETTLE");
    }
    String start = request.getSettleStartDate();
    String end = request.getSettleEndDate();
    LocalDate from = settled || start != null ? settlementDate(start) : null;
    LocalDate to = settled || end != null ? settlementDate(end) : null;
    if (from != null && to != null && from.isAfter(to)) {
      throw new WxPayException("结算开始日期不能晚于结束日期");
    }
    JsonObject params = GSON.toJsonTree(request).getAsJsonObject();
    if (StringUtils.isBlank(request.getSubMchId())) {
      params.remove("sub_mchid");
    }
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/settle/settlements"
      + GlobalPayUtils.query(params);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalSettlementResult.class);
  }

  @Override
  public GlobalCertificates downloadCertificates() throws WxPayException {
    String key = payService.getConfig().getApiV3Key();
    if (key == null || key.getBytes(StandardCharsets.UTF_8).length != 32) {
      throw new WxPayException("下载境外平台证书须配置 32 字节 APIv3 密钥");
    }
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/certificates";
    String body = payService.getV3WithWechatPaySerial(url);
    try {
      GlobalCertificates result = GSON.fromJson(body, GlobalCertificates.class);
      if (result == null || result.getData() == null || result.getData().isEmpty()) {
        throw new WxPayException("境外平台证书列表为空");
      }
      AesUtils aes = new AesUtils(key.getBytes(StandardCharsets.UTF_8));
      CertificateFactory factory = CertificateFactory.getInstance("X.509");
      for (GlobalCertificates.Entry entry : result.getData()) {
        decryptCertificate(entry, aes, factory);
      }
      return result;
    } catch (GeneralSecurityException | IOException | RuntimeException e) {
      throw new WxPayException("境外平台证书解析或解密失败", e);
    }
  }

  private void decryptCertificate(GlobalCertificates.Entry entry, AesUtils aes, CertificateFactory factory)
    throws GeneralSecurityException, IOException, WxPayException {
    if (entry == null || StringUtils.isAnyBlank(entry.getSerialNo(), entry.getEffectiveTime(), entry.getExpireTime())
      || !entry.getSerialNo().matches("[0-9a-fA-F]{1,40}")
      || !OffsetDateTime.parse(entry.getEffectiveTime()).isBefore(OffsetDateTime.parse(entry.getExpireTime()))) {
      throw new WxPayException("境外平台证书元数据无效");
    }
    GlobalCertificates.EncryptedCertificate encrypted = entry.getEncryptCertificate();
    if (encrypted == null || !"AEAD_AES_256_GCM".equals(encrypted.getAlgorithm())
      || !"certificate".equals(encrypted.getAssociatedData())
      || StringUtils.isAnyBlank(encrypted.getNonce(), encrypted.getCiphertext())) {
      throw new WxPayException("境外平台证书加密参数无效");
    }
    String pem = aes.decryptToString(encrypted.getAssociatedData().getBytes(StandardCharsets.UTF_8),
      encrypted.getNonce().getBytes(StandardCharsets.UTF_8), encrypted.getCiphertext());
    X509Certificate certificate = (X509Certificate) factory.generateCertificate(
      new ByteArrayInputStream(pem.getBytes(StandardCharsets.UTF_8)));
    if (!certificate.getSerialNumber().equals(new BigInteger(entry.getSerialNo(), 16))) {
      throw new WxPayException("境外平台证书序列号不匹配");
    }
    entry.setCertificate(certificate);
  }
}
