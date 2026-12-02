package com.github.binarywang.wxpay.v3.auth;

import com.github.binarywang.wxpay.v3.util.Sm2Provider;
import org.bouncycastle.jcajce.spec.SM2ParameterSpec;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.security.Signature;

final class WechatPaySignature {
  static final String RSA_TYPE = "WECHATPAY2-SHA256-RSA2048";
  static final String SM2_TYPE = "WECHATPAY2-SM2-WITH-SM3";

  private WechatPaySignature() {
  }

  static Signature create(String signatureType)
    throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
    if (isRsa(signatureType)) {
      return Signature.getInstance("SHA256withRSA");
    }
    if (SM2_TYPE.equals(signatureType)) {
      return Sm2.create(Sm2Provider.get());
    }
    throw new IllegalArgumentException("不支持的微信支付签名类型: " + signatureType);
  }

  static boolean isSupported(String signatureType) {
    return isRsa(signatureType) || SM2_TYPE.equals(signatureType);
  }

  static boolean isRsa(String signatureType) {
    return signatureType == null || RSA_TYPE.equals(signatureType);
  }

  private static final class Sm2 {
    private static final byte[] USER_ID = "1234567812345678".getBytes(StandardCharsets.US_ASCII);

    private static Signature create(Provider provider)
      throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
      Signature signature = Signature.getInstance("SM3withSM2", provider);
      signature.setParameter(new SM2ParameterSpec(USER_ID));
      return signature;
    }
  }
}
