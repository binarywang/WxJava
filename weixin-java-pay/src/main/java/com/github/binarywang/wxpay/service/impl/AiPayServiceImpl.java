package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.aipay.AiPayCredential;
import com.github.binarywang.wxpay.bean.aipay.AiPayPreorderRequest;
import com.github.binarywang.wxpay.bean.aipay.AiPayPreorderResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.AiPayService;
import com.github.binarywang.wxpay.v3.util.PemUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.util.Base64;

/**
 * 微信支付 AI 支付（x402）API 实现.
 */
@Slf4j
public class AiPayServiceImpl implements AiPayService {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PREORDER_PATH = "/aipay/preorder";
  private static final String AUTH_SCHEME = "SKILLHUB-SHA256-RSA2048";
  private static final String NONCE_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  @Override
  public AiPayPreorderResult preorder(AiPayCredential credential, AiPayPreorderRequest request) throws WxPayException {
    validateCredential(credential);
    validateRequest(request);

    PrivateKey privateKey = resolvePrivateKey(credential);
    String bodyJson = GSON.toJson(request);
    String nonceStr = generateNonceStr(16);
    String timestamp = String.valueOf(System.currentTimeMillis() / 1000L);
    String platform = StringUtils.defaultIfBlank(credential.getDeveloperPlatform(),
      AiPayCredential.DEFAULT_DEVELOPER_PLATFORM);
    String authorization = buildAuthorization(platform, credential.getDeveloperId(),
      credential.getPubKeyId(), nonceStr, timestamp, bodyJson, privateKey);

    String baseUrl = StringUtils.defaultIfBlank(credential.getBaseUrl(), AiPayCredential.DEFAULT_BASE_URL)
      .replaceAll("/+$", "");
    String url = baseUrl + PREORDER_PATH;

    HttpPost httpPost = new HttpPost(url);
    httpPost.setHeader("Authorization", authorization);
    httpPost.setHeader("Accept", "application/json");
    httpPost.setHeader("Content-Type", "application/json");
    httpPost.setEntity(new StringEntity(bodyJson, ContentType.APPLICATION_JSON));

    CloseableHttpClient customClient = credential.getHttpClient();
    if (customClient != null) {
      return execute(customClient, httpPost);
    }
    try (CloseableHttpClient defaultClient = HttpClients.createDefault()) {
      return execute(defaultClient, httpPost);
    } catch (IOException e) {
      throw new WxPayException("AI 支付预下单请求失败: " + e.getMessage(), e);
    }
  }

  private AiPayPreorderResult execute(CloseableHttpClient client, HttpPost httpPost) throws WxPayException {
    try (CloseableHttpResponse response = client.execute(httpPost)) {
      int statusCode = response.getStatusLine().getStatusCode();
      HttpEntity entity = response.getEntity();
      String respBody = entity == null ? "" : EntityUtils.toString(entity, StandardCharsets.UTF_8);
      log.info("\n【请求地址】：[aipay-preorder]\n【响应状态码】：{}", statusCode);
      if (statusCode >= 200 && statusCode < 300) {
        return GSON.fromJson(respBody, AiPayPreorderResult.class);
      }
      String errCode = null;
      String errMsg = null;
      try {
        JsonObject errObj = new JsonParser().parse(respBody).getAsJsonObject();
        if (errObj.has("code") && !errObj.get("code").isJsonNull()) {
          errCode = errObj.get("code").getAsString();
        }
        if (errObj.has("message") && !errObj.get("message").isJsonNull()) {
          errMsg = errObj.get("message").getAsString();
        }
      } catch (Exception ignored) {
        // 响应非标准 JSON 时走状态码兜底提示
      }
      String customMsg = StringUtils.isNotBlank(errMsg)
        ? String.format("AI 支付预下单失败(%d, %s): %s", statusCode, StringUtils.defaultString(errCode), errMsg)
        : String.format("AI 支付预下单失败，HTTP 状态码: %d", statusCode);
      WxPayException ex = WxPayException.newBuilder()
        .returnCode(String.valueOf(statusCode))
        .returnMsg(customMsg)
        .errCode(errCode)
        .errCodeDes(errMsg)
        .build();
      ex.setCustomErrorMsg(customMsg);
      throw ex;
    } catch (IOException e) {
      throw new WxPayException("AI 支付预下单网络异常: " + e.getMessage(), e);
    }
  }

