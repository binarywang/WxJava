package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.SecurityEchoNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.security.SecurityEchoRequest;
import com.github.binarywang.wxpay.bean.security.SecurityEchoResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.SecurityService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.BadPaddingException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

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
      PrivateKey privateKey = this.payService.getConfig().getPrivateKey();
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
    if (StringUtils.isNotBlank(decrypt.getEncryptEchoMessage())) {
      PrivateKey privateKey = this.payService.getConfig().getPrivateKey();
      if (privateKey == null) {
        throw new WxPayException("未配置商户API证书私钥，无法解密回调 encryptEchoMessage");
      }
      try {
        decrypt.setEncryptEchoMessage(RsaCryptoUtil.decryptOAEP(decrypt.getEncryptEchoMessage(), privateKey));
      } catch (BadPaddingException e) {
        throw new WxPayException("解密回调 encryptEchoMessage 失败", e);
      }
    }
    return notifyResult;
  }
}
