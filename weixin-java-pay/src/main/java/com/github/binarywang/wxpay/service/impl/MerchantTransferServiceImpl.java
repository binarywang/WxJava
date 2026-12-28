package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.merchanttransfer.*;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferBatchGetResult;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferBatchRequest;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferBatchResult;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferNotifyResult;
import com.github.binarywang.wxpay.bean.transfer.UserAuthorizationStatusResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MerchantTransferService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * @author glz
 * created on  2022/6/11
 */
@Slf4j
@RequiredArgsConstructor
public class MerchantTransferServiceImpl implements MerchantTransferService {
  private static final Gson GSON = (new GsonBuilder()).create();

  private final WxPayService wxPayService;


  @Override
  public TransferCreateResult createTransfer(TransferCreateRequest request) throws WxPayException {
    if (StringUtils.isEmpty(request.getAppid())) {
      request.setAppid(this.wxPayService.getConfig().getAppId());
    }

    String url = String.format("%s/v3/transfer/batches", this.wxPayService.getPayBaseUrl());
    RsaCryptoUtil.encryptFields(request, this.wxPayService.getConfig().getVerifier().getValidCertificate());

    String response = wxPayService.postV3WithWechatpaySerial(url, GSON.toJson(request));
    return GSON.fromJson(response, TransferCreateResult.class);
  }

  @Override
  public BatchesQueryResult queryWxBatches(WxBatchesQueryRequest request) throws WxPayException {
    String url = String.format("%s/v3/transfer/batches/batch-id/%s?need_query_detail=%b",
      this.wxPayService.getPayBaseUrl(), request.getBatchId(), request.getNeedQueryDetail());

    if (request.getOffset() != null) {
      url = String.format("%s&offset=%d", url, request.getOffset());
    }
    if (request.getLimit() != null) {
      url = String.format("%s&limit=%d", url, request.getLimit());
    }
    if (request.getDetailStatus() != null && !request.getDetailStatus().isEmpty()) {
      url = String.format("%s&detail_status=%s", url, request.getDetailStatus());
    }

    String response = wxPayService.getV3(url);
    return GSON.fromJson(response, BatchesQueryResult.class);
  }

  @Override
  public DetailsQueryResult queryWxDetails(WxDetailsQueryRequest request) throws WxPayException {
    String url = String.format("%s/v3/transfer/batches/batch-id/%s/details/detail-id/%s",
      this.wxPayService.getPayBaseUrl(), request.getBatchId(), request.getDetailId());
    String response = wxPayService.getV3(url);
    return GSON.fromJson(response, DetailsQueryResult.class);
  }

  @Override
  public BatchesQueryResult queryMerchantBatches(MerchantBatchesQueryRequest request) throws WxPayException {
    String url = String.format("%s/v3/transfer/batches/out-batch-no/%s?need_query_detail=%b",
      this.wxPayService.getPayBaseUrl(), request.getOutBatchNo(), request.getNeedQueryDetail());

    if (request.getOffset() != null) {
      url = String.format("%s&offset=%d", url, request.getOffset());
    }
    if (request.getLimit() != null) {
      url = String.format("%s&limit=%d", url, request.getLimit());
    }
    if (request.getDetailStatus() != null && !request.getDetailStatus().isEmpty()) {
      url = String.format("%s&detail_status=%s", url, request.getDetailStatus());
    }

    String response = wxPayService.getV3(url);
    return GSON.fromJson(response, BatchesQueryResult.class);
  }

  @Override
  public DetailsQueryResult queryMerchantDetails(MerchantDetailsQueryRequest request) throws WxPayException {
    String url = String.format("%s/v3/transfer/batches/out-batch-no/%s/details/out-detail-no/%s",
      this.wxPayService.getPayBaseUrl(), request.getOutBatchNo(), request.getOutDetailNo());
    String response = wxPayService.getV3(url);
    return GSON.fromJson(response, DetailsQueryResult.class);
  }

