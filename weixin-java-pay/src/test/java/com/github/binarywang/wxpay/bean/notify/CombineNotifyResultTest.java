package com.github.binarywang.wxpay.bean.notify;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceApacheHttpImpl;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.google.gson.JsonArray;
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

/**
 * 合单支付成功回调解析与字段完整性单元测试.
 */
public class CombineNotifyResultTest {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_0123456789ABCDEF";
  private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void parseCombineNotifyResultMapsSettlementRateAndMasksSensitiveFields() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    WxPayService service = buildPayService(wechatPayPair);

    JsonObject amount = new JsonObject();
    amount.addProperty("total_amount", 1000);
    amount.addProperty("currency", "USD");
    amount.addProperty("payer_amount", 6500);
    amount.addProperty("payer_currency", "CNY");
    amount.addProperty("settlement_rate", 650000000);

    JsonObject subOrder = new JsonObject();
    subOrder.addProperty("mchid", "1900000109");
    subOrder.addProperty("trade_type", "JSAPI");
    subOrder.addProperty("trade_state", "SUCCESS");
    subOrder.addProperty("bank_type", "CMB_DEBIT");
    subOrder.addProperty("attach", "order-ext");
    subOrder.addProperty("success_time", "2026-01-01T12:00:00+08:00");
    subOrder.addProperty("transaction_id", "42000001092026010100001");
    subOrder.addProperty("out_trade_no", "sub_trade_001");
    subOrder.addProperty("sub_mchid", "1900000110");
    subOrder.addProperty("sub_appid", "wxsubappid001");
    subOrder.add("amount", amount);

    JsonArray subOrders = new JsonArray();
    subOrders.add(subOrder);

    JsonObject payer = new JsonObject();
    payer.addProperty("openid", "sensitive_combine_openid_001");

    JsonObject plain = new JsonObject();
    plain.addProperty("combine_appid", "wxcombine001");
    plain.addProperty("combine_mchid", "1900000100");
    plain.addProperty("combine_out_trade_no", "combine_001");
    plain.add("sub_orders", subOrders);
    plain.add("combine_payer_info", payer);

    String nonce = "123456789012";
    String associatedData = "combine_transaction";
    String ciphertext = encryptAesGcm(plain.toString(), associatedData, nonce, API_V3_KEY);

    String notifyBody = buildNotifyJson("TRANSACTION.SUCCESS", "combine_transaction", ciphertext, nonce, associatedData);
    SignatureHeader header = signNotify(notifyBody, wechatPayPair.getPrivate());

    CombineNotifyResult parsed = service.parseCombineNotifyResult(notifyBody, header);
    assertNotNull(parsed.getResult());
    assertEquals(parsed.getResult().getCombineOutTradeNo(), "combine_001");
    assertEquals(parsed.getResult().getSubOrders().get(0).getAmount().getSettlementRate(), Integer.valueOf(650000000));
    assertEquals(parsed.getResult().getCombinePayerInfo().getOpenid(), "sensitive_combine_openid_001");

    assertFalse(parsed.toString().contains("sensitive_combine_openid_001"));
    assertFalse(parsed.toString().contains("CMB_DEBIT"));
    assertFalse(parsed.toString().contains(ciphertext));
    assertFalse(parsed.getResult().toString().contains("sensitive_combine_openid_001"));
    assertFalse(parsed.getResult().getSubOrders().get(0).toString().contains("CMB_DEBIT"));
    assertFalse(parsed.getResult().getCombinePayerInfo().toString().contains("sensitive_combine_openid_001"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void parseCombineNotifyResultRejectsInvalidSignature() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();
    WxPayService service = buildPayService(wechatPayPair);

    String notifyBody = buildNotifyJson("TRANSACTION.SUCCESS", "combine_transaction", "AA==", "123456789012", "");
    SignatureHeader badHeader = signNotify(notifyBody, wrongPair.getPrivate());
    service.parseCombineNotifyResult(notifyBody, badHeader);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void parseCombineNotifyResultRejectsTamperedCiphertext() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    WxPayService service = buildPayService(wechatPayPair);

    String ciphertext = encryptAesGcm("{\"combine_out_trade_no\":\"c1\"}", "combine_transaction", "123456789012", API_V3_KEY);
    byte[] raw = Base64.getDecoder().decode(ciphertext);
    raw[0] ^= 0x01;
    String tampered = Base64.getEncoder().encodeToString(raw);

    String notifyBody = buildNotifyJson("TRANSACTION.SUCCESS", "combine_transaction", tampered, "123456789012", "combine_transaction");
    SignatureHeader header = signNotify(notifyBody, wechatPayPair.getPrivate());
    service.parseCombineNotifyResult(notifyBody, header);
  }

  private static WxPayService buildPayService(KeyPair wechatPayPair) {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(API_V3_KEY);
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    service.setConfig(config);
    return service;
  }

  private static String buildNotifyJson(String eventType, String originalType, String ciphertext, String nonce, String associatedData) {
    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", originalType);

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-202601010001");
    notify.addProperty("create_time", "2026-01-01T12:00:00+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", eventType);
    notify.addProperty("summary", "支付成功");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey) throws Exception {
    String timestamp = "1747718975";
    String signNonce = "nonce-123";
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
