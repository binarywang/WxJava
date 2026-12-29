package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.VehicleParkingNotifyResult;
import com.github.binarywang.wxpay.bean.notify.VehicleTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.parking.ParkingCreateRequest;
import com.github.binarywang.wxpay.bean.parking.ParkingCreateResult;
import com.github.binarywang.wxpay.bean.parking.ParkingTransactionRequest;
import com.github.binarywang.wxpay.bean.parking.ParkingTransactionResult;
import com.github.binarywang.wxpay.bean.parking.PlateServiceQueryRequest;
import com.github.binarywang.wxpay.bean.parking.PlateServiceResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.VehicleParkingService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 微信支付分停车服务 API 实现.
 */
@RequiredArgsConstructor
public class VehicleParkingServiceImpl implements VehicleParkingService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public ParkingCreateResult createParking(ParkingCreateRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getOutParkingNo(), request.getPlateNumber(),
      request.getPlateColor(), request.getNotifyUrl(), request.getStartTime(), request.getParkingName())
      || request.getFreeDuration() == null || request.getFreeDuration() < 0) {
      throw new WxPayException("创建停车入场必填参数不能为空且免费时长不能为负数");
    }
    validatePlateColor(request.getPlateColor());
    if (!request.getNotifyUrl().startsWith("https://")) {
      throw new WxPayException("创建停车入场回调通知URL仅支持HTTPS");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/vehicle/parking/parkings";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, ParkingCreateResult.class);
  }

  @Override
  public PlateServiceResult findPlateService(PlateServiceQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询车牌服务开通信息请求不能为空");
    }
    String appid = StringUtils.defaultIfBlank(request.getAppid(),
      this.payService.getConfig() == null ? null : this.payService.getConfig().getAppId());
    if (StringUtils.isAnyBlank(appid, request.getPlateNumber(), request.getOpenid(), request.getPlateColor())) {
      throw new WxPayException("查询车牌服务开通信息必填参数不能为空");
    }
    validatePlateColor(request.getPlateColor());
    String url = String.format("%s/v3/vehicle/parking/services/find?appid=%s&plate_number=%s&plate_color=%s&openid=%s",
      this.payService.getPayBaseUrl(),
      encodeQuery(appid),
      encodeQuery(request.getPlateNumber()),
      encodeQuery(request.getPlateColor()),
      encodeQuery(request.getOpenid()));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, PlateServiceResult.class);
  }

  @Override
  public ParkingTransactionResult createTransaction(ParkingTransactionRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("扣费受理请求不能为空");
    }
    String appid = StringUtils.defaultIfBlank(request.getAppid(),
      this.payService.getConfig() == null ? null : this.payService.getConfig().getAppId());
    if (StringUtils.isAnyBlank(appid, request.getDescription(), request.getOutTradeNo(),
      request.getTradeScene(), request.getNotifyUrl())
      || request.getAmount() == null || request.getAmount().getTotal() == null || request.getAmount().getTotal() < 0) {
      throw new WxPayException("扣费受理必填参数不能为空且订单金额不能为负数");
    }
    if (!request.getNotifyUrl().startsWith("https://")) {
      throw new WxPayException("扣费受理回调通知URL仅支持HTTPS");
    }
    if (request.getParkingInfo() != null) {
      ParkingTransactionRequest.ParkingInfo info = request.getParkingInfo();
      if (StringUtils.isAnyBlank(info.getParkingId(), info.getPlateNumber(), info.getPlateColor(),
        info.getStartTime(), info.getEndTime(), info.getParkingName(), info.getDeviceId())
        || info.getChargingDuration() == null || info.getChargingDuration() < 0) {
        throw new WxPayException("停车场景信息必填字段不能为空且计费时长不能为负数");
      }
      validatePlateColor(info.getPlateColor());
    } else if ("PARKING".equals(request.getTradeScene())) {
      throw new WxPayException("交易场景为 PARKING 时必须传入 parkingInfo");
    }

    // 避免修改调用方传入对象，当 appid 由配置回退补充时构造副本序列化
    ParkingTransactionRequest payload = request;
    if (StringUtils.isBlank(request.getAppid())) {
      payload = ParkingTransactionRequest.newBuilder()
        .appid(appid)
        .description(request.getDescription())
        .attach(request.getAttach())
        .outTradeNo(request.getOutTradeNo())
        .tradeScene(request.getTradeScene())
        .goodsTag(request.getGoodsTag())
        .notifyUrl(request.getNotifyUrl())
        .profitSharing(request.getProfitSharing())
        .amount(request.getAmount())
        .parkingInfo(request.getParkingInfo())
        .build();
    }
    String url = this.payService.getPayBaseUrl() + "/v3/vehicle/transactions/parking";
    String response = this.payService.postV3(url, GSON.toJson(payload));
    return GSON.fromJson(response, ParkingTransactionResult.class);
  }

  @Override
  public ParkingTransactionResult queryTransactionByOutTradeNo(String outTradeNo) throws WxPayException {
    if (StringUtils.isBlank(outTradeNo) || outTradeNo.length() > 32
      || ".".equals(outTradeNo) || "..".equals(outTradeNo)) {
      throw new WxPayException("outTradeNo不能为空且长度不能超过32");
    }
    String url = String.format("%s/v3/vehicle/transactions/out-trade-no/%s",
      this.payService.getPayBaseUrl(), encodeQuery(outTradeNo));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, ParkingTransactionResult.class);
  }

  @Override
  public VehicleTransactionNotifyResult parseTransactionNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    if (StringUtils.isBlank(notifyData)) {
      throw new WxPayException("停车订单支付结果通知报文不能为空");
    }
    VehicleTransactionNotifyResult notifyResult = this.payService.baseParseOrderNotifyV3Result(
      notifyData, header, VehicleTransactionNotifyResult.class, ParkingTransactionResult.class);
    OriginNotifyResponse raw = notifyResult.getRawData();
    if (raw == null || !"encrypt-resource".equals(raw.getResourceType())
      || !StringUtils.equalsAny(raw.getEventType(), "TRANSACTION.SUCCESS", "TRANSACTION.FAIL", "TRANSACTION.PAY_BACK")
      || notifyResult.getResult() == null) {
      throw new WxPayException("停车订单支付结果通知事件类型或资源格式不符合预期");
    }
    return notifyResult;
  }

  @Override
  public VehicleParkingNotifyResult parseParkingNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    if (StringUtils.isBlank(notifyData)) {
      throw new WxPayException("停车入场状态变更通知报文不能为空");
    }
    VehicleParkingNotifyResult notifyResult = this.payService.baseParseOrderNotifyV3Result(
      notifyData, header, VehicleParkingNotifyResult.class, VehicleParkingNotifyResult.DecryptNotifyResult.class);
    OriginNotifyResponse raw = notifyResult.getRawData();
    // 官方文档 4012284177 中示例 event_type/original_type 存在疑似文档笔误，这里仅校验加密资源封装及解密对象完整性
    if (raw == null || !"encrypt-resource".equals(raw.getResourceType()) || notifyResult.getResult() == null) {
      throw new WxPayException("停车入场状态变更通知资源格式不符合预期");
    }
    return notifyResult;
  }

  protected static void validatePlateColor(String plateColor) throws WxPayException {
    if (!StringUtils.equalsAny(plateColor, "BLUE", "GREEN", "YELLOW", "BLACK", "WHITE", "LIMEGREEN")) {
      throw new WxPayException("不支持的车牌颜色: " + plateColor);
    }
  }

  protected static String encodeQuery(String value) {
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }
}