  @Override
  public ElectronicBillResult applyElectronicBill(ElectronicBillApplyRequest request) throws WxPayException {
    checkBillNo(request == null ? null : request.getOutBatchNo(), 32);
    String url = String.format("%s/v3/fund-app/mch-transfer/elecsign/out-bill-no", this.wxPayService.getPayBaseUrl());
    String response = wxPayService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ElectronicBillResult.class);
  }

  @Override
  public ElectronicBillResult queryElectronicBill(String outBillNo) throws WxPayException {
    checkBillNo(outBillNo, 32);
    String url = String.format("%s/v3/fund-app/mch-transfer/elecsign/out-bill-no/%s",
      this.wxPayService.getPayBaseUrl(), encodeBillNo(outBillNo));
    String response = wxPayService.getV3(url);
    return GSON.fromJson(response, ElectronicBillResult.class);
  }

  @Override
  public DetailElectronicBillResult applyDetailElectronicBill(DetailElectronicBillRequest request) throws WxPayException {
    String url = String.format("%s/v3/transfer-detail/electronic-receipts", this.wxPayService.getPayBaseUrl());
    String response = wxPayService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, DetailElectronicBillResult.class);
  }

  @Override
  public DetailElectronicBillResult queryDetailElectronicBill(DetailElectronicBillRequest request) throws WxPayException {
    String url = String.format("%s/v3/transfer-detail/electronic-receipts?accept_type=%s&out_detail_no=%s",
      this.wxPayService.getPayBaseUrl(), request.getAcceptType(), request.getOutDetailNo());

    if (StringUtils.isNotEmpty(request.getOutBatchNo())) {
      url = String.format("%s&out_batch_no=%s", url, request.getOutBatchNo());
    }

    String response = wxPayService.getV3(url);
    return GSON.fromJson(response, DetailElectronicBillResult.class);
  }

  @Override
  public UserAuthorizationStatusResult getUserAuthorizationStatus(String openid, String transferSceneId) throws WxPayException {
    return this.wxPayService.getTransferService().getUserAuthorizationStatus(openid, transferSceneId);
  }

  @Override
  public ReservationTransferBatchResult reservationTransferBatch(ReservationTransferBatchRequest request) throws WxPayException {
    return this.wxPayService.getTransferService().reservationTransferBatch(request);
  }

  @Override
  public ReservationTransferBatchGetResult getReservationTransferBatchByOutBatchNo(String outBatchNo, Boolean needQueryDetail,
                                                                                   Integer offset, Integer limit, String detailState) throws WxPayException {
    return this.wxPayService.getTransferService()
      .getReservationTransferBatchByOutBatchNo(outBatchNo, needQueryDetail, offset, limit, detailState);
  }

  @Override
  public ReservationTransferBatchGetResult getReservationTransferBatchByReservationBatchNo(String reservationBatchNo,
                                                                                           Boolean needQueryDetail,
                                                                                           Integer offset, Integer limit,
                                                                                           String detailState) throws WxPayException {
    return this.wxPayService.getTransferService()
      .getReservationTransferBatchByReservationBatchNo(reservationBatchNo, needQueryDetail, offset, limit, detailState);
  }

  @Override
  public ReservationTransferNotifyResult parseReservationTransferNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    return this.wxPayService.getTransferService().parseReservationTransferNotifyResult(notifyData, header);
  }

  @Override
  public void closeReservationTransferBatch(String outBatchNo) throws WxPayException {
    this.wxPayService.getTransferService().closeReservationTransferBatch(outBatchNo);
  }

  private void checkBillNo(String number, int maxLength) throws WxPayException {
    requireBillClient();
    if (StringUtils.isBlank(number) || number.length() > maxLength || ".".equals(number) || "..".equals(number)) {
      throw new WxPayException("转账单号无效");
    }
  }

  private void requireBillClient() {
    if (wxPayService instanceof WxPayServiceJoddHttpImpl) {
      throw new UnsupportedOperationException("Jodd 不支持微信支付 APIv3 电子回单");
    }
  }

  private String encodeBillNo(String number) {
    return SensitiveRequestUtils.encodeQueryValue(number).replace("+", "%20");
  }

  @Override
  public ElectronicBillResult applyElectronicBillByTransferBillNo(String transferBillNo) throws WxPayException {
    checkBillNo(transferBillNo, 64);
    String url = wxPayService.getPayBaseUrl() + "/v3/fund-app/mch-transfer/elecsign/transfer-bill-no";
    JsonObject body = new JsonObject();
    body.addProperty("transfer_bill_no", transferBillNo);
    return GSON.fromJson(wxPayService.postV3(url, body.toString()), ElectronicBillResult.class);
  }

  @Override
  public ElectronicBillResult queryElectronicBillByTransferBillNo(String transferBillNo) throws WxPayException {
    checkBillNo(transferBillNo, 64);
    String url = String.format("%s/v3/fund-app/mch-transfer/elecsign/transfer-bill-no/%s",
      wxPayService.getPayBaseUrl(), encodeBillNo(transferBillNo));
    return GSON.fromJson(wxPayService.getV3(url), ElectronicBillResult.class);
  }

  @Override
  public void downloadElectronicBill(ElectronicBillResult bill, File target) throws WxPayException, IOException {
    requireBillClient();
    ElectronicBillDownload.save(wxPayService, bill, target);
  }
}
