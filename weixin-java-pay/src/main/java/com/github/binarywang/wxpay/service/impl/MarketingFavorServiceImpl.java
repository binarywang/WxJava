package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.marketing.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MarketingFavorService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.AesUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Objects;

/**
 * 微信支付-营销代金券接口
 *
 * @author thinsstar
 */
@Slf4j
@RequiredArgsConstructor
public class MarketingFavorServiceImpl implements MarketingFavorService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public FavorStocksCreateResult createFavorStocksV3(FavorStocksCreateRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("创建代金券批次参数不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/coupon-stocks", this.payService.getPayBaseUrl());
    String result = this.payService.postV3(url, GSON.toJson(request));
    FavorStocksCreateResult favorStocksCreateResult = GSON.fromJson(result, FavorStocksCreateResult.class);
    favorStocksCreateResult.setRawJsonString(result);
    return favorStocksCreateResult;
  }

  @Override
  public FavorCouponsCreateResult createFavorCouponsV3(String openid, FavorCouponsCreateRequest request) throws WxPayException {
    validatePathSegment(openid, "openid");
    if (request == null) {
      throw new WxPayException("发放代金券参数不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/users/%s/coupons",
      this.payService.getPayBaseUrl(), encodePathSegment(openid));
    String result = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(result, FavorCouponsCreateResult.class);
  }

  @Override
  public FavorStocksStartResult startFavorStocksV3(String stockId, FavorStocksSetRequest request) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    if (request == null) {
      throw new WxPayException("激活代金券批次参数不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/stocks/%s/start",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId));
    String result = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(result, FavorStocksStartResult.class);
  }

  @Override
  public FavorStocksQueryResult queryFavorStocksV3(FavorStocksQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询代金券批次列表参数不能为空");
    }
    if (StringUtils.isBlank(request.getStockCreatorMchid())) {
      throw new WxPayException("批次创建方商户号stockCreatorMchid不能为空");
    }
    StringBuilder query = new StringBuilder("?stock_creator_mchid=")
      .append(SensitiveRequestUtils.encodeQueryValue(request.getStockCreatorMchid()));
    if (request.getOffset() != null) {
      query.append("&offset=").append(request.getOffset());
    }
    if (request.getLimit() != null) {
      query.append("&limit=").append(request.getLimit());
    }
    if (StringUtils.isNotBlank(request.getCreateStartTime())) {
      query.append("&create_start_time=").append(SensitiveRequestUtils.encodeQueryValue(request.getCreateStartTime()));
    }
    if (StringUtils.isNotBlank(request.getCreateEndTime())) {
      query.append("&create_end_time=").append(SensitiveRequestUtils.encodeQueryValue(request.getCreateEndTime()));
    }
    if (StringUtils.isNotBlank(request.getStatus())) {
      query.append("&status=").append(SensitiveRequestUtils.encodeQueryValue(request.getStatus()));
    }
    String url = String.format("%s/v3/marketing/favor/stocks%s", this.payService.getPayBaseUrl(), query);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, FavorStocksQueryResult.class);
  }

  @Override
  public FavorStocksGetResult getFavorStocksV3(String stockId, String stockCreatorMchid) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    if (StringUtils.isBlank(stockCreatorMchid)) {
      throw new WxPayException("批次创建方商户号stockCreatorMchid不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/stocks/%s?stock_creator_mchid=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId), SensitiveRequestUtils.encodeQueryValue(stockCreatorMchid));
    String result = this.payService.getV3(url);
    FavorStocksGetResult favorStocksGetResult = GSON.fromJson(result, FavorStocksGetResult.class);
    favorStocksGetResult.setRawJsonString(result);
    return favorStocksGetResult;
  }

  @Override
  public FavorCouponsGetResult getFavorCouponsV3(String couponId, String appid, String openid) throws WxPayException {
    validatePathSegment(openid, "openid");
    validatePathSegment(couponId, "couponId");
    if (StringUtils.isBlank(appid)) {
      throw new WxPayException("公众账号ID appid不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/users/%s/coupons/%s?appid=%s",
      this.payService.getPayBaseUrl(), encodePathSegment(openid), encodePathSegment(couponId),
      SensitiveRequestUtils.encodeQueryValue(appid));
    String result = this.payService.getV3(url);
    FavorCouponsGetResult favorCouponsGetResult = GSON.fromJson(result, FavorCouponsGetResult.class);
    favorCouponsGetResult.setRawJsonString(result);
    return favorCouponsGetResult;
  }

  @Override
  public FavorStocksMerchantsGetResult getFavorStocksMerchantsV3(String stockId, String stockCreatorMchid, Integer offset, Integer limit) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    if (StringUtils.isBlank(stockCreatorMchid)) {
      throw new WxPayException("批次创建方商户号stockCreatorMchid不能为空");
    }
    StringBuilder query = new StringBuilder("?stock_creator_mchid=")
      .append(SensitiveRequestUtils.encodeQueryValue(stockCreatorMchid));
    if (offset != null) {
      query.append("&offset=").append(offset);
    }
    if (limit != null) {
      query.append("&limit=").append(limit);
    }
    String url = String.format("%s/v3/marketing/favor/stocks/%s/merchants%s",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId), query);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, FavorStocksMerchantsGetResult.class);
  }

  @Override
  public FavorStocksItemsGetResult getFavorStocksItemsV3(String stockId, String stockCreatorMchid, Integer offset, Integer limit) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    if (StringUtils.isBlank(stockCreatorMchid)) {
      throw new WxPayException("批次创建方商户号stockCreatorMchid不能为空");
    }
    StringBuilder query = new StringBuilder("?stock_creator_mchid=")
      .append(SensitiveRequestUtils.encodeQueryValue(stockCreatorMchid));
    if (offset != null) {
      query.append("&offset=").append(offset);
    }
    if (limit != null) {
      query.append("&limit=").append(limit);
    }
    String url = String.format("%s/v3/marketing/favor/stocks/%s/items%s",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId), query);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, FavorStocksItemsGetResult.class);
  }

  @Override
  public FavorCouponsQueryResult queryFavorCouponsV3(FavorCouponsQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询用户代金券参数不能为空");
    }
    validatePathSegment(request.getOpenid(), "openid");
    if (StringUtils.isBlank(request.getAppid())) {
      throw new WxPayException("公众账号ID appid不能为空");
    }
    StringBuilder query = new StringBuilder("?appid=")
      .append(SensitiveRequestUtils.encodeQueryValue(request.getAppid()));
    if (StringUtils.isNotBlank(request.getStockId())) {
      query.append("&stock_id=").append(SensitiveRequestUtils.encodeQueryValue(request.getStockId()));
    }
    if (StringUtils.isNotBlank(request.getStatus())) {
      query.append("&status=").append(SensitiveRequestUtils.encodeQueryValue(request.getStatus()));
    }
    if (StringUtils.isNotBlank(request.getCreatorMchid())) {
      query.append("&creator_mchid=").append(SensitiveRequestUtils.encodeQueryValue(request.getCreatorMchid()));
    }
    if (StringUtils.isNotBlank(request.getSenderMchid())) {
      query.append("&sender_mchid=").append(SensitiveRequestUtils.encodeQueryValue(request.getSenderMchid()));
    }
    if (StringUtils.isNotBlank(request.getAvailableMchid())) {
      query.append("&available_mchid=").append(SensitiveRequestUtils.encodeQueryValue(request.getAvailableMchid()));
    }
    if (request.getOffset() != null) {
      query.append("&offset=").append(request.getOffset());
    }
    if (request.getLimit() != null) {
      query.append("&limit=").append(request.getLimit());
    }
    String url = String.format("%s/v3/marketing/favor/users/%s/coupons%s",
      this.payService.getPayBaseUrl(), encodePathSegment(request.getOpenid()), query);
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, FavorCouponsQueryResult.class);
  }

  @Override
  public FavorStocksFlowGetResult getFavorStocksUseFlowV3(String stockId) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    String url = String.format("%s/v3/marketing/favor/stocks/%s/use-flow",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId));
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, FavorStocksFlowGetResult.class);
  }

  @Override
  public FavorStocksFlowGetResult getFavorStocksRefundFlowV3(String stockId) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    String url = String.format("%s/v3/marketing/favor/stocks/%s/refund-flow",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId));
    String result = this.payService.getV3(url);
    return GSON.fromJson(result, FavorStocksFlowGetResult.class);
  }

  @Override
  public FavorCallbacksGetResult getFavorCallbacksV3(String mchid, String appid) throws WxPayException {
    if (StringUtils.isBlank(mchid)) {
      throw new WxPayException("商户号mchid不能为空");
    }
    StringBuilder url = new StringBuilder(this.payService.getPayBaseUrl())
      .append("/v3/marketing/favor/callbacks?mchid=")
      .append(SensitiveRequestUtils.encodeQueryValue(mchid));
    if (StringUtils.isNotBlank(appid)) {
      url.append("&appid=").append(SensitiveRequestUtils.encodeQueryValue(appid));
    }
    String result = this.payService.getV3(url.toString());
    return GSON.fromJson(result, FavorCallbacksGetResult.class);
  }

  @Override
  public FavorCallbacksSaveResult saveFavorCallbacksV3(FavorCallbacksSaveRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("设置消息通知地址参数不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/callbacks", this.payService.getPayBaseUrl());
    String result = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(result, FavorCallbacksSaveResult.class);
  }

  @Override
  public FavorStocksPauseResult pauseFavorStocksV3(String stockId, FavorStocksSetRequest request) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    if (request == null) {
      throw new WxPayException("暂停代金券批次参数不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/stocks/%s/pause",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId));
    String result = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(result, FavorStocksPauseResult.class);
  }

  @Override
  public FavorStocksRestartResult restartFavorStocksV3(String stockId, FavorStocksSetRequest request) throws WxPayException {
    validatePathSegment(stockId, "stockId");
    if (request == null) {
      throw new WxPayException("重启代金券批次参数不能为空");
    }
    String url = String.format("%s/v3/marketing/favor/stocks/%s/restart",
      this.payService.getPayBaseUrl(), encodePathSegment(stockId));
    String result = this.payService.postV3(url, GSON.toJson(request));
    return GSON.fromJson(result, FavorStocksRestartResult.class);
  }

  private static void validatePathSegment(String value, String fieldName) throws WxPayException {
    if (StringUtils.isBlank(value) || ".".equals(value) || "..".equals(value) || value.contains("/")) {
      throw new WxPayException(fieldName + "不能为空或包含非法路径字符");
    }
  }

  private static String encodePathSegment(String value) {
    return SensitiveRequestUtils.encodeQueryValue(value).replace("+", "%20");
  }

  @Override
  public UseNotifyData parseNotifyData(String data, SignatureHeader header) throws WxPayException {
    if (Objects.nonNull(header) && !payService.verifyNotifySign(header, data)) {
      throw new WxPayException("非法请求，头部信息验证失败");
    }
    return GSON.fromJson(data, UseNotifyData.class);
  }

  @Override
  public FavorCouponsUseResult decryptNotifyDataResource(UseNotifyData data) throws WxPayException {
    UseNotifyData.Resource resource = data.getResource();
    String cipherText = resource.getCipherText();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      return GSON.fromJson(AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key), FavorCouponsUseResult.class);
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
  }
}
