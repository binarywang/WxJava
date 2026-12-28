package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleNotifyData;
import com.github.binarywang.wxpay.bean.businesscircle.PaidResult;
import com.github.binarywang.wxpay.bean.businesscircle.ParkingStatusRequest;
import com.github.binarywang.wxpay.bean.businesscircle.PointsAuthorization;
import com.github.binarywang.wxpay.bean.businesscircle.PointsCommitResult;
import com.github.binarywang.wxpay.bean.businesscircle.PointsNotifyRequest;
import com.github.binarywang.wxpay.bean.businesscircle.RefundResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BusinessCircleService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.AesUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Objects;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信支付-微信支付智慧商圈service
 *
 * @author thinsstar
 */
@Slf4j
@RequiredArgsConstructor
public class BusinessCircleServiceImpl implements BusinessCircleService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  private void requireV3() {
    if (payService instanceof WxPayServiceJoddHttpImpl) {
      throw new UnsupportedOperationException("Jodd 客户端不支持智慧商圈 APIv3 请求");
    }
  }

  @Override
  public void notifyPoints(PointsNotifyRequest request) throws WxPayException {
    requireV3();
    if (request == null || StringUtils.isAnyBlank(request.getTransactionId(), request.getPointsUpdateTime())
      || request.getEarnPoints() == null || request.getIncreasedPoints() == null) {
      throw new WxPayException("须提供微信订单号、积分更新时间、是否获得积分和新增积分值");
    }
    if ("UNIFIED_MCH_POINTS".equals(request.getPointType())) {
      if (StringUtils.isBlank(request.getShopName())
        || (request.getAppid() != null && StringUtils.isBlank(request.getOpenid()))) {
        throw new WxPayException("统收商户积分须提供门店名称，提供 AppID 时须同时提供 OpenID");
      }
    } else if (StringUtils.isAnyBlank(request.getAppid(), request.getOpenid())) {
      throw new WxPayException("微信支付积分须提供 AppID 和 OpenID");
    }
    String url = payService.getPayBaseUrl() + "/v3/businesscircle/points/notify";
    payService.postV3WithWechatpaySerial(url, GSON.toJson(request));
  }

  @Override
  public BusinessCircleNotifyData parseNotifyData(String data, SignatureHeader header) throws WxPayException {
    if (Objects.nonNull(header) && !this.payService.verifyNotifySign(header, data)) {
      throw new WxPayException("非法请求，头部信息验证失败");
    }
    return GSON.fromJson(data, BusinessCircleNotifyData.class);
  }

  @Override
  public PaidResult decryptPaidNotifyDataResource(BusinessCircleNotifyData data) throws WxPayException {
    BusinessCircleNotifyData.Resource resource = data.getResource();
    String cipherText = resource.getCipherText();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      return GSON.fromJson(AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key), PaidResult.class);
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
  }

  @Override
  public RefundResult decryptRefundNotifyDataResource(BusinessCircleNotifyData data) throws WxPayException {
    BusinessCircleNotifyData.Resource resource = data.getResource();
    String cipherText = resource.getCipherText();
    String associatedData = resource.getAssociatedData();
    String nonce = resource.getNonce();
    String apiV3Key = this.payService.getConfig().getApiV3Key();
    try {
      return GSON.fromJson(AesUtils.decryptToString(associatedData, nonce, cipherText, apiV3Key), RefundResult.class);
    } catch (GeneralSecurityException | IOException e) {
      throw new WxPayException("解析报文异常！", e);
    }
  }

  private String memberPath(String openId, String appId, String subMchId) throws WxPayException {
    requireV3();
    if (StringUtils.isAnyBlank(openId, appId) || ".".equals(openId) || "..".equals(openId)
      || (subMchId != null && StringUtils.isBlank(subMchId))) {
      throw new WxPayException("须指定有效的 OpenID、AppID，服务商还须提供子商户号");
    }
    return SensitiveRequestUtils.encodeQueryValue(openId).replace("+", "%20");
  }

  private String memberQuery(String appId, String subMchId) {
    String query = "?appid=" + SensitiveRequestUtils.encodeQueryValue(appId);
    return subMchId == null ? query : query + "&sub_mchid=" + SensitiveRequestUtils.encodeQueryValue(subMchId);
  }

  @Override
  public PointsAuthorization queryAuthorization(
    String openId, String appId, String subMchId) throws WxPayException {
    String id = memberPath(openId, appId, subMchId);
    String path = String.format("/v3/businesscircle/user-authorizations/%s", id);
    String url = payService.getPayBaseUrl() + path + memberQuery(appId, subMchId);
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), PointsAuthorization.class);
  }

  @Override
  public PointsCommitResult queryPointsCommitStatus(
    String openId, String appId, Long brandId, String subMchId) throws WxPayException {
    String id = memberPath(openId, appId, subMchId);
    if (brandId == null) {
      throw new WxPayException("须指定品牌ID");
    }
    String path = String.format("/v3/businesscircle/users/%s/points/commit_status", id);
    String url = payService.getPayBaseUrl() + path + memberQuery(appId, subMchId) + "&brandid=" + brandId;
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), PointsCommitResult.class);
  }

  @Override
  public void syncParking(ParkingStatusRequest request) throws WxPayException {
    requireV3();
    if (request == null || request.getBrandId() == null || StringUtils.isAnyBlank(request.getAppId(),
      request.getOpenId(), request.getPlateNumber(), request.getTime())
      || (request.getSubMchId() != null && StringUtils.isBlank(request.getSubMchId()))) {
      throw new WxPayException("停车状态须提供品牌ID、AppID、OpenID、车牌号和更新时间");
    }
    if (!"IN".equals(request.getState()) && !"OUT".equals(request.getState())) {
      throw new WxPayException("停车状态仅支持 IN 或 OUT");
    }
    String url = payService.getPayBaseUrl() + "/v3/businesscircle/parkings";
    payService.postV3WithWechatpaySerial(url, GSON.toJson(request));
  }
}
