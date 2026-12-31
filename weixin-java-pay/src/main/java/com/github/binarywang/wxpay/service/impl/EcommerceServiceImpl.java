package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.*;
import com.github.binarywang.wxpay.bean.ecommerce.enums.FundBillTypeEnum;
import com.github.binarywang.wxpay.bean.ecommerce.enums.SpAccountTypeEnum;
import com.github.binarywang.wxpay.bean.notify.CombineNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayPartnerNotifyV3Result;
import com.github.binarywang.wxpay.bean.request.*;
import com.github.binarywang.wxpay.bean.result.CombineQueryResult;
import com.github.binarywang.wxpay.bean.result.CombineTransactionsResult;
import com.github.binarywang.wxpay.bean.result.WxPayPartnerOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.EcommerceService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.AesUtils;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.common.base.CaseFormat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.cert.X509Certificate;
import java.util.*;

@RequiredArgsConstructor
public class EcommerceServiceImpl implements EcommerceService {

  private static final Gson GSON = new GsonBuilder().create();

  private final WxPayService payService;

  @Override
  public ApplymentsResult createApply(ApplymentsRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("二级商户进件申请参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/applyments/", this.payService.getPayBaseUrl());
    ApplymentsRequest payload = GSON.fromJson(GSON.toJsonTree(request), ApplymentsRequest.class);
    encryptSensitiveFields(payload);

    String result = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, ApplymentsResult.class);
  }

  @Override
  public ApplymentsStatusResult queryApplyStatusByApplymentId(String applymentId) throws WxPayException {
    validateRequiredId(applymentId, "applymentId", 64);
    String url = String.format("%s/v3/ecommerce/applyments/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(applymentId));
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, ApplymentsStatusResult.class);
  }

  @Override
  public ApplymentsStatusResult queryApplyStatusByOutRequestNo(String outRequestNo) throws WxPayException {
    validateRequiredId(outRequestNo, "outRequestNo", 124);
    String url = String.format("%s/v3/ecommerce/applyments/out-request-no/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outRequestNo));
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, ApplymentsStatusResult.class);
  }

  @Override
  public ApplymentsResult revokeApplyByApplymentId(String applymentId) throws WxPayException {
    validateRequiredId(applymentId, "applymentId", 32);
    String url = String.format("%s/v3/ecommerce/applyments/%s/revoke",
      this.payService.getPayBaseUrl(), encodePathSegment(applymentId));
    String response = this.payService.postV3(url, "");
    return GSON.fromJson(response, ApplymentsResult.class);
  }

  @Override
  public ApplymentsResult revokeApplyByOutRequestNo(String outRequestNo) throws WxPayException {
    validateRequiredId(outRequestNo, "outRequestNo", 124);
    String url = String.format("%s/v3/ecommerce/applyments/out-request-no/%s/revoke",
      this.payService.getPayBaseUrl(), encodePathSegment(outRequestNo));
    String response = this.payService.postV3(url, "");
    return GSON.fromJson(response, ApplymentsResult.class);
  }

  @Override
  public CombineTransactionsResult combine(TradeTypeEnum tradeType,
                                           com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest request) throws WxPayException {
    return this.payService.combine(tradeType, request);
  }

  @Override
  public <T> T combineTransactions(TradeTypeEnum tradeType,
                                    com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest request) throws WxPayException {
    return this.payService.combineTransactions(tradeType, request);
  }

  @Override
  public CombineNotifyResult parseCombineNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    return this.payService.parseCombineNotifyResult(notifyData, header);
  }

  @Override
  public CombineQueryResult queryCombine(String combineOutTradeNo) throws WxPayException {
    return this.payService.queryCombine(combineOutTradeNo);
  }

  @Override
  public void closeCombine(CombineCloseRequest request) throws WxPayException {
    this.payService.closeCombine(request);
  }

  @Override
  public WxPayUnifiedOrderV3Result unifiedPartnerOrder(TradeTypeEnum tradeType, WxPayPartnerUnifiedOrderV3Request request) throws WxPayException {
    return this.payService.unifiedPartnerOrderV3(tradeType, request);
  }

  @Override
  public <T> T createPartnerOrder(TradeTypeEnum tradeType, WxPayPartnerUnifiedOrderV3Request request) throws WxPayException {
    return this.payService.createPartnerOrderV3(tradeType, request);
  }

  @Override
  public WxPayPartnerNotifyV3Result parsePartnerNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    return this.payService.parsePartnerOrderNotifyV3Result(notifyData, header);
  }

  @Override
  public WxPayPartnerOrderQueryV3Result queryPartnerOrder(WxPayPartnerOrderQueryV3Request request) throws WxPayException {
    return this.payService.queryPartnerOrderV3(request);
  }

  @Override
  public void closePartnerOrder(WxPayPartnerOrderCloseV3Request request) throws WxPayException {
    this.payService.closePartnerOrderV3(request);
  }

  @Override
  public FundBalanceResult spNowBalance(SpAccountTypeEnum accountType) throws WxPayException {
    if (accountType == null) {
      throw new WxPayException("账户类型accountType不能为空");
    }
    String url = String.format("%s/v3/merchant/fund/balance/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(accountType.name()));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, FundBalanceResult.class);
  }

  @Override
  public FundBalanceResult spDayEndBalance(SpAccountTypeEnum accountType, String date) throws WxPayException {
    if (accountType == null) {
      throw new WxPayException("账户类型accountType不能为空");
    }
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/merchant/fund/dayendbalance/")
      .append(encodePathSegment(accountType.name()));
    if (StringUtils.isNotBlank(date)) {
      url.append("?date=").append(SensitiveRequestUtils.encodeQueryValue(date));
    }
    String response = this.payService.getV3(url.toString());
    return GSON.fromJson(response, FundBalanceResult.class);
  }

  @Override
  public FundBalanceResult subNowBalance(String subMchid) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    String url = String.format("%s/v3/ecommerce/fund/balance/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, FundBalanceResult.class);
  }

  @Override
  public FundBalanceResult subNowBalance(String subMchid, SpAccountTypeEnum accountType) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    String url = String.format("%s/v3/ecommerce/fund/balance/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(subMchid));
    if (Objects.nonNull(accountType)) {
      url += "?account_type=" + SensitiveRequestUtils.encodeQueryValue(accountType.getValue());
    }
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, FundBalanceResult.class);
  }

  @Override
  public FundBalanceResult subDayEndBalance(String subMchid, String date) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    if (StringUtils.isBlank(date)) {
      throw new WxPayException("查询二级商户日终余额日期date不能为空");
    }
    String url = String.format("%s/v3/ecommerce/fund/enddaybalance/%s?date=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(subMchid), SensitiveRequestUtils.encodeQueryValue(date));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, FundBalanceResult.class);
  }

  @Override
  public ProfitSharingResult profitSharing(ProfitSharingRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求分账参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/profitsharing/orders", this.payService.getPayBaseUrl());
    ProfitSharingRequest payload = GSON.fromJson(GSON.toJsonTree(request), ProfitSharingRequest.class);
    boolean hasSensitiveName = false;
    if (payload.getReceivers() != null) {
      for (ProfitSharingRequest.Receiver receiver : payload.getReceivers()) {
        if (receiver != null && StringUtils.isNotBlank(receiver.getReceiverName())) {
          hasSensitiveName = true;
          break;
        }
      }
    }
    if (hasSensitiveName) {
      encryptSensitiveFields(payload);
    }
    String response = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(response, ProfitSharingResult.class);
  }

  @Override
  public ProfitSharingResult queryProfitSharing(ProfitSharingQueryRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getSubMchid(), request.getTransactionId(), request.getOutOrderNo())) {
      throw new WxPayException("查询分账结果必填参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/profitsharing/orders?sub_mchid=%s&transaction_id=%s&out_order_no=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(request.getSubMchid()),
      encodePathSegment(request.getTransactionId()), encodePathSegment(request.getOutOrderNo()));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, ProfitSharingResult.class);
  }

  @Override
  public ProfitSharingOrdersUnSplitAmountResult queryProfitSharingOrdersUnsplitAmount(ProfitSharingOrdersUnSplitAmountRequest request) throws WxPayException {
    if (request == null || StringUtils.isBlank(request.getTransactionId())) {
      throw new WxPayException("查询订单剩余待分金额transactionId不能为空");
    }
    validateRequiredId(request.getTransactionId(), "transactionId", 32);
    String url = String.format("%s/v3/ecommerce/profitsharing/orders/%s/amounts",
      this.payService.getPayBaseUrl(), encodePathSegment(request.getTransactionId()));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, ProfitSharingOrdersUnSplitAmountResult.class);
  }

  @Override
  public ProfitSharingReceiverResult addReceivers(ProfitSharingReceiverRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("添加分账接收方参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/profitsharing/receivers/add", this.payService.getPayBaseUrl());
    String response;
    if (StringUtils.isNotBlank(request.getEncryptedName())) {
      ProfitSharingReceiverRequest payload = GSON.fromJson(
        GSON.toJsonTree(request), ProfitSharingReceiverRequest.class);
      encryptSensitiveFields(payload);
      response = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    } else if (request.getEncryptedName() != null) {
      ProfitSharingReceiverRequest payload = GSON.fromJson(
        GSON.toJsonTree(request), ProfitSharingReceiverRequest.class);
      payload.setEncryptedName(null);
      response = this.payService.postV3(url, GSON.toJson(payload));
    } else {
      response = this.payService.postV3(url, GSON.toJson(request));
    }
    return GSON.fromJson(response, ProfitSharingReceiverResult.class);
  }

  @Override
  public ProfitSharingReceiverResult deleteReceivers(ProfitSharingReceiverRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("删除分账接收方参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/profitsharing/receivers/delete", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ProfitSharingReceiverResult.class);
  }

  @Override
  public ReturnOrdersResult returnOrders(ReturnOrdersRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求分账回退参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/profitsharing/returnorders", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ReturnOrdersResult.class);
  }

  @Override
  public ReturnOrdersResult queryReturnOrders(ReturnOrdersQueryRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getSubMchid(), request.getOutReturnNo())
      || StringUtils.isAllBlank(request.getOrderId(), request.getOutOrderNo())) {
      throw new WxPayException("查询分账回退结果必填参数不能为空");
    }
    String subMchid = encodePathSegment(request.getSubMchid());
    String outReturnNo = encodePathSegment(request.getOutReturnNo());
    String url;
    if (StringUtils.isBlank(request.getOrderId())) {
      url = String.format("%s/v3/ecommerce/profitsharing/returnorders?sub_mchid=%s&out_order_no=%s&out_return_no=%s",
        this.payService.getPayBaseUrl(), subMchid, encodePathSegment(request.getOutOrderNo()), outReturnNo);
    } else {
      url = String.format("%s/v3/ecommerce/profitsharing/returnorders?sub_mchid=%s&order_id=%s&out_return_no=%s",
        this.payService.getPayBaseUrl(), subMchid, encodePathSegment(request.getOrderId()), outReturnNo);
    }
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, ReturnOrdersResult.class);
  }

  @Override
  public ProfitSharingResult finishOrder(FinishOrderRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("解冻剩余资金请求参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/profitsharing/finish-order", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ProfitSharingResult.class);
  }

  @Override
  public RefundsResult refunds(RefundsRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("申请退款请求参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/refunds/apply", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, RefundsResult.class);
  }

  @Override
  public RefundQueryResult queryRefundByRefundId(String subMchid, String refundId) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    validateRequiredId(refundId, "refundId", 32);
    String url = String.format("%s/v3/ecommerce/refunds/id/%s?sub_mchid=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(refundId), SensitiveRequestUtils.encodeQueryValue(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, RefundQueryResult.class);
  }


  @Override
  public ReturnAdvanceResult refundsReturnAdvance(String subMchid, String refundId) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    validateRequiredId(refundId, "refundId", 32);
    String url = String.format("%s/v3/ecommerce/refunds/%s/return-advance",
      this.payService.getPayBaseUrl(), encodePathSegment(refundId));
    Map<String, String> request = new HashMap<>();
    request.put("sub_mchid", subMchid);
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ReturnAdvanceResult.class);
  }


  @Override
  public ReturnAdvanceResult queryRefundsReturnAdvance(String subMchid, String refundId) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    validateRequiredId(refundId, "refundId", 32);
    String url = String.format("%s/v3/ecommerce/refunds/%s/return-advance?sub_mchid=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(refundId), SensitiveRequestUtils.encodeQueryValue(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, ReturnAdvanceResult.class);
  }


  @Override
  public RefundQueryResult queryRefundByOutRefundNo(String subMchid, String outRefundNo) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    validateRequiredId(outRefundNo, "outRefundNo", 64);
    String url = String.format("%s/v3/ecommerce/refunds/out-refund-no/%s?sub_mchid=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outRefundNo), SensitiveRequestUtils.encodeQueryValue(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, RefundQueryResult.class);
  }

  @Override
  public AbnormalRefundResult applyAbnormalRefund(String refundId, AbnormalRefundRequest request) throws WxPayException {
    if (StringUtils.isBlank(refundId) || refundId.length() > 32 || ".".equals(refundId) || "..".equals(refundId)) {
      throw new WxPayException("refundId不能为空且长度不能超过32");
    }
    if (request == null || StringUtils.isAnyBlank(request.getSubMchid(), request.getOutRefundNo(), request.getType())) {
      throw new WxPayException("发起异常退款必填参数不能为空");
    }
    if (!StringUtils.equalsAny(request.getType(), "USER_BANK_CARD", "MERCHANT_BANK_CARD")) {
      throw new WxPayException("不支持的异常退款处理方式: " + request.getType());
    }
    if ("USER_BANK_CARD".equals(request.getType()) && StringUtils.isAnyBlank(
      request.getBankType(), request.getBankAccount(), request.getRealName())) {
      throw new WxPayException("退款到用户银行卡时 bankType、bankAccount 和 realName 不能为空");
    }
    AbnormalRefundRequest payload = AbnormalRefundRequest.newBuilder()
      .subMchid(request.getSubMchid())
      .outRefundNo(request.getOutRefundNo())
      .type(request.getType())
      .bankType(StringUtils.trimToNull(request.getBankType()))
      .bankAccount(StringUtils.trimToNull(request.getBankAccount()))
      .realName(StringUtils.trimToNull(request.getRealName()))
      .build();
    if (payload.getBankAccount() != null || payload.getRealName() != null) {
      Verifier verifier = this.payService.getConfig().getVerifier();
      X509Certificate certificate = verifier == null ? null : verifier.getValidCertificate();
      if (certificate == null) {
        throw new WxPayException("未配置微信支付公钥或平台证书，无法加密敏感字段");
      }
      RsaCryptoUtil.encryptFields(payload, certificate);
    }
    String encodedRefundId;
    try {
      encodedRefundId = URLEncoder.encode(refundId, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
    String url = String.format("%s/v3/ecommerce/refunds/%s/apply-abnormal-refund",
      this.payService.getPayBaseUrl(), encodedRefundId);
    String response = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(response, AbnormalRefundResult.class);
  }

  @Override
  public RefundNotifyResult parseRefundNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    if (Objects.nonNull(header) && !payService.verifyNotifySign(header, notifyData)) {
      throw new WxPayException("非法请求，头部信息验证失败");
    }
    NotifyResponse response = GSON.fromJson(notifyData, NotifyResponse.class);
    NotifyResponse.Resource resource = response.getResource();
    String cipherText = resource.getCiphertext();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      String result = AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key);
      RefundNotifyResult notifyResult = GSON.fromJson(result, RefundNotifyResult.class);
      notifyResult.setRawData(response);
      return notifyResult;
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
  }

  @Override
  public WithdrawNotifyResult parseWithdrawNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    if (Objects.nonNull(header) && !payService.verifyNotifySign(header, notifyData)) {
      throw new WxPayException("非法请求，头部信息验证失败");
    }
    NotifyResponse response = GSON.fromJson(notifyData, NotifyResponse.class);
    NotifyResponse.Resource resource = response.getResource();
    String cipherText = resource.getCiphertext();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      String result = AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key);
      WithdrawNotifyResult notifyResult = GSON.fromJson(result, WithdrawNotifyResult.class);
      notifyResult.setRawData(response);
      return notifyResult;
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
  }

  @Override
  public SubWithdrawResult subWithdraw(SubWithdrawRequest request) throws WxPayException {
    String url = String.format("%s/v3/ecommerce/fund/withdraw", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, SubWithdrawResult.class);
  }

  @Override
  public SpWithdrawResult spWithdraw(SpWithdrawRequest request) throws WxPayException {
    String url = String.format("%s/v3/merchant/fund/withdraw", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, SpWithdrawResult.class);
  }

  @Override
  public SubWithdrawStatusResult querySubWithdrawByOutRequestNo(String subMchid, String outRequestNo) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    validateRequiredId(outRequestNo, "outRequestNo", 64);
    String url = String.format("%s/v3/ecommerce/fund/withdraw/out-request-no/%s?sub_mchid=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outRequestNo), SensitiveRequestUtils.encodeQueryValue(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, SubWithdrawStatusResult.class);
  }

  @Override
  public SubWithdrawStatusResult querySubWithdrawByWithdrawId(String subMchid, String withdrawId)
    throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    validateRequiredId(withdrawId, "withdrawId", 128);
    String url = String.format("%s/v3/ecommerce/fund/withdraw/%s?sub_mchid=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(withdrawId), encodePathSegment(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, SubWithdrawStatusResult.class);
  }

  @Override
  public SpWithdrawStatusResult querySpWithdrawByOutRequestNo(String outRequestNo) throws WxPayException {
    validateRequiredId(outRequestNo, "outRequestNo", 64);
    String url = String.format("%s/v3/merchant/fund/withdraw/out-request-no/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outRequestNo));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, SpWithdrawStatusResult.class);
  }

  @Override
  public SpWithdrawStatusResult querySpWithdrawByWithdrawId(String withdrawId) throws WxPayException {
    validateRequiredId(withdrawId, "withdrawId", 128);
    String url = String.format("%s/v3/merchant/fund/withdraw/withdraw-id/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(withdrawId));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, SpWithdrawStatusResult.class);
  }

  @Override
  public SubDayEndBalanceWithdrawResult subDayEndBalanceWithdraw(SubDayEndBalanceWithdrawRequest request) throws WxPayException {
    String url = String.format("%s/v3/ecommerce/fund/balance-withdraw", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, SubDayEndBalanceWithdrawResult.class);
  }

  @Override
  public SubDayEndBalanceWithdrawStatusResult querySubDayEndBalanceWithdraw(String subMchid, String outRequestNo) throws WxPayException {
    String url = String.format("%s/v3/ecommerce/fund/balance-withdraw/out-request-no/%s?sub_mchid=%s", this.payService.getPayBaseUrl(), outRequestNo, subMchid);
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, SubDayEndBalanceWithdrawStatusResult.class);
  }

  @Override
  public PlatDayEndBalanceWithdrawResult platDayEndBalanceWithdraw(PlatDayEndBalanceWithdrawRequest request)
    throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getSubMchid(), request.getOutRequestNo(),
      request.getCalculateAmountType())) {
      throw new WxPayException("日终余额预约提现必填参数不能为空");
    }
    if (!StringUtils.equalsAny(request.getCalculateAmountType(), "ONLY_DAY_END_BALANCE", "ALLOW_CURRENT_BALANCE")) {
      throw new WxPayException("不支持的计算提现金额方式: " + request.getCalculateAmountType());
    }
    if (request.getReserveAmount() != null && request.getReserveAmount() < 0) {
      throw new WxPayException("留存额不能为负数");
    }
    if (StringUtils.isNotBlank(request.getNotifyUrl())
      && (!request.getNotifyUrl().startsWith("https://") || request.getNotifyUrl().contains("?"))) {
      throw new WxPayException("提现结果通知地址必须为HTTPS且不能携带URL参数");
    }
    String url = String.format("%s/v3/platsolution/ecommerce/withdraw/day-end-balance-withdraw",
      this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, PlatDayEndBalanceWithdrawResult.class);
  }

  @Override
  public PlatDayEndBalanceWithdrawResult queryPlatDayEndBalanceWithdraw(String subMchid, String outRequestNo)
    throws WxPayException {
    if (StringUtils.isAnyBlank(subMchid, outRequestNo) || ".".equals(outRequestNo) || "..".equals(outRequestNo)) {
      throw new WxPayException("subMchid和outRequestNo不能为空");
    }
    String encodedOutRequestNo;
    String encodedSubMchid;
    try {
      encodedOutRequestNo = URLEncoder.encode(outRequestNo, StandardCharsets.UTF_8.name()).replace("+", "%20");
      encodedSubMchid = URLEncoder.encode(subMchid, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
    String url = String.format(
      "%s/v3/platsolution/ecommerce/withdraw/day-end-balance-withdraw/out-request-no/%s?sub_mchid=%s",
      this.payService.getPayBaseUrl(), encodedOutRequestNo, encodedSubMchid);
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, PlatDayEndBalanceWithdrawResult.class);
  }

  @Override
  public void modifySettlement(String subMchid, SettlementRequest request) throws WxPayException {
    String url = String.format("%s/v3/apply4sub/sub_merchants/%s/modify-settlement", this.payService.getPayBaseUrl(), subMchid);
    RsaCryptoUtil.encryptFields(request, this.payService.getConfig().getVerifier().getValidCertificate());
    this.payService.postV3WithWechatpaySerial(url, GSON.toJson(request));
  }

  @Override
  public SettlementResult querySettlement(String subMchid) throws WxPayException {
    String url = String.format("%s/v3/apply4sub/sub_merchants/%s/settlement", this.payService.getPayBaseUrl(), subMchid);
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, SettlementResult.class);
  }

  @Override
  public TradeBillResult applyBill(TradeBillRequest request) throws WxPayException {
    String url = String.format("%s/v3/bill/tradebill?%s", this.payService.getPayBaseUrl(), this.parseURLPair(request));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, TradeBillResult.class);
  }

  @Override
  public FundBillResult applyFundBill(FundBillTypeEnum billType, FundBillRequest request) throws WxPayException {
    if (billType == null || request == null) {
      throw new WxPayException("资金账单类型和请求参数不能为空");
    }
    if (FundBillTypeEnum.SUB_FUND_FLOW_BILL.equals(billType)
      && StringUtils.isAnyBlank(request.getBillDate(), request.getAccountType(), request.getAlgorithm())) {
      throw new WxPayException("申请二级商户资金账单时 billDate、accountType 和 algorithm 不能为空");
    }
    String url = String.format(billType.getUrl(), this.payService.getPayBaseUrl(), this.parseURLPair(request));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, FundBillResult.class);
  }

  @Override
  public InputStream downloadBill(String url) throws WxPayException {
    return this.payService.downloadV3(url);
  }

  @Override
  public SubsidiesCreateResult subsidiesCreate(SubsidiesCreateRequest subsidiesCreateRequest) throws WxPayException{
    String url = String.format("%s/v3/ecommerce/subsidies/create", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(subsidiesCreateRequest));
    return GSON.fromJson(response, SubsidiesCreateResult.class);
  }

  @Override
  public  SubsidiesReturnResult subsidiesReturn(SubsidiesReturnRequest subsidiesReturnRequest) throws WxPayException{
    String url = String.format("%s/v3/ecommerce/subsidies/return", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(subsidiesReturnRequest));
    return GSON.fromJson(response, SubsidiesReturnResult.class);
  }


  @Override
  public SubsidiesCancelResult subsidiesCancel(SubsidiesCancelRequest subsidiesCancelRequest) throws WxPayException{
    if (subsidiesCancelRequest == null) {
      throw new WxPayException("取消补差请求参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/subsidies/cancel", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(subsidiesCancelRequest));
    return GSON.fromJson(response, SubsidiesCancelResult.class);
  }

  @Override
  public AccountCancelApplicationsResult createdAccountCancelApplication(AccountCancelApplicationsRequest accountCancelApplicationsRequest) throws WxPayException {
    if (accountCancelApplicationsRequest == null) {
      throw new WxPayException("提交注销申请单参数不能为空");
    }
    String url = String.format("%s/v3/ecommerce/account/cancel-applications", this.payService.getPayBaseUrl());
    String response = this.payService.postV3(url, GSON.toJson(accountCancelApplicationsRequest));
    return GSON.fromJson(response, AccountCancelApplicationsResult.class);
  }

  @Override
  public AccountCancelApplicationsResult getAccountCancelApplication(String outApplyNo) throws WxPayException {
    validateRequiredId(outApplyNo, "outApplyNo", 64);
    String url = String.format("%s/v3/ecommerce/account/cancel-applications/out-apply-no/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outApplyNo));
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, AccountCancelApplicationsResult.class);
  }

  @Override
  public AccountCancelApplicationsMediaResult uploadMediaAccountCancelApplication(File imageFile) throws WxPayException, IOException {
    if (imageFile == null || !imageFile.isFile()) {
      throw new WxPayException("上传注销申请图片文件不能为空且须为有效文件");
    }
    String url = String.format("%s/v3/ecommerce/account/cancel-applications/media", this.payService.getPayBaseUrl());
    try (FileInputStream s1 = new FileInputStream(imageFile)) {
      String sha256 = DigestUtils.sha256Hex(s1);
      try (InputStream s2 = new FileInputStream(imageFile)) {
        WechatPayUploadHttpPost request = new WechatPayUploadHttpPost.Builder(URI.create(url))
          .withImage(imageFile.getName(), sha256, s2)
          .buildEcommerceAccount();
        String result = this.payService.postV3(url, request);
        return GSON.fromJson(result, AccountCancelApplicationsMediaResult.class);
      }
    }
  }

  @Override
  public AccountCancelWithdrawValidateResult validateAccountCancelWithdraw(String subMchid) throws WxPayException {
    validateRequiredId(subMchid, "subMchid", 32);
    String url = String.format("%s/v3/ecommerce/account/apply-cancel-withdraw/validate-cancel/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(subMchid));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, AccountCancelWithdrawValidateResult.class);
  }

  @Override
  public AccountCancelWithdrawApplyResult applyAccountCancelWithdraw(AccountCancelWithdrawApplyRequest request)
    throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getSubMchid(), request.getOutRequestNo())) {
      throw new WxPayException("提交注销提现申请必填参数不能为空");
    }
    validateMaxLength(request.getSubMchid(), "subMchid", 32);
    validateMaxLength(request.getOutRequestNo(), "outRequestNo", 32);
    validateMaxLength(request.getRemark(), "remark", 32);
    if (request.getAdditionalMaterials() != null && request.getAdditionalMaterials().size() > 10) {
      throw new WxPayException("补充材料最多上传10张");
    }
    AccountCancelWithdrawApplyRequest payload = GSON.fromJson(
      GSON.toJsonTree(request), AccountCancelWithdrawApplyRequest.class);
    if (payload.getPayeeInfo() != null) {
      if (StringUtils.isBlank(payload.getPayeeInfo().getAccountType())
        || payload.getPayeeInfo().getBankAccountInfo() == null
        || StringUtils.isAnyBlank(payload.getPayeeInfo().getBankAccountInfo().getAccountName(),
        payload.getPayeeInfo().getBankAccountInfo().getAccountBank(),
        payload.getPayeeInfo().getBankAccountInfo().getAccountNumber())) {
        throw new WxPayException("收款账号与银行账户必填信息不能为空");
      }
      encryptSensitiveFields(payload);
    }
    String url = this.payService.getPayBaseUrl() + "/v3/ecommerce/account/apply-cancel-withdraw";
    String response = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(response, AccountCancelWithdrawApplyResult.class);
  }

  @Override
  public AccountCancelWithdrawDetailResult queryAccountCancelWithdrawByOutRequestNo(String outRequestNo)
    throws WxPayException {
    validateRequiredId(outRequestNo, "outRequestNo", 32);
    String url = String.format("%s/v3/ecommerce/account/apply-cancel-withdraw/out-request-no/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outRequestNo));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, AccountCancelWithdrawDetailResult.class);
  }

  @Override
  public AccountCancelWithdrawDetailResult queryAccountCancelWithdrawByApplymentId(String applymentId)
    throws WxPayException {
    validateRequiredId(applymentId, "applymentId", 32);
    String url = String.format("%s/v3/ecommerce/account/apply-cancel-withdraw/applyment-id/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(applymentId));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, AccountCancelWithdrawDetailResult.class);
  }

  @Override
  public RiskWithdrawApplyResult applyRiskWithdraw(RiskWithdrawApplyRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getSubMchid(), request.getOutAccountType(),
      request.getOutRequestNo(), request.getPayeeType())
      || request.getAmount() == null || request.getAmount() <= 0
      || request.getPayeeInfo() == null
      || StringUtils.isBlank(request.getPayeeInfo().getAccountType())
      || request.getPayeeInfo().getBankAccountInfo() == null
      || StringUtils.isAnyBlank(request.getPayeeInfo().getBankAccountInfo().getAccountName(),
      request.getPayeeInfo().getBankAccountInfo().getAccountBank(),
      request.getPayeeInfo().getBankAccountInfo().getAccountNumber())) {
      throw new WxPayException("已注销商户可用余额提现必填参数不能为空且提现金额须大于0");
    }
    validateMaxLength(request.getSubMchid(), "subMchid", 32);
    validateMaxLength(request.getOutRequestNo(), "outRequestNo", 32);
    validateMaxLength(request.getPayeeMchid(), "payeeMchid", 32);
    validateMaxLength(request.getRemark(), "remark", 1024);
    if (request.getAdditionalMaterials() != null && request.getAdditionalMaterials().getAdditionalMedia() != null
      && request.getAdditionalMaterials().getAdditionalMedia().size() > 10) {
      throw new WxPayException("补充材料最多上传10张");
    }
    RiskWithdrawApplyRequest payload = GSON.fromJson(GSON.toJsonTree(request), RiskWithdrawApplyRequest.class);
    encryptSensitiveFields(payload);
    String url = this.payService.getPayBaseUrl() + "/v3/mch_operate/risk/withdrawl-apply";
    String response = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(response, RiskWithdrawApplyResult.class);
  }

  @Override
  public RiskWithdrawQueryResult queryRiskWithdrawByOutRequestNo(String outRequestNo) throws WxPayException {
    validateRequiredId(outRequestNo, "outRequestNo", 32);
    String url = String.format("%s/v3/mch_operate/risk/withdrawl-apply/out-request-no/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outRequestNo));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, RiskWithdrawQueryResult.class);
  }

  @Override
  public RiskWithdrawQueryResult queryRiskWithdrawByApplymentId(String applymentId) throws WxPayException {
    validateRequiredId(applymentId, "applymentId", 32);
    String url = String.format("%s/v3/mch_operate/risk/withdrawl-apply/applyment-id/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(applymentId));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, RiskWithdrawQueryResult.class);
  }

  @Override
  public SubjectSubMerchantQueryResult querySubjectSubMerchants(SubjectSubMerchantQueryRequest request)
    throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getOrganizationType(), request.getCertNumber())) {
      throw new WxPayException("查询主体下特约商户的主体类型与证件号码不能为空");
    }
    if (request.getLimit() != null && (request.getLimit() <= 0 || request.getLimit() > 200)) {
      throw new WxPayException("分页大小 limit 必须在 1~200 之间");
    }
    if (request.getOffset() != null && request.getOffset() < 0) {
      throw new WxPayException("分页偏移 offset 不能小于0");
    }
    SubjectSubMerchantQueryRequest payload = GSON.fromJson(
      GSON.toJsonTree(request), SubjectSubMerchantQueryRequest.class);
    encryptSensitiveFields(payload);
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/ecommerce/subject-sub-merchants?organization_type=")
      .append(encodePathSegment(payload.getOrganizationType()))
      .append("&cert_number=")
      .append(encodePathSegment(payload.getCertNumber()));
    if (payload.getLimit() != null) {
      url.append("&limit=").append(payload.getLimit());
    }
    if (payload.getOffset() != null) {
      url.append("&offset=").append(payload.getOffset());
    }
    String response = this.payService.getV3WithWechatPaySerial(url.toString());
    return GSON.fromJson(response, SubjectSubMerchantQueryResult.class);
  }

  private void encryptSensitiveFields(Object payload) throws WxPayException {
    Verifier verifier = this.payService.getConfig().getVerifier();
    X509Certificate certificate = verifier == null ? null : verifier.getValidCertificate();
    if (certificate == null) {
      throw new WxPayException("未配置微信支付公钥或平台证书，无法加密敏感字段");
    }
    RsaCryptoUtil.encryptFields(payload, certificate);
  }

  private static void validateRequiredId(String value, String name, int maxLen) throws WxPayException {
    if (StringUtils.isBlank(value) || value.length() > maxLen || ".".equals(value) || "..".equals(value) || value.contains("/")) {
      throw new WxPayException(name + "不能为空且长度不能超过" + maxLen);
    }
  }

  private static void validateMaxLength(String value, String name, int maxLen) throws WxPayException {
    if (StringUtils.isNotBlank(value) && value.length() > maxLen) {
      throw new WxPayException(name + "长度不能超过" + maxLen);
    }
  }

  private static String encodePathSegment(String value) {
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * 对象拼接到url
   *
   * @param o 转换对象
   * @return 拼接好的string
   */
  private String parseURLPair(Object o) {
    if (o == null) {
      return "";
    }
    Map<Object, Object> map = getObjectToMap(o);
    if (map == null || map.isEmpty()) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (Map.Entry<Object, Object> e : map.entrySet()) {
      Object val = e.getValue();
      if (!"class".equals(e.getKey()) && val != null) {
        String strVal = String.valueOf(val);
        if (StringUtils.isNotBlank(strVal)) {
          sb.append(CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, String.valueOf(e.getKey())))
            .append("=").append(SensitiveRequestUtils.encodeQueryValue(strVal)).append("&");
        }
      }
    }
    if (sb.length() == 0) {
      return "";
    }
    return sb.deleteCharAt(sb.length() - 1).toString();
  }

  public static Map<Object, Object> getObjectToMap(Object obj) {
    try {
      Map<Object, Object> result = new LinkedHashMap<>();
      final Class<?> beanClass = obj.getClass();
      final BeanInfo beanInfo = Introspector.getBeanInfo(beanClass);
      final PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
      if (propertyDescriptors != null) {
        for (final PropertyDescriptor propertyDescriptor : propertyDescriptors) {
          if (propertyDescriptor != null) {
            final String name = propertyDescriptor.getName();
            final Method readMethod = propertyDescriptor.getReadMethod();
            if (readMethod != null) {
              result.put(name, readMethod.invoke(obj));
            }
          }
        }
      }
      return result;
    } catch (IllegalAccessException | IntrospectionException | InvocationTargetException ignored) {
      return null;
    }
  }

}
