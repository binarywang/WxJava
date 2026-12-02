package com.github.binarywang.wxpay.v3.auth;

import com.github.binarywang.wxpay.v3.util.Sm2Provider;
import me.chanjar.weixin.common.error.WxRuntimeException;
import org.bouncycastle.asn1.gm.GMNamedCurves;
import org.bouncycastle.asn1.x9.X9ECParameters;
import org.bouncycastle.jce.spec.ECNamedCurveSpec;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.interfaces.ECKey;
import java.security.spec.ECParameterSpec;
import java.util.Base64;

public class PrivateKeySigner implements Signer {
  private static final String SM2_CURVE_NAME = "sm2p256v1";

  private String certificateSerialNumber;

  private PrivateKey privateKey;

  public PrivateKeySigner(String serialNumber, PrivateKey privateKey) {
    this.certificateSerialNumber = serialNumber;
    this.privateKey = privateKey;
  }

  @Override
  public SignatureResult sign(byte[] message) {
    String schema = getSchema();
    try {
      Signature sign = WechatPaySignature.create(schema);
      sign.initSign(privateKey);
      sign.update(message);

      return new SignatureResult(
          Base64.getEncoder().encodeToString(sign.sign()), certificateSerialNumber);
    } catch (InvalidAlgorithmParameterException e) {
      throw new WxRuntimeException("签名参数无效", e);
    } catch (NoSuchAlgorithmException e) {
      throw new WxRuntimeException("当前Java环境不支持"
        + (WechatPaySignature.SM2_TYPE.equals(schema) ? "SM3withSM2" : "SHA256withRSA"), e);
    } catch (SignatureException e) {
      throw new WxRuntimeException("签名计算失败", e);
    } catch (InvalidKeyException e) {
      throw new WxRuntimeException("无效的私钥", e);
    }
  }

  @Override
  public String getSchema() {
    String algorithm = privateKey.getAlgorithm();
    if (!(privateKey instanceof ECKey) && !"EC".equalsIgnoreCase(algorithm)
      && !"ECDSA".equalsIgnoreCase(algorithm) && !"SM2".equalsIgnoreCase(algorithm)) {
      return WechatPaySignature.RSA_TYPE;
    }
    ECParameterSpec parameters = privateKey instanceof ECKey ? ((ECKey) privateKey).getParams() : null;
    Sm2Provider.get();
    ECParameterSpec sm2Curve = Sm2CurveHolder.CURVE;
    if (parameters == null || !sm2Curve.getCurve().equals(parameters.getCurve())
      || !sm2Curve.getGenerator().equals(parameters.getGenerator())
      || !sm2Curve.getOrder().equals(parameters.getOrder())
      || sm2Curve.getCofactor() != parameters.getCofactor()) {
      throw new WxRuntimeException("微信支付 SM2 私钥必须使用 " + SM2_CURVE_NAME + " 曲线");
    }
    return WechatPaySignature.SM2_TYPE;
  }

  private static final class Sm2CurveHolder {
    private static final X9ECParameters PARAMETERS = GMNamedCurves.getByName(SM2_CURVE_NAME);
    private static final ECParameterSpec CURVE = new ECNamedCurveSpec(SM2_CURVE_NAME,
      PARAMETERS.getCurve(), PARAMETERS.getG(), PARAMETERS.getN(), PARAMETERS.getH());
  }
}
