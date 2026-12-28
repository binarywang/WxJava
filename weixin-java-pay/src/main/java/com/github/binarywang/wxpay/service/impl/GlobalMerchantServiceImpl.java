package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalMerchantDetail;
import com.github.binarywang.wxpay.bean.global.GlobalMerchantRequest;
import com.github.binarywang.wxpay.bean.global.GlobalMerchantResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GlobalMerchantService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

/** 境外子商户管理。 */
@RequiredArgsConstructor
public class GlobalMerchantServiceImpl implements GlobalMerchantService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private JsonObject institution(String appId, String mchId) throws WxPayException {
    WxPayConfig config = payService.getConfig();
    appId = StringUtils.defaultIfBlank(appId, config.getAppId());
    mchId = StringUtils.defaultIfBlank(mchId, config.getMchId());
    if (StringUtils.isAnyBlank(appId, mchId)) {
      throw new WxPayException("须提供机构应用 ID 和商户号");
    }
    JsonObject values = new JsonObject();
    values.addProperty("sp_appid", appId);
    values.addProperty("sp_mchid", mchId);
    return values;
  }

  private JsonObject parameters(GlobalMerchantRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getName(), request.getShortname(),
      request.getMerchantCountryCode(), request.getRegistrationCertificateNumber(),
      request.getRegistrationCertificateDate()) || request.getBusiness() == null
      || !("ENTERPRISE".equals(request.getMerchantType()) || "INDIVIDUAL".equals(request.getMerchantType()))) {
      throw new WxPayException("缺少子商户主体资料或商户类型无效");
    }
    GlobalMerchantRequest.Business business = request.getBusiness();
    String type = business.getBusinessType();
    boolean online = "ONLINE".equals(type) || "BOTH".equals(type);
    boolean offline = "OFFLINE".equals(type) || "BOTH".equals(type);
    if ((!online && !offline) || (offline && StringUtils.isBlank(business.getStoreAddress()))
      || (online && StringUtils.isAllBlank(business.getAppDownload(), business.getWebsite(),
        business.getOfficeAccount(), business.getMiniProgram()))) {
      throw new WxPayException("须按经营类型填写线上渠道或门店地址");
    }
    if (business.getStorePhotos() != null && business.getStorePhotos().size() < 3) {
      throw new WxPayException("提供门店照片时至少需要三张");
    }
    if (Boolean.TRUE.equals(request.getApplyH5Payment()) && (request.getH5PaymentApplyInfo() == null
      || StringUtils.isBlank(request.getH5PaymentApplyInfo().getWebsiteUrl()))) {
      throw new WxPayException("申请 H5 支付须提供经营网址");
    }
    JsonObject body = GSON.toJsonTree(request).getAsJsonObject();
    institution(request.getSpAppId(), request.getSpMchId()).entrySet()
      .forEach(field -> body.add(field.getKey(), field.getValue()));
    if (body.has("contact")) {
      encryptContact(body.getAsJsonObject("contact"));
    }
    return body;
  }

  private void encryptContact(JsonObject contact) throws WxPayException {
    try {
      // 境外子商户进件和修改约定使用 PKCS1Padding。
      Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
      cipher.init(Cipher.ENCRYPT_MODE, payService.getConfig().getVerifier().getValidCertificate().getPublicKey());
      for (String key : new String[]{"name", "phone", "email"}) {
        if (contact.has(key)) {
          byte[] value = contact.get(key).getAsString().getBytes(StandardCharsets.UTF_8);
          contact.addProperty(key, Base64.getEncoder().encodeToString(cipher.doFinal(value)));
        }
      }
    } catch (GeneralSecurityException | RuntimeException e) {
      throw new WxPayException("加密境外子商户联系人信息失败", e);
    }
  }

  @Override
  public GlobalMerchantResult create(String idempotencyKey, GlobalMerchantRequest request) throws WxPayException {
    if (idempotencyKey == null || !idempotencyKey.matches("[A-Za-z0-9]{64}")) {
      throw new WxPayException("Idempotency-Key 必须为 64 位字母数字串");
    }
    JsonObject body = parameters(request);
    body.remove("merchant_introduction");
    if (StringUtils.isBlank(request.getBusiness().getMcc())
      || ("ENTERPRISE".equals(request.getMerchantType()) && request.getDirector() == null)
      || ("INDIVIDUAL".equals(request.getMerchantType()) && request.getPrincipal() == null)) {
      throw new WxPayException("子商户进件须提供 MCC 及相应的董事或负责人资料");
    }
    String url = GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/merchants";
    HttpPost post = new HttpPost(url);
    post.setHeader("Idempotency-Key", idempotencyKey);
    post.setEntity(new StringEntity(body.toString(), ContentType.APPLICATION_JSON));
    return GSON.fromJson(payService.postV3(url, post), GlobalMerchantResult.class);
  }

  private String merchantUrl(String subMchId) throws WxPayException {
    if (StringUtils.isBlank(subMchId) || ".".equals(subMchId) || "..".equals(subMchId)) {
      throw new WxPayException("须提供有效的子商户号");
    }
    return GlobalPayUtils.baseUrl(payService.getConfig()) + "/v3/global/merchants/" + GlobalPayUtils.encode(subMchId);
  }

  @Override
  public GlobalMerchantDetail query(String spAppId, String spMchId, String subMchId) throws WxPayException {
    String url = merchantUrl(subMchId) + GlobalPayUtils.query(institution(spAppId, spMchId));
    return GSON.fromJson(payService.getV3WithWechatPaySerial(url), GlobalMerchantDetail.class);
  }

  @Override
  public GlobalMerchantResult update(String subMchId, GlobalMerchantRequest request) throws WxPayException {
    String url = merchantUrl(subMchId);
    JsonObject body = parameters(request);
    body.remove("attach");
    return GSON.fromJson(payService.patchV3(url, body.toString()), GlobalMerchantResult.class);
  }
}
