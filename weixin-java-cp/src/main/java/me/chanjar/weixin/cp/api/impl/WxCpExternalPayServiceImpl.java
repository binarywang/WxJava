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
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayMerchant;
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
}
