package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.customs.*;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.CustomDeclarationService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxRuntimeException;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.Base64;

/**
 * <pre>
 * 支付报关 实现.
 * Created by xifengzhu on 2022/05/05.
 * </pre>
 *
 * @author <a href="https://github.com/xifengzhu">xifengzhu</a>
 */
@RequiredArgsConstructor
public class CustomDeclarationServiceImpl implements CustomDeclarationService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  private String url(String path) {
    return GlobalPayUtils.baseUrl(payService.getConfig()) + path;
  }

  private JsonObject parameters(Object request) {
    JsonObject params = GSON.toJsonTree(request).getAsJsonObject();
    WxPayConfig config = payService.getConfig();
    if (!params.has("appid") && StringUtils.isNotBlank(config.getAppId())) {
      params.addProperty("appid", config.getAppId());
    }
    if (!params.has("mchid") && StringUtils.isNotBlank(config.getMchId())) {
      params.addProperty("mchid", config.getMchId());
    }
    return params;
  }

  @Override
  public DeclarationResult declare(DeclarationRequest request) throws WxPayException {
    String response = payService.postV3(url("/v3/global/customs/orders"), parameters(request).toString());
    return GSON.fromJson(response, DeclarationResult.class);
  }

  @Override
  public DeclarationQueryResult query(DeclarationQueryRequest request) throws WxPayException {
    JsonObject query = parameters(request);
    if (StringUtils.isBlank(request.getOffset())) {
      query.remove("offset");
    }
    if (StringUtils.isBlank(request.getLimit())) {
      query.remove("limit");
    }
    String result = payService.getV3(url("/v3/global/customs/orders") + GlobalPayUtils.query(query));
    return GSON.fromJson(result, DeclarationQueryResult.class);
  }

  @Override
  public VerifyCertificateResult verifyCertificate(VerifyCertificateRequest request) throws WxPayException {
    VerifyCertificateRequest copy = GSON.fromJson(GSON.toJsonTree(request), VerifyCertificateRequest.class);
    encryptFields(copy);
    String response = payService.postV3WithWechatpaySerial(url("/v3/global/customs/verify-certificate"),
      parameters(copy).toString());
    return GSON.fromJson(response, VerifyCertificateResult.class);
  }

  @Override
  public DeclarationResult modify(DeclarationRequest request) throws WxPayException {
    JsonObject body = parameters(request);
    body.remove("fee_type");
    String response = payService.patchV3(url("/v3/global/customs/orders"), body.toString());
    return GSON.fromJson(response, DeclarationResult.class);
  }

  @Override
  public RedeclareResult redeclare(RedeclareRequest request) throws WxPayException {
    if (StringUtils.isBlank(request.getTransactionId()) == StringUtils.isBlank(request.getOutTradeNo())
      || StringUtils.isNoneBlank(request.getSubOrderId(), request.getSubOrderNo())) {
      throw new WxPayException("报关重推须指定一个订单号，拆单时只能指定一个子订单号");
    }
    JsonObject body = parameters(request);
    body.remove(StringUtils.isBlank(request.getTransactionId()) ? "transaction_id" : "out_trade_no");
    if (StringUtils.isBlank(request.getSubOrderId())) {
      body.remove("sub_order_id");
    }
    if (StringUtils.isBlank(request.getSubOrderNo())) {
      body.remove("sub_order_no");
    }
    String response = payService.postV3(url("/v3/global/customs/redeclare"), body.toString());
    return GSON.fromJson(response, RedeclareResult.class);
  }

  private void encryptFields(VerifyCertificateRequest request) throws WxPayException {
    try {
      X509Certificate certificate = getValidCertificate();
      request.setCertificateId(encryptCertificateField(request.getCertificateId(), certificate));
      request.setCertificateName(encryptCertificateField(request.getCertificateName(), certificate));
    } catch (Exception e) {
      throw new WxPayException("敏感信息加密失败", e);
    }
  }

  private X509Certificate getValidCertificate() {
    return this.payService.getConfig().getVerifier().getValidCertificate();
  }

  private String encryptCertificateField(String message, X509Certificate certificate) {
    try {
      // 身份信息校验 RSA 加密，填充方案使用 `RSAES-PKCS1-v1_5`
      // https://pay.weixin.qq.com/doc/global/v3/zh/4013025128
      Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
      cipher.init(Cipher.ENCRYPT_MODE, certificate.getPublicKey());

      byte[] data = message.getBytes(StandardCharsets.UTF_8);
      byte[] ciphertext = cipher.doFinal(data);
      return Base64.getEncoder().encodeToString(ciphertext);
    } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
      throw new WxRuntimeException("当前 Java 环境不支持 RSA/ECB/PKCS1Padding", e);
    } catch (InvalidKeyException e) {
      throw new IllegalArgumentException("无效的证书", e);
    } catch (IllegalBlockSizeException | BadPaddingException e) {
      throw new WxRuntimeException("加密报关证件字段失败", e);
    }
  }
}
