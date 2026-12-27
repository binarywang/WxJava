package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.smartguide.SmartGuideAssignRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideQueryRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideQueryResult;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideRegisterRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideRegisterResult;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideUpdateRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.SmartGuideService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.common.net.UrlEscapers;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import lombok.RequiredArgsConstructor;

import javax.crypto.BadPaddingException;
import java.security.PrivateKey;
import java.util.Map;

/** 支付即服务的服务人员管理。 */
@RequiredArgsConstructor
public class SmartGuideServiceImpl implements SmartGuideService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private static String encode(String value) {
    return UrlEscapers.urlFormParameterEscaper().escape(value).replace("+", "%20");
  }

  private <T> T encryptedCopy(T request, Class<T> type) throws WxPayException {
    T copy = GSON.fromJson(GSON.toJsonTree(request), type);
    RsaCryptoUtil.encryptFields(copy, payService.getConfig().getVerifier().getValidCertificate());
    return copy;
  }

  @Override
  public SmartGuideQueryResult queryGuides(SmartGuideQueryRequest request) throws WxPayException {
    SmartGuideQueryRequest query = encryptedCopy(request, SmartGuideQueryRequest.class);
    StringBuilder url = new StringBuilder(payService.getPayBaseUrl()).append("/v3/smartguide/guides");
    char separator = '?';
    for (Map.Entry<String, JsonElement> field : GSON.toJsonTree(query).getAsJsonObject().entrySet()) {
      url.append(separator).append(field.getKey()).append('=').append(encode(field.getValue().getAsString()));
      separator = '&';
    }
    String response = payService.getV3WithWechatPaySerial(url.toString());
    SmartGuideQueryResult result = GSON.fromJson(response, SmartGuideQueryResult.class);
    if (result != null && result.getData() != null) {
      PrivateKey privateKey = payService.getConfig().getPrivateKey();
      try {
        for (SmartGuideQueryResult.Guide guide : result.getData()) {
          if (guide.getName() != null) {
            guide.setName(RsaCryptoUtil.decryptOAEP(guide.getName(), privateKey));
          }
          if (guide.getMobile() != null) {
            guide.setMobile(RsaCryptoUtil.decryptOAEP(guide.getMobile(), privateKey));
          }
        }
      } catch (BadPaddingException | IllegalArgumentException e) {
        throw new WxPayException("服务人员敏感信息解密失败", e);
      }
    }
    return result;
  }

  @Override
  public SmartGuideRegisterResult registerGuide(SmartGuideRegisterRequest request) throws WxPayException {
    String body = GSON.toJson(encryptedCopy(request, SmartGuideRegisterRequest.class));
    String response = payService.postV3WithWechatpaySerial(payService.getPayBaseUrl() + "/v3/smartguide/guides", body);
    return GSON.fromJson(response, SmartGuideRegisterResult.class);
  }

  @Override
  public void updateGuide(String guideId, SmartGuideUpdateRequest request) throws WxPayException {
    String body = GSON.toJson(encryptedCopy(request, SmartGuideUpdateRequest.class));
    payService.patchV3(payService.getPayBaseUrl() + String.format("/v3/smartguide/guides/%s", encode(guideId)), body);
  }

  @Override
  public void assignGuide(String guideId, SmartGuideAssignRequest request) throws WxPayException {
    String path = String.format("/v3/smartguide/guides/%s/assign", encode(guideId));
    payService.postV3(payService.getPayBaseUrl() + path, GSON.toJson(request));
  }
}
