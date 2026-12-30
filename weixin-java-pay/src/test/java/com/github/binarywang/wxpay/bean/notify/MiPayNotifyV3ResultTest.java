package com.github.binarywang.wxpay.bean.notify;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceApacheHttpImpl;
import com.github.binarywang.wxpay.service.impl.WxPayServiceHttpComponentsImpl;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.google.gson.JsonObject;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertThrows;

/**
 * 医保混合收款回调通知解析、字段完整性与脱敏离线单元测试.
 */
public class MiPayNotifyV3ResultTest {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_MIPAY_TEST";
  private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void parseMiPayNotifyMapsAddedFieldsAndMasksSensitiveToString() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject addDetail = new JsonObject();
    addDetail.addProperty("cash_add_fee", 1000L);
    addDetail.addProperty("cash_add_type", "FREIGHT");

    JsonObject reduceDetail = new JsonObject();
    reduceDetail.addProperty("cash_reduce_fee", 500L);
    reduceDetail.addProperty("cash_reduce_type", "HOSPITAL_REDUCE");

    JsonObject plain = new JsonObject();
    plain.addProperty("mix_trade_no", "1217752501201407033233368318");
    plain.addProperty("mix_pay_status", "MIX_PAY_SUCCESS");
    plain.addProperty("self_pay_status", "SELF_PAY_SUCCESS");
    plain.addProperty("med_ins_pay_status", "MED_INS_PAY_SUCCESS");
    plain.addProperty("mix_pay_type", "CASH_AND_INSURANCE");
    plain.addProperty("appid", "wxdace645e0bc2c111");
    plain.addProperty("sub_appid", "wxdace645e0bc2c222");
    plain.addProperty("sub_mchid", "1900008001");
    plain.addProperty("openid", "mipay_openid_secret");
    plain.addProperty("sub_openid", "mipay_sub_openid_secret");
    plain.addProperty("geo_location", "102.682296,25.054260");
    plain.addProperty("passthrough_response_content", "{\"payAuthNo\":\"AUTH_RESP_SECRET\"}");
    plain.addProperty("passthrough_request_content", "{\"payAuthNo\":\"AUTH_REQ_SECRET\"}");
    plain.addProperty("callback_url", "https://hospital.example.com/secret-cb");
    plain.addProperty("prepay_id", "wx201410272009395522657a690389285100");
    plain.addProperty("extends", "{\"extSecret\":\"ext_val_secret\"}");
    plain.addProperty("channel_no", "AAGN9uhZc5EGyRdairKW7Qnu");
    plain.addProperty("med_ins_test_env", false);
    plain.add("cash_add_detail", addDetail);
    plain.add("cash_reduce_detail", reduceDetail);

    String nonce = "123456789012";
    String aad = "medical_insurance";
    String ciphertext = encryptAesGcm(plain.toString(), aad, nonce, API_V3_KEY);
    String notifyBody = buildNotifyJson(ciphertext, nonce, aad);
    SignatureHeader header = signNotify(notifyBody, wechatPayPair.getPrivate());
    SignatureHeader badHeader = signNotify(notifyBody, wrongPair.getPrivate());

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      WxPayConfig config = new WxPayConfig();
      config.setApiV3Key(API_V3_KEY);
      config.setPublicKeyId(PUBLIC_KEY_ID);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
      service.setConfig(config);

      MiPayNotifyV3Result parsed = service.getMiPayService().parseMiPayNotifyV3Result(notifyBody, header);
      MiPayNotifyV3Result.DecryptNotifyResult result = parsed.getResult();
      assertNotNull(result);
      assertEquals(result.getMixTradeNo(), "1217752501201407033233368318");
      assertEquals(result.getCashAddDetail().getCashAddFee(), Long.valueOf(1000L));
      assertEquals(result.getCashAddDetail().getCashAddType(), "FREIGHT");
      assertEquals(result.getCashReduceDetail().getCashReduceFee(), Long.valueOf(500L));
      assertEquals(result.getCashReduceDetail().getCashReduceType(), "HOSPITAL_REDUCE");
      assertEquals(result.getCallbackUrl(), "https://hospital.example.com/secret-cb");
      assertEquals(result.getPrepayId(), "wx201410272009395522657a690389285100");
      assertEquals(result.getPassthroughRequestContent(), "{\"payAuthNo\":\"AUTH_REQ_SECRET\"}");
      assertEquals(result.getExtendsInfo(), "{\"extSecret\":\"ext_val_secret\"}");
      assertEquals(result.getChannelNo(), "AAGN9uhZc5EGyRdairKW7Qnu");
      assertEquals(result.getMedInsTestEnv(), Boolean.FALSE);

      assertFalse(parsed.toString().contains("mipay_openid_secret"));
      assertFalse(parsed.toString().contains("mipay_sub_openid_secret"));
      assertFalse(parsed.toString().contains("102.682296,25.054260"));
      assertFalse(parsed.toString().contains("AUTH_RESP_SECRET"));
      assertFalse(parsed.toString().contains("AUTH_REQ_SECRET"));
      assertFalse(parsed.toString().contains("secret-cb"));
      assertFalse(parsed.toString().contains("ext_val_secret"));
      assertFalse(parsed.toString().contains(ciphertext));

      assertThrows(WxPayException.class,
        () -> service.getMiPayService().parseMiPayNotifyV3Result(notifyBody, badHeader));

      byte[] rawCipher = Base64.getDecoder().decode(ciphertext);
      rawCipher[0] ^= 0x01;
      String tamperedBody = buildNotifyJson(Base64.getEncoder().encodeToString(rawCipher), nonce, aad);
      SignatureHeader tamperedHeader = signNotify(tamperedBody, wechatPayPair.getPrivate());
      assertThrows(WxPayException.class,
        () -> service.getMiPayService().parseMiPayNotifyV3Result(tamperedBody, tamperedHeader));
    }
  }

  private static String buildNotifyJson(String ciphertext, String nonce, String associatedData) {
    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", "medical_insurance");

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-MIPAY-001");
    notify.addProperty("create_time", "2025-12-20T12:00:00+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", "MEDICAL_INSURANCE.SUCCESS");
    notify.addProperty("summary", "医保混合收款成功");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey) throws Exception {
    String timestamp = "1766203200";
    String signNonce = "nonce-mipay-123";
    String msg = timestamp + "\n" + signNonce + "\n" + body + "\n";
    Signature sig = Signature.getInstance("SHA256withRSA");
    sig.initSign(privateKey);
    sig.update(msg.getBytes(StandardCharsets.UTF_8));
    return SignatureHeader.builder()
      .serial(PUBLIC_KEY_ID)
      .timeStamp(timestamp)
      .nonce(signNonce)
      .signature(Base64.getEncoder().encodeToString(sig.sign()))
      .build();
  }

  private static String encryptAesGcm(String plaintext, String aad, String nonce, String apiV3Key) throws Exception {
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    SecretKeySpec key = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
    GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
    cipher.init(Cipher.ENCRYPT_MODE, key, spec);
    if (aad != null) {
      cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
    }
    return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
  }

  private static KeyPair generateRsaKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }
}
