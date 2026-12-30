package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusContractNotifyResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusContractResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderNotifyResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderQueryResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPlateInfo;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusSceneInfo;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MobilePlusService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 微信支付高速手机+免密支付 API 实现.
 */
@RequiredArgsConstructor
public class MobilePlusServiceImpl implements MobilePlusService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public MobilePlusPreSignResult preSign(MobilePlusPreSignRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getAppid(), request.getOpenid(),
      request.getPlanId(), request.getOutContractCode(), request.getNotifyUrl())
      || request.getPlate() == null) {
      throw new WxPayException("手机+预签约必填参数不能为空");
    }
    MobilePlusPlateInfo plate = request.getPlate();
    if (StringUtils.isAnyBlank(plate.getPlateNo(), plate.getPlateColor(), plate.getCarType())) {
      throw new WxPayException("手机+预签约车牌信息必填字段不能为空");
    }
    validateMaxLength(request.getAppid(), "appid", 32);
    validateMaxLength(request.getOpenid(), "openid", 128);
    validateMaxLength(request.getPlanId(), "planId", 32);
    validateMaxLength(request.getOutContractCode(), "outContractCode", 64);
    validateMaxLength(request.getNotifyUrl(), "notifyUrl", 256);
    validateMaxLength(plate.getPlateNo(), "plateNo", 32);
    String url = this.payService.getPayBaseUrl() + "/v3/mobileplus/contract/presign";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, MobilePlusPreSignResult.class);
  }

  @Override
  public MobilePlusContractResult queryContractByContractNo(String openid, String contractNo) throws WxPayException {
    validateRequiredId(openid, "openid", 128);
    validateRequiredId(contractNo, "contractNo", 32);
    String url = String.format(
      "%s/v3/mobileplus/contract/querycontractbycontractno?openid=%s&contract_no=%s",
      this.payService.getPayBaseUrl(), encode(openid), encode(contractNo));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, MobilePlusContractResult.class);
  }

  @Override
  public MobilePlusContractResult queryContractByOutContractNo(String openid, String planId, String outContractNo)
    throws WxPayException {
    validateRequiredId(openid, "openid", 128);
    validateRequiredId(planId, "planId", 32);
    validateRequiredId(outContractNo, "outContractNo", 64);
    String url = String.format(
      "%s/v3/mobileplus/contract/querycontractbyoutcontractno?openid=%s&plan_id=%s&out_contract_no=%s",
      this.payService.getPayBaseUrl(), encode(openid), encode(planId), encode(outContractNo));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, MobilePlusContractResult.class);
  }

  @Override
  public MobilePlusTerminateContractResult terminateContract(MobilePlusTerminateContractRequest request)
    throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getOpenid(), request.getContractNo())) {
      throw new WxPayException("手机+申请解约必填参数不能为空");
    }
    validateMaxLength(request.getOpenid(), "openid", 128);
    validateMaxLength(request.getContractNo(), "contractNo", 32);
    String url = this.payService.getPayBaseUrl() + "/v3/mobileplus/contract/terminatecontract";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, MobilePlusTerminateContractResult.class);
  }

  @Override
  public MobilePlusOrderResult createOrder(MobilePlusOrderRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getAppid(), request.getOpenid(),
      request.getBody(), request.getOutTradeNo(), request.getNotifyUrl(), request.getContractNo())
      || request.getTotalFee() == null || request.getTotalFee() <= 0
      || request.getSceneInfo() == null || request.getSceneInfo().getMobilePlusInfo() == null) {
      throw new WxPayException("手机+申请扣款必填参数不能为空且金额须大于0");
    }
    MobilePlusSceneInfo scene = request.getSceneInfo().getMobilePlusInfo();
    if (StringUtils.isAnyBlank(scene.getPlateNumber(), scene.getPlateColor(),
      scene.getStartTime(), scene.getEndTime(), scene.getCarType(), scene.getEntrance(), scene.getExit())) {
      throw new WxPayException("手机+通行场景信息必填字段不能为空");
    }
    validateMaxLength(request.getAppid(), "appid", 32);
    validateMaxLength(request.getOpenid(), "openid", 128);
    validateMaxLength(request.getOutTradeNo(), "outTradeNo", 32);
    validateMaxLength(request.getContractNo(), "contractNo", 64);
    validateMaxLength(scene.getPlateNumber(), "plateNumber", 32);
    String url = this.payService.getPayBaseUrl() + "/v3/mobileplus/orders";
    String response = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(response, MobilePlusOrderResult.class);
  }

  @Override
  public MobilePlusOrderQueryResult queryOrderByOutTradeNo(String outTradeNo) throws WxPayException {
    validateRequiredId(outTradeNo, "outTradeNo", 32);
    String url = String.format("%s/v3/mobileplus/orders/out-trade-no/%s",
      this.payService.getPayBaseUrl(), encode(outTradeNo));
    String response = this.payService.getV3(url);
    return GSON.fromJson(response, MobilePlusOrderQueryResult.class);
  }

  @Override
  public MobilePlusContractNotifyResult parseContractNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header,
      MobilePlusContractNotifyResult.class, MobilePlusContractNotifyResult.DecryptNotifyResult.class);
  }

  @Override
  public MobilePlusOrderNotifyResult parseOrderNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header,
      MobilePlusOrderNotifyResult.class, MobilePlusOrderNotifyResult.DecryptNotifyResult.class);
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
