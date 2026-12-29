package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.SecurityEchoNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.security.SecurityEchoRequest;
import com.github.binarywang.wxpay.bean.security.SecurityEchoResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.SecurityService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.ResourcesUtils;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.PemUtils;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.BadPaddingException;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Base64;

/**
 * 微信支付安全工具 API 实现.
 */
@RequiredArgsConstructor
public class SecurityServiceImpl implements SecurityService {
  private static final Gson GSON = new GsonBuilder().create();
  private final WxPayService payService;

  @Override
  public SecurityEchoResult echo(SecurityEchoRequest request) throws WxPayException {
    if (request == null || StringUtils.isBlank(request.getEchoMessage())) {
      throw new WxPayException("echoMessage不能为空");
    }
    SecurityEchoRequest payload = SecurityEchoRequest.newBuilder()
      .notifyUrl(StringUtils.trimToNull(request.getNotifyUrl()))
      .echoMessage(request.getEchoMessage())
      .encryptedEchoMessage(StringUtils.trimToNull(request.getEncryptedEchoMessage()))
      .build();
    if (payload.getEncryptedEchoMessage() != null) {
      Verifier verifier = this.payService.getConfig().getVerifier();
      X509Certificate certificate = verifier == null ? null : verifier.getValidCertificate();
      if (certificate == null) {
        throw new WxPayException("未配置微信支付公钥或平台证书，无法加密 encryptedEchoMessage");
      }
      RsaCryptoUtil.encryptFields(payload, certificate);
    }
    String url = this.payService.getPayBaseUrl() + "/v3/security/echo";
    String response = this.payService.postV3WithWechatpaySerial(url, GSON.toJson(payload));
    SecurityEchoResult result = GSON.fromJson(response, SecurityEchoResult.class);
    if (result != null && StringUtils.isNotBlank(result.getEncryptedEchoMessage())) {
      PrivateKey privateKey = resolvePrivateKey(this.payService.getConfig());
      if (privateKey == null) {
        throw new WxPayException("未配置商户API证书私钥，无法解密 encryptedEchoMessage");
      }
      try {
        result.setEncryptedEchoMessage(RsaCryptoUtil.decryptOAEP(result.getEncryptedEchoMessage(), privateKey));
      } catch (BadPaddingException e) {
        throw new WxPayException("解密应答 encryptedEchoMessage 失败", e);
      }
    }
    return result;
  }

  @Override
  public SecurityEchoNotifyResult parseEchoNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    if (StringUtils.isBlank(notifyData)) {
      throw new WxPayException("回调通知报文不能为空");
    }
    SecurityEchoNotifyResult notifyResult = this.payService.baseParseOrderNotifyV3Result(
      notifyData, header, SecurityEchoNotifyResult.class, SecurityEchoNotifyResult.DecryptNotifyResult.class);
    OriginNotifyResponse raw = notifyResult.getRawData();
    SecurityEchoNotifyResult.DecryptNotifyResult decrypt = notifyResult.getResult();
    if (raw == null || !"SECURITY_ECHO.SUCCESS".equals(raw.getEventType())
      || !"encrypt-resource".equals(raw.getResourceType())
      || raw.getResource() == null
      || !"security".equals(raw.getResource().getOriginalType())
      || decrypt == null) {
      throw new WxPayException("签名验签自测回调事件类型或资源类型不符合预期");
    }
    if (StringUtils.isBlank(decrypt.getEncryptEchoMessage())) {
      return notifyResult;
    }
    PrivateKey privateKey = resolvePrivateKey(this.payService.getConfig());
    if (privateKey == null) {
      throw new WxPayException("未配置商户API证书私钥，无法解密回调 encryptEchoMessage");
    }
    try {
      decrypt.setEncryptEchoMessage(RsaCryptoUtil.decryptOAEP(decrypt.getEncryptEchoMessage(), privateKey));
    } catch (BadPaddingException e) {
      throw new WxPayException("解密回调 encryptEchoMessage 失败", e);
    }
    return notifyResult;
  }

  private static PrivateKey resolvePrivateKey(WxPayConfig config) throws WxPayException {
    if (config == null) {
      return null;
    }
    PrivateKey privateKey = config.getPrivateKey();
    if (privateKey != null) {
      return privateKey;
    }
    try {
      config.getVerifier();
      privateKey = config.getPrivateKey();
      if (privateKey != null) {
        return privateKey;
      }
    } catch (Exception ignored) {
      // 无平台证书或公钥配置时跳过 V3 客户端初始化，回退从私钥配置直接加载
    }
    PrivateKey loaded = loadPrivateKeyFromConfig(config);
    if (loaded != null) {
      config.setPrivateKey(loaded);
    }
    return loaded;
  }

  private static PrivateKey loadPrivateKeyFromConfig(WxPayConfig config) throws WxPayException {
    if (config.getPrivateKeyContent() != null) {
      try (InputStream is = new ByteArrayInputStream(config.getPrivateKeyContent())) {
        return PemUtils.loadPrivateKey(is);
      } catch (Exception e) {
        throw new WxPayException("加载商户API证书私钥失败", e);
      }
    }
    if (StringUtils.isNotBlank(config.getPrivateKeyString())) {
      byte[] keyBytes = resolvePrivateKeyStringBytes(config.getPrivateKeyString());
      try (InputStream is = new ByteArrayInputStream(keyBytes)) {
        return PemUtils.loadPrivateKey(is);
      } catch (Exception e) {
        throw new WxPayException("加载商户API证书私钥失败", e);
      }
    }
    if (StringUtils.isNotBlank(config.getPrivateKeyPath())) {
      try (InputStream is = openPrivateKeyPath(config.getPrivateKeyPath())) {
        if (is == null) {
          throw new WxPayException("未找到商户API证书私钥文件");
        }
        return PemUtils.loadPrivateKey(is);
      } catch (WxPayException e) {
        throw e;
      } catch (Exception e) {
        throw new WxPayException("加载商户API证书私钥文件失败", e);
      }
    }
    return null;
  }

  private static byte[] resolvePrivateKeyStringBytes(String privateKeyString) {
    if (privateKeyString.contains("-----BEGIN") && privateKeyString.contains("-----END")) {
      return privateKeyString.getBytes(StandardCharsets.UTF_8);
    }
    try {
      byte[] decoded = Base64.getDecoder().decode(privateKeyString);
      String decodedText = new String(decoded, StandardCharsets.UTF_8);
      if (decodedText.contains("-----BEGIN") && decodedText.contains("-----END")) {
        return decoded;
      }
    } catch (IllegalArgumentException ignored) {
      // 非标准 Base64 包装时交由 PemUtils 统一校验处理
    }
    return privateKeyString.getBytes(StandardCharsets.UTF_8);
  }

  private static InputStream openPrivateKeyPath(String path) throws IOException {
    if (path.startsWith("classpath:")) {
      String resPath = RegExUtils.removeFirst(path, "classpath:");
      if (!resPath.startsWith("/")) {
        resPath = "/" + resPath;
      }
      return ResourcesUtils.getResourceAsStream(resPath);
    }
    return new FileInputStream(path);
  }
}
