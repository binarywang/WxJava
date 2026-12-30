package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationListResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationSubmitRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationSubmitResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationWithdrawResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingEntrySyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingEntrySyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExitSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExitSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExtPaymentSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExtPaymentSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingFeeQueryRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingFeeQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingLotInfo;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingLotQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingPaymentSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingPaymentSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingQueryTransInfoNotifyResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.ParkingReminderService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 微信支付停车缴费提醒服务 API 实现.
 */
@RequiredArgsConstructor
public class ParkingReminderServiceImpl implements ParkingReminderService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public ParkingApplicationSubmitResult submitApplication(ParkingApplicationSubmitRequest request)
    throws WxPayException {
    if (request == null || request.getParkingLot() == null) {
      throw new WxPayException("提交停车场进件申请参数不能为空");
    }
    ParkingLotInfo lot = request.getParkingLot();
    if (StringUtils.isAnyBlank(lot.getParkingLotName(), lot.getOutParkingLotId(),
      lot.getParkingLotAddress(), lot.getLongitude(), lot.getLatitude(),
      lot.getParkingLotType(), lot.getPhoneNumber(), lot.getPaymentPath())) {
      throw new WxPayException("停车场名称、商户停车场ID、地址、经纬度、类型、客服电话及支付路径不能为空");
    }
    validateMaxLength(lot.getOutParkingLotId(), "outParkingLotId", 64);
    if (lot.getNotificationTextList() != null && lot.getNotificationTextList().size() > 6) {
      throw new WxPayException("停车场优惠文案列表最多6条");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/parking/reminders/application";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ParkingApplicationSubmitResult.class);
  }

  @Override
  public ParkingApplicationQueryResult queryApplication(String parkingLotAuditNo, String outParkingLotId)
    throws WxPayException {
    validateRequiredId(parkingLotAuditNo, "parkingLotAuditNo", 64);
    validateRequiredId(outParkingLotId, "outParkingLotId", 64);
    String url = String.format(
      "%s/v3/parking/reminders/application/query?parking_lot_audit_no=%s&out_parking_lot_id=%s",
      this.payService.getPayBaseUrl(), encode(parkingLotAuditNo), encode(outParkingLotId));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, ParkingApplicationQueryResult.class);
  }

  @Override
  public ParkingApplicationListResult listApplications(String outParkingLotId, Long offset, Long limit)
    throws WxPayException {
    validateRequiredId(outParkingLotId, "outParkingLotId", 64);
    if (offset != null && offset < 0) {
      throw new WxPayException("offset不能小于0");
    }
    if (limit != null && limit <= 0) {
      throw new WxPayException("limit必须大于0");
    }
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/parking/reminders/applications?out_parking_lot_id=")
      .append(encode(outParkingLotId));
    if (offset != null) {
      url.append("&offset=").append(offset);
    }
    if (limit != null) {
      url.append("&limit=").append(limit);
    }
    String response = this.payService.getV3(url.toString());
    return GSON.fromJson(response, ParkingApplicationListResult.class);
  }

  @Override
  public ParkingApplicationWithdrawResult withdrawApplication(String parkingLotAuditNo, String outParkingLotId)
    throws WxPayException {
    validateRequiredId(parkingLotAuditNo, "parkingLotAuditNo", 64);
    validateRequiredId(outParkingLotId, "outParkingLotId", 64);
    JsonObject body = new JsonObject();
    body.addProperty("parking_lot_audit_no", parkingLotAuditNo);
    body.addProperty("out_parking_lot_id", outParkingLotId);
    String url = this.payService.getPayBaseUrl() + "/v3/parking/reminders/application/withdraw";
    String response = this.payService.postV3(url, body.toString());
    return GSON.fromJson(response, ParkingApplicationWithdrawResult.class);
  }

  @Override
  public ParkingEntrySyncResult syncEntry(ParkingEntrySyncRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getOutSerialNumber(), request.getParkingId(),
      request.getPlateNumber(), request.getPlateColor(), request.getCarType(), request.getVehicleType())
      || request.getEnterTimestamp() == null) {
      throw new WxPayException("同步车辆入场通知必填参数不能为空");
    }
    validateMaxLength(request.getOutSerialNumber(), "outSerialNumber", 64);
    validateMaxLength(request.getParkingId(), "parkingId", 64);
    validateMaxLength(request.getPlateNumber(), "plateNumber", 16);
    if (request.getDiscountTemplateId() != null && request.getDiscountTemplateId().size() > 3) {
      throw new WxPayException("优惠信息模板ID单次最多传3个");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/parking/reminders/entry";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ParkingEntrySyncResult.class);
  }

  @Override
  public ParkingExitSyncResult syncExit(ParkingExitSyncRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getOutSerialNumber(), request.getPlateNumber(),
      request.getPlateColor(), request.getParkingId()) || request.getExitTimestamp() == null) {
      throw new WxPayException("同步车辆离场通知必填参数不能为空");
    }
    validateMaxLength(request.getOutSerialNumber(), "outSerialNumber", 64);
    validateMaxLength(request.getPlateNumber(), "plateNumber", 16);
    validateMaxLength(request.getParkingId(), "parkingId", 64);
    validateMaxLength(request.getOutTradeNo(), "outTradeNo", 64);
    validateMaxLength(request.getWxTradeNo(), "wxTradeNo", 64);
    validateMaxLength(request.getOpenid(), "openid", 128);
    validateMaxLength(request.getToken(), "token", 256);
    String url = this.payService.getPayBaseUrl() + "/v3/parking/reminders/exit";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ParkingExitSyncResult.class);
  }

  @Override
  public ParkingPaymentSyncResult syncPayment(ParkingPaymentSyncRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getOutSerialNumber(), request.getPlateNumber(),
      request.getParkingId(), request.getParkingState(), request.getPayType())
      || request.getTotalAmount() == null || request.getPaidAmount() == null) {
      throw new WxPayException("同步支付结果通知必填参数不能为空");
    }
    if (StringUtils.isAllBlank(request.getOutTradeNo(), request.getWxTradeNo())) {
      throw new WxPayException("outTradeNo 与 wxTradeNo 至少填写一个");
    }
    validateMaxLength(request.getOutSerialNumber(), "outSerialNumber", 64);
    validateMaxLength(request.getPlateNumber(), "plateNumber", 16);
    validateMaxLength(request.getParkingId(), "parkingId", 64);
    validateMaxLength(request.getSubMchid(), "subMchid", 32);
    validateMaxLength(request.getOutTradeNo(), "outTradeNo", 64);
    validateMaxLength(request.getWxTradeNo(), "wxTradeNo", 64);
    validateMaxLength(request.getOpenid(), "openid", 128);
    validateMaxLength(request.getToken(), "token", 256);
    String url = this.payService.getPayBaseUrl() + "/v3/parking/reminders/payment";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ParkingPaymentSyncResult.class);
  }

  @Override
  public ParkingExtPaymentSyncResult syncExtPayment(ParkingExtPaymentSyncRequest request) throws WxPayException {
    if (request == null || StringUtils.isBlank(request.getOutTradeNo())
      || request.getFeeItems() == null || request.getFeeItems().isEmpty()
      || request.getPayTime() == null) {
      throw new WxPayException("同步外部支付结果通知必填参数不能为空");
    }
    for (ParkingExtPaymentSyncRequest.FeeItem item : request.getFeeItems()) {
      if (item == null || StringUtils.isBlank(item.getFeeType()) || item.getAmount() == null) {
        throw new WxPayException("费用明细的费用类型与金额不能为空");
      }
    }
    validateMaxLength(request.getOutTradeNo(), "outTradeNo", 64);
    validateMaxLength(request.getWxParkingLotId(), "wxParkingLotId", 64);
    validateMaxLength(request.getWxTradeNo(), "wxTradeNo", 64);
    String url = this.payService.getPayBaseUrl() + "/v3/parking/reminders/ext-payment";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ParkingExtPaymentSyncResult.class);
  }

  @Override
  public ParkingLotQueryResult queryParkingLot(String outParkingLotId, String wxParkingLotId)
    throws WxPayException {
    if (StringUtils.isAllBlank(outParkingLotId, wxParkingLotId)) {
      throw new WxPayException("outParkingLotId 与 wxParkingLotId 至少传入一个");
    }
    validateMaxLength(outParkingLotId, "outParkingLotId", 64);
    validateMaxLength(wxParkingLotId, "wxParkingLotId", 64);
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/parking/reminders/parking-lot?");
    boolean hasParam = false;
    if (StringUtils.isNotBlank(outParkingLotId)) {
      url.append("out_parking_lot_id=").append(encode(outParkingLotId));
      hasParam = true;
    }
    if (StringUtils.isNotBlank(wxParkingLotId)) {
      if (hasParam) {
        url.append("&");
      }
      url.append("wx_parking_lot_id=").append(encode(wxParkingLotId));
    }
    String response = this.payService.getV3(url.toString());
    return GSON.fromJson(response, ParkingLotQueryResult.class);
  }

  @Override
  public ParkingFeeQueryResult queryParkingFee(ParkingFeeQueryRequest request) throws WxPayException {
    if (request == null || StringUtils.isBlank(request.getOutSerialNumber())) {
      throw new WxPayException("查询停车费用商户停车单号不能为空");
    }
    validateMaxLength(request.getOutSerialNumber(), "outSerialNumber", 64);
    validateMaxLength(request.getPlateNumber(), "plateNumber", 16);
    validateMaxLength(request.getOutParkingId(), "outParkingId", 64);
    String url = this.payService.getPayBaseUrl() + "/v3/parking/reminders/parking-fee";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ParkingFeeQueryResult.class);
  }

  @Override
  public ParkingQueryTransInfoNotifyResult parseQueryTransInfoNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header,
      ParkingQueryTransInfoNotifyResult.class, ParkingQueryTransInfoNotifyResult.DecryptNotifyResult.class);
  }

  protected static void validateRequiredId(String value, String name, int maxLen) throws WxPayException {
    if (StringUtils.isBlank(value) || value.length() > maxLen || ".".equals(value) || "..".equals(value)) {
      throw new WxPayException(name + "不能为空且长度不能超过" + maxLen);
    }
  }

  protected static void validateMaxLength(String value, String name, int maxLen) throws WxPayException {
    if (StringUtils.isNotBlank(value) && value.length() > maxLen) {
      throw new WxPayException(name + "长度不能超过" + maxLen);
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
