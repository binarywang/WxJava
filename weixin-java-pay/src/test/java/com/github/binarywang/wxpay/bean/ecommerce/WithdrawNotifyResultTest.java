package com.github.binarywang.wxpay.bean.ecommerce;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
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
 * 平台收付通商户提现状态变更通知解析、日终余额字段映射与脱敏离线单元测试.
 */
public class WithdrawNotifyResultTest {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_WITHDRAW_TEST";
  private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void parseWithdrawNotifyMapsDayEndBalanceFieldsAndMasksAccountInfo() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject plain = new JsonObject();
    plain.addProperty("sp_mchid", "1900000100");
    plain.addProperty("sub_mchid", "1900000109");
    plain.addProperty("out_request_no", "T20240611222222222200");
    plain.addProperty("withdraw_id", "12321002198704230011101200");
    plain.addProperty("status", "FINISHED");
    plain.addProperty("total_amount", 1000L);
    plain.addProperty("success_amount", 900L);
    plain.addProperty("fail_amount", 100L);
    plain.addProperty("refund_amount", 0L);
    plain.addProperty("create_time", "2024-11-16T02:00:00+08:00");
    plain.addProperty("update_time", "2024-11-16T02:09:29+08:00");
    plain.addProperty("account_type", "BASIC");
    plain.addProperty("account_number", "secret_card_1178");
    plain.addProperty("account_name", "encrypted_account_name_secret");
    plain.addProperty("account_bank", "招商银行");
    plain.addProperty("bank_name", "中国工商银行股份有限公司深圳软件园支行");

    String nonce = "123456789012";
    String aad = "mch_withdraw";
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

      WithdrawNotifyResult result = service.getEcommerceService().parseWithdrawNotifyResult(notifyBody, header);
      assertNotNull(result);
      assertEquals(result.getSpMchid(), "1900000100");
      assertEquals(result.getSubMchid(), "1900000109");
      assertEquals(result.getStatus(), "FINISHED");
      assertEquals(result.getTotalAmount(), Long.valueOf(1000L));
      assertEquals(result.getSuccessAmount(), Long.valueOf(900L));
      assertEquals(result.getFailAmount(), Long.valueOf(100L));
      assertEquals(result.getRefundAmount(), Long.valueOf(0L));
      assertEquals(result.getAccountNumber(), "secret_card_1178");
      assertEquals(result.getAccountName(), "encrypted_account_name_secret");

      assertFalse(result.toString().contains("secret_card_1178"));
      assertFalse(result.toString().contains("encrypted_account_name_secret"));
      assertFalse(result.toString().contains(ciphertext));
      assertFalse(result.getRawData().toString().contains(ciphertext));

      assertThrows(WxPayException.class,
        () -> service.getEcommerceService().parseWithdrawNotifyResult(notifyBody, badHeader));

      byte[] rawCipher = Base64.getDecoder().decode(ciphertext);
      rawCipher[0] ^= 0x01;
      String tamperedBody = buildNotifyJson(Base64.getEncoder().encodeToString(rawCipher), nonce, aad);
      SignatureHeader tamperedHeader = signNotify(tamperedBody, wechatPayPair.getPrivate());
      assertThrows(WxPayException.class,
        () -> service.getEcommerceService().parseWithdrawNotifyResult(tamperedBody, tamperedHeader));
    }
  }

  private static String buildNotifyJson(String ciphertext, String nonce, String associatedData) {
    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", "mch_withdraw");

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "9ba73029-2717-553f-8e98-1d04bded4fc0");
    notify.addProperty("create_time", "2024-11-16T02:09:29+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", "MCHWITHDRAW.CHANGE");
    notify.addProperty("summary", "商户提现状态变更通知");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey) throws Exception {
    String timestamp = "1731694169";
    String signNonce = "nonce-wd-123";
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
