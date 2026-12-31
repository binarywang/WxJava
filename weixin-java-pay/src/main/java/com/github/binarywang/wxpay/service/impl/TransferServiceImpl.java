package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.transfer.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.TransferService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import java.security.cert.X509Certificate;
import java.util.List;

/**
 * 商家转账到零钱
 *
 * @author zhongjun
 * created on  2022/6/17
 **/
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public TransferBatchesResult transferBatches(TransferBatchesRequest request) throws WxPayException {
    String url = String.format("%s/v3/transfer/batches", this.payService.getPayBaseUrl());
    List<TransferBatchesRequest.TransferDetail> transferDetailList = request.getTransferDetailList();
    X509Certificate validCertificate = this.payService.getConfig().getVerifier().getValidCertificate();
    for (TransferBatchesRequest.TransferDetail detail : transferDetailList) {
      RsaCryptoUtil.encryptFields(detail, validCertificate);
    }
    String result = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(request));
    return GSON.fromJson(result, TransferBatchesResult.class);
  }

  @Override
  public TransferNotifyResult parseTransferNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header, TransferNotifyResult.class, TransferNotifyResult.DecryptNotifyResult.class);
  }

  @Override
  public QueryTransferBatchesResult transferBatchesBatchId(QueryTransferBatchesRequest request) throws WxPayException {
    String url;
    if (request.getNeedQueryDetail()) {
      url = String.format("%s/v3/transfer/batches/batch-id/%s?need_query_detail=true&offset=%s&limit=%s&detail_status=%s",
        this.payService.getPayBaseUrl(), request.getBatchId(), request.getOffset(), request.getLimit(), request.getDetailStatus());
    } else {
      url = String.format("%s/v3/transfer/batches/batch-id/%s?need_query_detail=false",
        this.payService.getPayBaseUrl(), request.getBatchId());
    }
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, QueryTransferBatchesResult.class);
  }

  @Override
  public TransferBatchDetailResult transferBatchesBatchIdDetail(String batchId, String detailId) throws WxPayException {
    String url = String.format("%s/v3/transfer/batches/batch-id/%s/details/detail-id/%s", this.payService.getPayBaseUrl(), batchId, detailId);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, TransferBatchDetailResult.class);
  }

  @Override
  public QueryTransferBatchesResult transferBatchesOutBatchNo(QueryTransferBatchesRequest request) throws WxPayException {
    String url;
    if (request.getNeedQueryDetail()) {
      url = String.format("%s/v3/transfer/batches/out-batch-no/%s?need_query_detail=true&offset=%s&limit=%s&detail_status=%s",
        this.payService.getPayBaseUrl(), request.getOutBatchNo(), request.getOffset(), request.getLimit(), request.getDetailStatus());
    } else {
      url = String.format("%s/v3/transfer/batches/out-batch-no/%s?need_query_detail=false",
        this.payService.getPayBaseUrl(), request.getOutBatchNo());
    }
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, QueryTransferBatchesResult.class);
  }

  @Override
  public TransferBatchDetailResult transferBatchesOutBatchNoDetail(String outBatchNo, String outDetailNo) throws WxPayException {
    String url = String.format("%s/v3/transfer/batches/out-batch-no/%s/details/out-detail-no/%s", this.payService.getPayBaseUrl(), outBatchNo, outDetailNo);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, TransferBatchDetailResult.class);
  }

  @Override
  public TransferBillsResult transferBills(TransferBillsRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("发起转账请求参数不能为空");
    }
    String url = String.format("%s/v3/fund-app/mch-transfer/transfer-bills", this.payService.getPayBaseUrl());
    TransferBillsRequest payload = GSON.fromJson(GSON.toJsonTree(request), TransferBillsRequest.class);
    if (StringUtils.isNotBlank(payload.getUserName())) {
      RsaCryptoUtil.encryptFields(payload, requireValidCertificate());
    }
    String result = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, TransferBillsResult.class);
  }

  @Override
  public PreTransferWithAuthorizationResult transferBillsWithAuthorization(PreTransferWithAuthorizationRequest request) throws WxPayException {
    this.checkTransferBillsWithAuthorizationRequest(request);
    String url = String.format("%s/v3/fund-app/mch-transfer/transfer-bills/pre-transfer-with-authorization",
      this.payService.getPayBaseUrl());
    PreTransferWithAuthorizationRequest payload = GSON.fromJson(
      GSON.toJsonTree(request), PreTransferWithAuthorizationRequest.class);
    if (StringUtils.isNotBlank(payload.getUserName())) {
      RsaCryptoUtil.encryptFields(payload, requireValidCertificate());
    }
    String result = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, PreTransferWithAuthorizationResult.class);
  }

  @Override
  public TransferBillsAfterAuthorizationResult transferBillsAfterAuthorization(
    TransferBillsAfterAuthorizationRequest request) throws WxPayException {
    this.checkTransferBillsAfterAuthorizationRequest(request);
    String url = String.format("%s/v3/fund-app/mch-transfer/transfer-bills/transfer",
      this.payService.getPayBaseUrl());
    TransferBillsAfterAuthorizationRequest payload = GSON.fromJson(
      GSON.toJsonTree(request), TransferBillsAfterAuthorizationRequest.class);
    if (StringUtils.isNotBlank(payload.getUserName())) {
      RsaCryptoUtil.encryptFields(payload, requireValidCertificate());
    }
    String result = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, TransferBillsAfterAuthorizationResult.class);
  }

  private void checkTransferBillsWithAuthorizationRequest(PreTransferWithAuthorizationRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("发起转账并完成免确认收款授权请求参数不能为空");
    }

    PreTransferWithAuthorizationRequest.AuthorizationInfo authorizationInfo = request.getAuthorizationInfo();
    if (authorizationInfo == null) {
      throw new WxPayException("免确认收款授权信息authorizationInfo不能为空");
    }

    if (StringUtils.isAnyBlank(authorizationInfo.getUserDisplayName(),
      authorizationInfo.getOutAuthorizationNo(), authorizationInfo.getAuthorizationNotifyUrl())) {
      throw new WxPayException("免确认收款授权信息中的userDisplayName、outAuthorizationNo、authorizationNotifyUrl不能为空");
    }
  }

  private void checkTransferBillsAfterAuthorizationRequest(TransferBillsAfterAuthorizationRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("用户授权后转账请求参数不能为空");
    }

    if (StringUtils.isBlank(request.getAuthorizationId()) && StringUtils.isBlank(request.getOutAuthorizationNo())) {
      throw new WxPayException("用户授权后转账authorizationId和outAuthorizationNo不能同时为空");
    }
  }

  @Override
  public TransferBillsCancelResult transformBillsCancel(String outBillNo) throws WxPayException {
    validatePathSegment(outBillNo, "商户单号outBillNo");
    String url = String.format("%s/v3/fund-app/mch-transfer/transfer-bills/out-bill-no/%s/cancel",
      this.payService.getPayBaseUrl(), encodePathSegment(outBillNo));
    String result = this.payService.postV3(url, "");

    return GSON.fromJson(result, TransferBillsCancelResult.class);
  }

  @Override
  public TransferBillsGetResult getBillsByOutBillNo(String outBillNo) throws WxPayException {
    validatePathSegment(outBillNo, "商户单号outBillNo");
    String url = String.format("%s/v3/fund-app/mch-transfer/transfer-bills/out-bill-no/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outBillNo));
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, TransferBillsGetResult.class);
  }

  @Override
  public TransferBillsGetResult getBillsByTransferBillNo(String transferBillNo) throws WxPayException {
    validatePathSegment(transferBillNo, "微信转账单号transferBillNo");
    String url = String.format("%s/v3/fund-app/mch-transfer/transfer-bills/transfer-bill-no/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(transferBillNo));
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, TransferBillsGetResult.class);
  }

  @Override
  public TransferBillsNotifyResult parseTransferBillsNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header, TransferBillsNotifyResult.class, TransferBillsNotifyResult.DecryptNotifyResult.class);
  }

  // ===================== 用户授权免确认模式相关接口实现 =====================

  @Override
  public UserConfirmAuthorizationResult userConfirmAuthorization(UserConfirmAuthorizationRequest request) throws WxPayException {
    String url = String.format("%s/v3/fund-app/mch-transfer/user-confirm-authorization", this.payService.getPayBaseUrl());
    String result = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(result, UserConfirmAuthorizationResult.class);
  }

  @Override
  public UserConfirmAuthorizationResult getUserConfirmAuthorizationByOutAuthorizationNo(String outAuthorizationNo,
                                                                                       Boolean isDisplayAuthorization)
    throws WxPayException {
    validatePathSegment(outAuthorizationNo, "商户侧授权单号outAuthorizationNo");

    StringBuilder url = new StringBuilder();
    url.append(this.payService.getPayBaseUrl())
      .append("/v3/fund-app/mch-transfer/user-confirm-authorization/out-authorization-no/")
      .append(encodePathSegment(outAuthorizationNo));
    if (isDisplayAuthorization != null) {
      url.append("?is_display_authorization=").append(isDisplayAuthorization);
    }
    String result = this.payService.getV3(url.toString());
    return GSON.fromJson(result, UserConfirmAuthorizationResult.class);
  }

  @Override
  public UserConfirmAuthorizationResult closeUserConfirmAuthorization(String outAuthorizationNo) throws WxPayException {
    validatePathSegment(outAuthorizationNo, "商户侧授权单号outAuthorizationNo");

    String url = String.format("%s/v3/fund-app/mch-transfer/user-confirm-authorization/out-authorization-no/%s/close",
      this.payService.getPayBaseUrl(), encodePathSegment(outAuthorizationNo));
    String result = this.payService.postV3(url, "");
    return GSON.fromJson(result, UserConfirmAuthorizationResult.class);
  }

  @Override
  public UserAuthorizationNotifyResult parseUserAuthorizationNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header, UserAuthorizationNotifyResult.class,
      UserAuthorizationNotifyResult.DecryptNotifyResult.class);
  }

  @Override
  public UserAuthorizationStatusResult getUserAuthorizationStatus(String openid, String transferSceneId) throws WxPayException {
    validatePathSegment(openid, "用户标识openid");
    StringBuilder url = new StringBuilder();
    url.append(this.payService.getPayBaseUrl())
      .append("/v3/fund-app/mch-transfer/authorization/openid/")
      .append(encodePathSegment(openid));
    if (StringUtils.isNotBlank(transferSceneId)) {
      url.append("?transfer_scene_id=").append(SensitiveRequestUtils.encodeQueryValue(transferSceneId));
    }
    String result = this.payService.getV3(url.toString());
    return GSON.fromJson(result, UserAuthorizationStatusResult.class);
  }

  @Override
  public ReservationTransferBatchResult reservationTransferBatch(ReservationTransferBatchRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("批量预约商家转账请求参数不能为空");
    }
    String url = String.format("%s/v3/fund-app/mch-transfer/reservation/transfer-batches", this.payService.getPayBaseUrl());
    ReservationTransferBatchRequest payload = GSON.fromJson(GSON.toJsonTree(request), ReservationTransferBatchRequest.class);
    List<ReservationTransferBatchRequest.TransferDetail> transferDetailList = payload.getTransferDetailList();
    if (transferDetailList != null && !transferDetailList.isEmpty()) {
      X509Certificate validCertificate = null;
      for (ReservationTransferBatchRequest.TransferDetail detail : transferDetailList) {
        if (StringUtils.isNotBlank(detail.getUserName())) {
          if (validCertificate == null) {
            validCertificate = requireValidCertificate();
          }
          RsaCryptoUtil.encryptFields(detail, validCertificate);
        }
      }
    }
    String result = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    return GSON.fromJson(result, ReservationTransferBatchResult.class);
  }

  @Override
  public ReservationTransferBatchGetResult getReservationTransferBatchByOutBatchNo(String outBatchNo, Boolean needQueryDetail,
                                                                                   Integer offset, Integer limit, String detailState) throws WxPayException {
    validatePathSegment(outBatchNo, "商家预约批次单号outBatchNo");
    String url = buildReservationBatchQueryUrl("out-batch-no", outBatchNo, needQueryDetail, offset, limit, detailState);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, ReservationTransferBatchGetResult.class);
  }

  @Override
  public ReservationTransferBatchGetResult getReservationTransferBatchByReservationBatchNo(String reservationBatchNo, Boolean needQueryDetail,
                                                                                           Integer offset, Integer limit, String detailState) throws WxPayException {
    validatePathSegment(reservationBatchNo, "微信预约批次单号reservationBatchNo");
    String url = buildReservationBatchQueryUrl("reservation-batch-no", reservationBatchNo, needQueryDetail, offset, limit, detailState);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, ReservationTransferBatchGetResult.class);
  }

  private String buildReservationBatchQueryUrl(String batchNoType, String batchNo, Boolean needQueryDetail,
                                               Integer offset, Integer limit, String detailState) {
    StringBuilder url = new StringBuilder();
    url.append(this.payService.getPayBaseUrl())
      .append("/v3/fund-app/mch-transfer/reservation/transfer-batches/")
      .append(batchNoType).append("/").append(encodePathSegment(batchNo));

    boolean hasParams = false;
    if (needQueryDetail != null) {
      url.append("?need_query_detail=").append(needQueryDetail);
      hasParams = true;
    }
    if (offset != null) {
      url.append(hasParams ? "&" : "?").append("offset=").append(offset);
      hasParams = true;
    }
    if (limit != null) {
      url.append(hasParams ? "&" : "?").append("limit=").append(limit);
      hasParams = true;
    }
    if (StringUtils.isNotBlank(detailState)) {
      url.append(hasParams ? "&" : "?").append("detail_state=").append(SensitiveRequestUtils.encodeQueryValue(detailState));
    }
    return url.toString();
  }

  @Override
  public ReservationTransferNotifyResult parseReservationTransferNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header, ReservationTransferNotifyResult.class,
      ReservationTransferNotifyResult.DecryptNotifyResult.class);
  }

  @Override
  public void closeReservationTransferBatch(String outBatchNo) throws WxPayException {
    validatePathSegment(outBatchNo, "商家预约批次单号outBatchNo");
    String url = String.format("%s/v3/fund-app/mch-transfer/reservation/transfer-batches/out-batch-no/%s/close",
      this.payService.getPayBaseUrl(), encodePathSegment(outBatchNo));
    this.payService.postV3(url, "");
  }

  private X509Certificate requireValidCertificate() throws WxPayException {
    Verifier verifier = this.payService.getConfig().getVerifier();
    X509Certificate certificate = verifier == null ? null : verifier.getValidCertificate();
    if (certificate == null) {
      throw new WxPayException("未配置微信支付公钥或平台证书，无法加密敏感字段");
    }
    return certificate;
  }

  private static void validatePathSegment(String value, String fieldName) throws WxPayException {
    if (StringUtils.isBlank(value) || ".".equals(value) || "..".equals(value) || value.contains("/")) {
      throw new WxPayException(fieldName + "不能为空或包含非法路径字符");
    }
  }

  private static String encodePathSegment(String value) {
    return SensitiveRequestUtils.encodeQueryValue(value).replace("+", "%20");
  }
}