  protected static String buildAuthorization(String developerPlatform, String developerId, String pubKeyId,
                                           String nonceStr, String timestamp, String bodyJson,
                                           PrivateKey privateKey) throws WxPayException {
    String signMessage = "POST\n" + PREORDER_PATH + "\n" + timestamp + "\n" + nonceStr + "\n" + bodyJson + "\n";
    String signature;
    try {
      Signature signer = Signature.getInstance("SHA256withRSA");
      signer.initSign(privateKey);
      signer.update(signMessage.getBytes(StandardCharsets.UTF_8));
      signature = Base64.getEncoder().encodeToString(signer.sign());
    } catch (Exception e) {
      throw new WxPayException("AI 支付预下单生成签名失败", e);
    }
    return String.format(
      "%s developer_platform=\"%s\",developer_id=\"%s\",pub_key_id=\"%s\",nonce_str=\"%s\",timestamp=\"%s\",signature=\"%s\"",
      AUTH_SCHEME, developerPlatform, developerId, pubKeyId, nonceStr, timestamp, signature);
  }

  private static PrivateKey resolvePrivateKey(AiPayCredential credential) throws WxPayException {
    if (credential.getPrivateKey() != null) {
      return credential.getPrivateKey();
    }
    if (StringUtils.isNotBlank(credential.getPrivateKeyPem())) {
      try {
        return PemUtils.loadPrivateKey(
          new ByteArrayInputStream(credential.getPrivateKeyPem().getBytes(StandardCharsets.UTF_8)));
      } catch (RuntimeException e) {
        throw new WxPayException("AI 支付开发者私钥解析失败", e);
      }
    }
    throw new WxPayException("AI 支付开发者私钥不能为空");
  }

  private static void validateCredential(AiPayCredential credential) throws WxPayException {
    if (credential == null || StringUtils.isAnyBlank(credential.getDeveloperId(), credential.getPubKeyId())
      || (credential.getPrivateKey() == null && StringUtils.isBlank(credential.getPrivateKeyPem()))) {
      throw new WxPayException("AI 支付鉴权配置（developerId、pubKeyId 与私钥）不能为空");
    }
  }

  private static void validateRequest(AiPayPreorderRequest request) throws WxPayException {
    if (request == null || request.getPaymentRequired() == null) {
      throw new WxPayException("AI 支付预下单请求参数不能为空");
    }
    AiPayPreorderRequest.PaymentRequired required = request.getPaymentRequired();
    if (required.getSkillInfo() == null || StringUtils.isAnyBlank(
      required.getSkillInfo().getSkillId(), required.getSkillInfo().getSkillVersion(),
      required.getPayType(), required.getPayMode(), required.getExpiresAt())
      || required.getPayItems() == null || required.getPayItems().isEmpty()) {
      throw new WxPayException("AI 支付预下单必填参数不能为空");
    }
    for (AiPayPreorderRequest.PayItem item : required.getPayItems()) {
      if (item == null || StringUtils.isBlank(item.getProductId())
        || item.getPayData() == null
        || StringUtils.isAnyBlank(item.getPayData().getType(), item.getPayData().getValue())) {
        throw new WxPayException("AI 支付预下单 payItems 必填字段不能为空");
      }
    }
  }

  private static String generateNonceStr(int length) {
    StringBuilder sb = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      sb.append(NONCE_CHARS.charAt(SECURE_RANDOM.nextInt(NONCE_CHARS.length())));
    }
    return sb.toString();
  }
}
