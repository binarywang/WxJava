package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpExternalPayService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayBills;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayFundFlows;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayMerchant;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayPaymentInfo;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalPay.*;

@RequiredArgsConstructor
public class WxCpExternalPayServiceImpl implements WxCpExternalPayService {
  private final WxCpService cpService;

  private <T extends WxCpBaseResp> T post(String path, JsonObject request, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.post(url, request.toString());
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void addMerchant(JsonObject body, String mchId) {
    if (StringUtils.isBlank(mchId) || mchId.getBytes(StandardCharsets.UTF_8).length > 32) {
      throw new IllegalArgumentException("商户号不能为空且不能超过32字节");
    }
    body.addProperty("mch_id", mchId);
  }

  @Override
  public WxCpExternalPayMerchant getMerchant(String mchId) throws WxErrorException {
    JsonObject body = new JsonObject();
    addMerchant(body, mchId);
    return post(GET_MERCHANT, body, WxCpExternalPayMerchant.class);
  }

  @Override
  public void setMerchantUseScope(String mchId, WxCpExternalPayMerchant.Scope scope) throws WxErrorException {
    JsonObject body = new JsonObject();
    addMerchant(body, mchId);
    if (scope == null) {
      throw new IllegalArgumentException("商户使用范围不能为空");
    }
    body.add("allow_use_scope", WxCpGsonBuilder.create().toJsonTree(scope));
    post(SET_MERCHANT_USE_SCOPE, body, WxCpBaseResp.class);
  }

  private JsonObject page(long beginTime, long endTime, String cursor, Integer limit, int maxLimit) {
    if (beginTime < 0 || endTime < beginTime || endTime - beginTime > 31L * 86400) {
      throw new IllegalArgumentException("请按时间顺序提供秒级时间戳，跨度不得超过31天");
    }
    JsonObject body = new JsonObject();
    body.addProperty("begin_time", beginTime);
    body.addProperty("end_time", endTime);
    if (cursor != null) {
      body.addProperty("cursor", cursor);
    }
    if (limit != null) {
      if (limit < 1 || limit > maxLimit) {
        throw new IllegalArgumentException("每页记录数须在1至" + maxLimit + "之间");
      }
      body.addProperty("limit", limit);
    }
    return body;
  }

  @Override
  public WxCpExternalPayBills listBills(
    long beginTime, long endTime, String payeeUserId, String cursor, Integer limit)
    throws WxErrorException {
    JsonObject body = page(beginTime, endTime, cursor, limit, 1000);
    if (payeeUserId != null) {
      body.addProperty("payee_userid", payeeUserId);
    }
    return post(LIST_BILLS, body, WxCpExternalPayBills.class);
  }

  @Override
  public WxCpExternalPayPaymentInfo getPaymentInfo(String paymentId) throws WxErrorException {
    if (StringUtils.isBlank(paymentId)) {
      throw new IllegalArgumentException("收款项目单号不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("payment_id", paymentId);
    return post(GET_PAYMENT_INFO, body, WxCpExternalPayPaymentInfo.class);
  }

  @Override
  public WxCpExternalPayFundFlows listFundFlows(
    long beginTime, long endTime, String mchId, String cursor, Integer limit) throws WxErrorException {
    JsonObject body = page(beginTime, endTime, cursor, limit, 200);
    if (mchId != null) {
      addMerchant(body, mchId);
    }
    return post(LIST_FUND_FLOWS, body, WxCpExternalPayFundFlows.class);
  }
}
