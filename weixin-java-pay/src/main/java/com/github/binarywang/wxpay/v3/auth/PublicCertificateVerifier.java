package com.github.binarywang.wxpay.v3.auth;

import java.security.*;
import java.security.cert.X509Certificate;
import java.util.Base64;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxRuntimeException;

@Slf4j
public class PublicCertificateVerifier implements Verifier{

    private final PublicKey publicKey;

    private Verifier certificateVerifier;

    private final X509PublicCertificate publicCertificate;

    public PublicCertificateVerifier(PublicKey publicKey, String publicId) {
        this.publicKey = publicKey;
        this.publicCertificate = new X509PublicCertificate(publicKey, publicId);
    }

   public void setOtherVerifier(Verifier verifier) {
      this.certificateVerifier = verifier;
   }

    @Override
    public boolean verify(String serialNumber, byte[] message, String signature) {
        return verifyByType(serialNumber, message, signature, WechatPaySignature.RSA_TYPE);
    }

    @Override
    public boolean verify(String serialNumber, byte[] message, String signature, String signatureType) {
        if (WechatPaySignature.isRsa(signatureType)) {
            return verify(serialNumber, message, signature);
        }
        return verifyByType(serialNumber, message, signature, signatureType);
    }

    private boolean verifyByType(String serialNumber, byte[] message, String signature, String signatureType) {
        // 如果序列号不为空且不包含"PUB_KEY_ID"且有证书验证器，先尝试证书验证
        if (serialNumber != null && !serialNumber.contains("PUB_KEY_ID") && this.certificateVerifier != null) {
            try {
                boolean verified = WechatPaySignature.isRsa(signatureType)
                    ? this.certificateVerifier.verify(serialNumber, message, signature)
                    : this.certificateVerifier.verify(serialNumber, message, signature, signatureType);
                if (verified) {
                    return true;
                }
            } catch (Exception e) {
                // 证书验证失败，继续尝试公钥验证
                log.debug("平台证书验签失败，降级为公钥验签，serialNumber={}", serialNumber, e);
            }
        }
        // 使用公钥验证（兜底方案，适用于公钥转账等场景）
        try {
            Signature sign = WechatPaySignature.create(signatureType);
            sign.initVerify(publicKey);
            sign.update(message);
            return sign.verify(Base64.getDecoder().decode(signature));
        } catch (InvalidAlgorithmParameterException e) {
            throw new WxRuntimeException("签名参数无效", e);
        } catch (NoSuchAlgorithmException e) {
            throw new WxRuntimeException("当前Java环境不支持签名算法", e);
        } catch (SignatureException e) {
            throw new WxRuntimeException("签名验证过程发生了错误", e);
        } catch (InvalidKeyException e) {
            throw new WxRuntimeException("无效的证书", e);
        }
    }

    @Override
    public X509Certificate getValidCertificate() {
        return this.publicCertificate;
    }
}
