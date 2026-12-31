package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.payscore.*;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.PartnerPayScoreService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.AesUtils;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.URIBuilder;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author hallkk
 * created on  2022/05/18
 */
@RequiredArgsConstructor
public class PartnerPayScoreServiceImpl implements PartnerPayScoreService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public WxPartnerPayScoreResult permissions(WxPartnerPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/partner/permissions";
    WxPartnerPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPartnerPayScoreRequest.class);
    WxPayConfig config = this.payService.getConfig();
    if (StringUtils.isBlank(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (StringUtils.isBlank(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    if (StringUtils.isBlank(payload.getNotifyUrl())) {
      payload.setNotifyUrl(config.getPayScorePermissionNotifyUrl());
    }
    if (StringUtils.isBlank(payload.getAuthorizationCode())) {
      throw new WxPayException("authorizationCode不允许为空");
    }
    String result = this.payService.postV3(url, payload.toJson());
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public WxPartnerPayScoreResult permissionsQueryByAuthorizationCode(String serviceId, String subMchid, String authorizationCode) throws WxPayException {
    validatePathSegment(authorizationCode, "authorizationCode");
    String url = String.format("%s/v3/payscore/partner/permissions/authorization-code/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(authorizationCode));
    URIBuilder uriBuilder;
    try {
      uriBuilder = new URIBuilder(url);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }

    if (StringUtils.isNotBlank(serviceId)) {
      uriBuilder.setParameter("service_id", serviceId);
    }
    if (StringUtils.isNotBlank(subMchid)) {
      uriBuilder.setParameter("sub_mchid", subMchid);
    }
    try {
      String result = payService.getV3(uriBuilder.build().toString());
      return WxPartnerPayScoreResult.fromJson(result);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }
  }

  @Override
  public WxPartnerPayScoreResult permissionsTerminateByAuthorizationCode(String serviceId, String subMchid,
                                                                         String authorizationCode, String reason) throws WxPayException {
    validatePathSegment(authorizationCode, "authorizationCode");
    String url = String.format(
      "%s/v3/payscore/partner/permissions/authorization-code/%s/terminate",
      this.payService.getPayBaseUrl(),
      encodePathSegment(authorizationCode)
    );
    Map<String, Object> map = new HashMap<>(4);
    map.put("service_id", serviceId);
    map.put("sub_mchid", subMchid);
    map.put("reason", reason);
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public WxPartnerPayScoreResult permissionsQueryByOpenId(String serviceId, String appId, String subMchid,
                                                          String subAppid, String openId, String subOpenid) throws WxPayException {
    if (StringUtils.isAllEmpty(openId, subOpenid) || !StringUtils.isAnyEmpty(openId, subOpenid)) {
      throw new WxPayException("open_id,sub_openid不允许都填写或都不填写");
    }
    if (StringUtils.isBlank(subMchid)) {
      throw new WxPayException("sub_mchid不允许都为空");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/partner/permissions/search";
    URIBuilder uriBuilder;
    try {
      uriBuilder = new URIBuilder(url);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }

    if (StringUtils.isNotBlank(appId)) {
      uriBuilder.setParameter("appid", appId);
    }
    if (StringUtils.isNotBlank(serviceId)) {
      uriBuilder.setParameter("service_id", serviceId);
    }
    uriBuilder.setParameter("sub_mchid", subMchid);
    if (StringUtils.isNotBlank(subAppid)) {
      uriBuilder.setParameter("sub_appid", subAppid);
    }
    if (StringUtils.isNotEmpty(openId)) {
      uriBuilder.setParameter("openid", openId);
    }
    if (StringUtils.isNotEmpty(subOpenid)) {
      uriBuilder.setParameter("sub_openid", subOpenid);
    }

    try {
      String result = payService.getV3(uriBuilder.build().toString());
      return WxPartnerPayScoreResult.fromJson(result);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }
  }

  @Override
  public WxPartnerPayScoreResult permissionsTerminateByOpenId(String serviceId, String appId, String subMchid, String subAppid, String openId, String subOpenid, String reason) throws WxPayException {
    if (StringUtils.isAllEmpty(openId, subOpenid) || !StringUtils.isAnyEmpty(openId, subOpenid)) {
      throw new WxPayException("open_id,sub_openid不允许都填写或都不填写");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/partner/permissions/terminate";
    Map<String, Object> map = new HashMap<>(8);
    if (StringUtils.isNotBlank(appId)) {
      map.put("appid", appId);
    }
    if (StringUtils.isNotBlank(subAppid)) {
      map.put("sub_appid", subAppid);
    }
    if (StringUtils.isNotBlank(serviceId)) {
      map.put("service_id", serviceId);
    }
    if (StringUtils.isNotEmpty(openId)) {
      map.put("openid", openId);
    }
    if (StringUtils.isNotEmpty(subOpenid)) {
      map.put("sub_openid", subOpenid);
    }
    map.put("sub_mchid", subMchid);
    map.put("reason", reason);
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public WxPartnerPayScoreResult createServiceOrder(WxPartnerPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/partner/serviceorder";

    WxPartnerPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPartnerPayScoreRequest.class);
    WxPayConfig config = this.payService.getConfig();
    if (StringUtils.isBlank(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (StringUtils.isBlank(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    if (StringUtils.isBlank(payload.getNotifyUrl())) {
      payload.setNotifyUrl(config.getPayScoreNotifyUrl());
    }
    String result = this.payService.postV3(url, payload.toJson());

    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public void directCompleteService(WxPartnerPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    WxPartnerPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPartnerPayScoreRequest.class);
    WxPayConfig config = this.payService.getConfig();
    if (StringUtils.isBlank(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (StringUtils.isBlank(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    if (StringUtils.isBlank(payload.getSubAppid())) {
      payload.setSubAppid(config.getSubAppId());
    }
    if (StringUtils.isBlank(payload.getSubMchid())) {
      payload.setSubMchid(config.getSubMchId());
    }
    if (StringUtils.isBlank(payload.getNotifyUrl())) {
      payload.setNotifyUrl(config.getPayScoreNotifyUrl());
    }
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/partner/serviceorder/direct-complete";
    this.payService.postV3(url, payload.toJson());
  }

  @Override
  public WxPartnerPayScoreResult queryServiceOrder(String serviceId, String subMchid, String outOrderNo,
                                                   String queryId) throws WxPayException {
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/partner/serviceorder";

    URIBuilder uriBuilder;
    try {
      uriBuilder = new URIBuilder(url);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }
    if (StringUtils.isNotBlank(serviceId)) {
      uriBuilder.setParameter("service_id", serviceId);
    }
    if (StringUtils.isNotBlank(subMchid)) {
      uriBuilder.setParameter("sub_mchid", subMchid);
    }
    if (StringUtils.isAllEmpty(outOrderNo, queryId) || !StringUtils.isAnyEmpty(outOrderNo, queryId)) {
      throw new WxPayException("out_order_no,query_id不允许都填写或都不填写");
    }
    if (StringUtils.isNotEmpty(outOrderNo)) {
      uriBuilder.setParameter("out_order_no", outOrderNo);
    }
    if (StringUtils.isNotEmpty(queryId)) {
      uriBuilder.setParameter("query_id", queryId);
    }

    try {
      String result = payService.getV3(uriBuilder.build().toString());
      return WxPartnerPayScoreResult.fromJson(result);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }
  }

  @Override
  public WxPartnerPayScoreResult cancelServiceOrder(String serviceId, String appId, String subMchid, String outOrderNo, String reason) throws WxPayException {
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/partner/serviceorder/%s/cancel",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    Map<String, Object> map = new HashMap<>(4);
    map.put("appid", appId);
    map.put("service_id", serviceId);
    map.put("sub_mchid", subMchid);
    map.put("reason", reason);
    if (StringUtils.isAnyEmpty(appId, serviceId, subMchid, reason)) {
      throw new WxPayException("appid, service_id, sub_mchid, reason都不能为空");
    }
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public WxPartnerPayScoreResult modifyServiceOrder(WxPartnerPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    String outOrderNo = request.getOutOrderNo();
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/partner/serviceorder/%s/modify",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    WxPartnerPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPartnerPayScoreRequest.class);
    if (StringUtils.isBlank(payload.getAppid())) {
      payload.setAppid(this.payService.getConfig().getAppId());
    }
    payload.setOutOrderNo(null);
    String result = payService.postV3(url, payload.toJson());
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public void completeServiceOrder(WxPartnerPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    String outOrderNo = request.getOutOrderNo();
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/partner/serviceorder/%s/complete",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    WxPartnerPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPartnerPayScoreRequest.class);
    WxPayConfig config = this.payService.getConfig();
    if (StringUtils.isBlank(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    if (StringUtils.isBlank(payload.getSubMchid())) {
      payload.setSubMchid(config.getSubMchId());
    }
    payload.setOutOrderNo(null);
    this.payService.postV3(url, payload.toJson());
  }

  @Override
  public WxPartnerPayScoreResult payServiceOrder(String serviceId, String appId, String subMchid, String outOrderNo) throws WxPayException {
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/partner/serviceorder/%s/pay",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    Map<String, Object> map = new HashMap<>(3);
    map.put("appid", appId);
    map.put("service_id", serviceId);
    map.put("sub_mchid", subMchid);
    if (StringUtils.isAnyEmpty(appId, serviceId, subMchid)) {
      throw new WxPayException("appid, service_id, sub_mchid都不能为空");
    }
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public WxPartnerPayScoreResult syncServiceOrder(WxPartnerPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    String outOrderNo = request.getOutOrderNo();
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/partner/serviceorder/%s/sync",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    WxPartnerPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPartnerPayScoreRequest.class);
    if (StringUtils.isBlank(payload.getAppid())) {
      payload.setAppid(this.payService.getConfig().getAppId());
    }
    payload.setOutOrderNo(null);
    String result = payService.postV3(url, payload.toJson());
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public WxPartnerPayScoreResult applyServiceAccount(WxPartnerPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    String url = String.format("%s/v3/payscore/partner/service-account-applications", this.payService.getPayBaseUrl());
    Map<String, String> params = Maps.newHashMap();
    params.put("service_id", request.getServiceId());
    params.put("appid", request.getAppid());
    params.put("sub_mchid", request.getSubMchid());
    params.put("sub_appid", request.getSubAppid());
    params.put("out_apply_no", request.getOutApplyNo());
    params.put("result_notify_url", request.getResultNotifyUrl());

    String result = payService.postV3(url, WxGsonBuilder.create().toJson(params));
    return WxPartnerPayScoreResult.fromJson(result);

  }

  @Override
  public WxPartnerPayScoreResult queryServiceAccountState(String outApplyNo) throws WxPayException {
    validatePathSegment(outApplyNo, "outApplyNo");
    String url = String.format("%s/v3/payscore/partner/service-account-applications/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(outApplyNo));
    String result = payService.getV3(url);
    return WxPartnerPayScoreResult.fromJson(result);
  }

  @Override
  public WxPartnerUserAuthorizationStatusNotifyResult parseUserAuthorizationStatusNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    PayScoreNotifyData response = parseNotifyData(notifyData, header);
    PayScoreNotifyData.Resource resource = response.getResource();
    String cipherText = resource.getCipherText();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      String result = AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key);
      WxPartnerUserAuthorizationStatusNotifyResult notifyResult = GSON.fromJson(result, WxPartnerUserAuthorizationStatusNotifyResult.class);
      notifyResult.setRawData(response);
      return notifyResult;
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
  }

  @Override
  public PayScoreNotifyData parseNotifyData(String data, SignatureHeader header) throws WxPayException {
    if (Objects.nonNull(header) && !this.payService.verifyNotifySign(header, data)) {
      throw new WxPayException("非法请求，头部信息验证失败");
    }
    return GSON.fromJson(data, PayScoreNotifyData.class);
  }

  @Override
  public WxPartnerPayScoreResult decryptNotifyDataResource(PayScoreNotifyData data) throws WxPayException {
    PayScoreNotifyData.Resource resource = data.getResource();
    String cipherText = resource.getCipherText();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      return WxPartnerPayScoreResult.fromJson(AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key));
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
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
