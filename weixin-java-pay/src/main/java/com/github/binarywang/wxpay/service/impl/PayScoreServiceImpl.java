package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.payscore.PayScoreNotifyData;
import com.github.binarywang.wxpay.bean.payscore.UserAuthorizationStatusNotifyResult;
import com.github.binarywang.wxpay.bean.payscore.WxPayScoreRequest;
import com.github.binarywang.wxpay.bean.payscore.WxPayScoreResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.exception.WxSignTestException;
import com.github.binarywang.wxpay.service.PayScoreService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.AesUtils;
import com.google.common.base.Strings;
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
 * @author doger.wang
 * created on  2020/5/14 9:43
 */
@RequiredArgsConstructor
public class PayScoreServiceImpl implements PayScoreService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public WxPayScoreResult permissions(WxPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    WxPayConfig config = this.payService.getConfig();
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/permissions";
    WxPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPayScoreRequest.class);
    if (Strings.isNullOrEmpty(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (Strings.isNullOrEmpty(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    if (Strings.isNullOrEmpty(payload.getNotifyUrl())) {
      String permissionNotifyUrl = config.getPayScorePermissionNotifyUrl();
      if (StringUtils.isBlank(permissionNotifyUrl)) {
        throw new WxPayException("授权回调地址未配置");
      }
      payload.setNotifyUrl(permissionNotifyUrl);
    }
    String authorizationCode = payload.getAuthorizationCode();
    if (StringUtils.isBlank(authorizationCode)) {
      throw new WxPayException("authorizationCode不允许为空");
    }
    String result = this.payService.postV3(url, payload.toJson());
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public WxPayScoreResult permissionsQueryByAuthorizationCode(String authorizationCode) throws WxPayException {
    WxPayConfig config = this.payService.getConfig();
    validatePathSegment(authorizationCode, "authorizationCode");
    String url = String.format("%s/v3/payscore/permissions/authorization-code/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(authorizationCode));
    URIBuilder uriBuilder;
    try {
      uriBuilder = new URIBuilder(url);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }

    if (StringUtils.isNotBlank(config.getServiceId())) {
      uriBuilder.setParameter("service_id", config.getServiceId());
    }
    try {
      String result = payService.getV3(uriBuilder.build().toString());
      return WxPayScoreResult.fromJson(result);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }
  }

  @Override
  public WxPayScoreResult permissionsTerminateByAuthorizationCode(String authorizationCode, String reason) throws WxPayException {
    WxPayConfig config = this.payService.getConfig();
    validatePathSegment(authorizationCode, "authorizationCode");
    String url = String.format("%s/v3/payscore/permissions/authorization-code/%s/terminate",
      this.payService.getPayBaseUrl(), encodePathSegment(authorizationCode));
    Map<String, Object> map = new HashMap<>(4);
    map.put("service_id", config.getServiceId());
    map.put("reason", reason);
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public WxPayScoreResult permissionsQueryByOpenId(String openId) throws WxPayException {
    WxPayConfig config = this.payService.getConfig();
    validatePathSegment(openId, "openId");
    String url = String.format("%s/v3/payscore/permissions/openid/%s",
      this.payService.getPayBaseUrl(), encodePathSegment(openId));
    URIBuilder uriBuilder;
    try {
      uriBuilder = new URIBuilder(url);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }

    if (StringUtils.isNotBlank(config.getAppId())) {
      uriBuilder.setParameter("appid", config.getAppId());
    }
    if (StringUtils.isNotBlank(config.getServiceId())) {
      uriBuilder.setParameter("service_id", config.getServiceId());
    }
    try {
      String result = payService.getV3(uriBuilder.build().toString());
      return WxPayScoreResult.fromJson(result);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }
  }

  @Override
  public WxPayScoreResult permissionsTerminateByOpenId(String openId, String reason) throws WxPayException {
    WxPayConfig config = this.payService.getConfig();
    validatePathSegment(openId, "openId");
    String url = String.format("%s/v3/payscore/permissions/openid/%s/terminate",
      this.payService.getPayBaseUrl(), encodePathSegment(openId));
    Map<String, Object> map = new HashMap<>(4);
    map.put("service_id", config.getServiceId());
    map.put("appid", config.getAppId());
    map.put("reason", reason);
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public WxPayScoreResult createServiceOrder(WxPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    boolean needUserConfirm = Boolean.TRUE.equals(request.getNeedUserConfirm());
    WxPayConfig config = this.payService.getConfig();
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/serviceorder";
    WxPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPayScoreRequest.class);
    if (Strings.isNullOrEmpty(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (Strings.isNullOrEmpty(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    if (Strings.isNullOrEmpty(payload.getNotifyUrl())) {
      payload.setNotifyUrl(config.getPayScoreNotifyUrl());
    }
    String result = this.payService.postV3(url, payload.toJson());
    WxPayScoreResult wxPayScoreCreateResult = WxPayScoreResult.fromJson(result);

    //补充算一下签名给小程序跳转用
    String currentTimeMillis = System.currentTimeMillis() + "";
    Map<String, String> signMap = new HashMap<>(8);
    signMap.put("mch_id", config.getMchId());
    if (needUserConfirm) {
      signMap.put("package", wxPayScoreCreateResult.getPackageX());
    } else {
      signMap.put("service_id", payload.getServiceId());
      signMap.put("out_order_no", payload.getOutOrderNo());
    }
    signMap.put("timestamp", currentTimeMillis);
    signMap.put("nonce_str", currentTimeMillis);
    signMap.put("sign_type", "HMAC-SHA256");
    String sign = AesUtils.createSign(signMap, config.getMchKey());
    signMap.put("sign", sign);
    wxPayScoreCreateResult.setPayScoreSignInfo(signMap);
    return wxPayScoreCreateResult;
  }

  @Override
  public WxPayScoreResult directCompleteService(WxPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    WxPayConfig config = this.payService.getConfig();
    WxPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPayScoreRequest.class);
    if (StringUtils.isBlank(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (StringUtils.isBlank(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    if (payload.getTotalAmount() != null && payload.getTotalAmount() > 0 && StringUtils.isBlank(payload.getNotifyUrl())) {
      payload.setNotifyUrl(config.getPayScoreNotifyUrl());
    }
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/serviceorder/direct-complete";
    return WxPayScoreResult.fromJson(this.payService.postV3(url, payload.toJson()));
  }

  @Override
  public WxPayScoreResult queryServiceOrder(String outOrderNo, String queryId) throws WxPayException {
    WxPayConfig config = this.payService.getConfig();
    String url = this.payService.getPayBaseUrl() + "/v3/payscore/serviceorder";

    URIBuilder uriBuilder;
    try {
      uriBuilder = new URIBuilder(url);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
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
    if (StringUtils.isNotBlank(config.getServiceId())) {
      uriBuilder.setParameter("service_id", config.getServiceId());
    }
    if (StringUtils.isNotBlank(config.getAppId())) {
      uriBuilder.setParameter("appid", config.getAppId());
    }
    try {
      String result = payService.getV3(uriBuilder.build().toString());
      return WxPayScoreResult.fromJson(result);
    } catch (URISyntaxException e) {
      throw new WxPayException("未知异常！", e);
    }
  }

  @Override
  public WxPayScoreResult cancelServiceOrder(String outOrderNo, String reason) throws WxPayException {
    validatePathSegment(outOrderNo, "outOrderNo");
    WxPayConfig config = this.payService.getConfig();
    String url = String.format("%s/v3/payscore/serviceorder/%s/cancel",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    Map<String, Object> map = new HashMap<>(4);
    map.put("appid", config.getAppId());
    map.put("service_id", config.getServiceId());
    map.put("reason", reason);
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public WxPayScoreResult modifyServiceOrder(WxPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    WxPayConfig config = this.payService.getConfig();
    String outOrderNo = request.getOutOrderNo();
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/serviceorder/%s/modify",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    WxPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPayScoreRequest.class);
    if (Strings.isNullOrEmpty(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (Strings.isNullOrEmpty(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    payload.setOutOrderNo(null);
    String result = payService.postV3(url, payload.toJson());
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public WxPayScoreResult completeServiceOrder(WxPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    WxPayConfig config = this.payService.getConfig();
    String outOrderNo = request.getOutOrderNo();
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/serviceorder/%s/complete",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    WxPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPayScoreRequest.class);
    if (Strings.isNullOrEmpty(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (Strings.isNullOrEmpty(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    payload.setOutOrderNo(null);
    String result = payService.postV3(url, payload.toJson());
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public WxPayScoreResult payServiceOrder(String outOrderNo) throws WxPayException {
    validatePathSegment(outOrderNo, "outOrderNo");
    WxPayConfig config = this.payService.getConfig();
    String url = String.format("%s/v3/payscore/serviceorder/%s/pay",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    Map<String, Object> map = new HashMap<>(2);
    map.put("appid", config.getAppId());
    map.put("service_id", config.getServiceId());
    String result = payService.postV3(url, WxGsonBuilder.create().toJson(map));
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public WxPayScoreResult syncServiceOrder(WxPayScoreRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("请求参数不能为空");
    }
    WxPayConfig config = this.payService.getConfig();
    String outOrderNo = request.getOutOrderNo();
    validatePathSegment(outOrderNo, "outOrderNo");
    String url = String.format("%s/v3/payscore/serviceorder/%s/sync",
      this.payService.getPayBaseUrl(), encodePathSegment(outOrderNo));
    WxPayScoreRequest payload = GSON.fromJson(request.toJson(), WxPayScoreRequest.class);
    if (Strings.isNullOrEmpty(payload.getAppid())) {
      payload.setAppid(config.getAppId());
    }
    if (Strings.isNullOrEmpty(payload.getServiceId())) {
      payload.setServiceId(config.getServiceId());
    }
    payload.setOutOrderNo(null);
    String result = payService.postV3(url, payload.toJson());
    return WxPayScoreResult.fromJson(result);
  }

  @Override
  public UserAuthorizationStatusNotifyResult parseUserAuthorizationStatusNotifyResult(String notifyData, SignatureHeader header) throws WxPayException {
    PayScoreNotifyData response = parseNotifyData(notifyData, header);
    PayScoreNotifyData.Resource resource = response.getResource();
    String cipherText = resource.getCipherText();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      String result = AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key);
      UserAuthorizationStatusNotifyResult notifyResult = GSON.fromJson(result, UserAuthorizationStatusNotifyResult.class);
      notifyResult.setRawData(response);
      return notifyResult;
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
  }

  @Override
  public PayScoreNotifyData parseNotifyData(String data, SignatureHeader header) throws WxPayException {
    if (Objects.nonNull(header) && !payService.verifyNotifySign(header, data)) {
      throw new WxPayException("非法请求，头部信息验证失败");
    }
    return GSON.fromJson(data, PayScoreNotifyData.class);
  }

  @Override
  public WxPayScoreResult decryptNotifyDataResource(PayScoreNotifyData data) throws WxPayException {
    PayScoreNotifyData.Resource resource = data.getResource();
    String cipherText = resource.getCipherText();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      return WxPayScoreResult.fromJson(AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key));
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
