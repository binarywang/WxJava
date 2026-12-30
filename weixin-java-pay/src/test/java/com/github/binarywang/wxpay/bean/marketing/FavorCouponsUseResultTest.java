package com.github.binarywang.wxpay.bean.marketing;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceApacheHttpImpl;
import com.github.binarywang.wxpay.service.impl.WxPayServiceHttpComponentsImpl;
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
import static org.testng.Assert.assertThrows;

/**
 * 代金券核销回调通知解析、新增字段映射及脱敏离线单元测试.
 */
public class FavorCouponsUseResultTest {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_FAVOR_TEST";
  private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void parseAndDecryptFavorUseNotifyMapsMultiuseAndOpenidAndMasksToString() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject goods = new JsonObject();
    goods.addProperty("goods_id", "a_goods1");
    goods.addProperty("quantity", 7);
    goods.addProperty("price", 1);
    goods.addProperty("discount_amount", 4);
    JsonArray goodsArr = new JsonArray();
    goodsArr.add(goods);

    JsonObject consumeInfo = new JsonObject();
    consumeInfo.addProperty("consume_time", "2025-05-20T13:29:35+08:00");
    consumeInfo.addProperty("consume_mchid", "9856081");
    consumeInfo.addProperty("transaction_id", "4200752501201407033233368018");
    consumeInfo.addProperty("consume_amount", 50L);
    consumeInfo.add("goods_detail", goodsArr);

    JsonObject plain = new JsonObject();
    plain.addProperty("stock_creator_mchid", "9800064");
    plain.addProperty("stock_id", "9865888");
    plain.addProperty("coupon_id", "98674556");
    plain.addProperty("coupon_name", "微信支付代金券");
    plain.addProperty("status", "USED");
    plain.addProperty("description", "微信支付营销");
    plain.addProperty("create_time", "2025-05-20T13:29:35+08:00");
    plain.addProperty("coupon_type", "NORMAL");
    plain.addProperty("no_cash", false);
    plain.addProperty("available_begin_time", "2025-05-20T13:29:35+08:00");
    plain.addProperty("available_end_time", "2025-05-25T13:29:35+08:00");
    plain.addProperty("singleitem", true);
    plain.add("consume_information", consumeInfo);
    plain.addProperty("business_type", "MULTIUSE");
    plain.addProperty("openid", "favor_user_openid_secret");

    String nonce = "123456789012";
    String aad = "coupon";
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

      UseNotifyData notifyData = service.getMarketingFavorService().parseNotifyData(notifyBody, header);
      assertNotNull(notifyData.getResource());
      assertFalse(notifyData.toString().contains(ciphertext));
      assertFalse(notifyData.getResource().toString().contains(ciphertext));

      FavorCouponsUseResult result = service.getMarketingFavorService().decryptNotifyDataResource(notifyData);
      assertNotNull(result.getConsumeInformation());
      assertEquals(result.getConsumeInformation().getConsumeAmount(), Long.valueOf(50L));
      assertEquals(result.getBusinessType(), "MULTIUSE");
      assertEquals(result.getOpenid(), "favor_user_openid_secret");
      assertFalse(result.toString().contains("favor_user_openid_secret"));

      assertThrows(WxPayException.class,
        () -> service.getMarketingFavorService().parseNotifyData(notifyBody, badHeader));

      byte[] rawCipher = Base64.getDecoder().decode(ciphertext);
      rawCipher[0] ^= 0x01;
      String tamperedBody = buildNotifyJson(Base64.getEncoder().encodeToString(rawCipher), nonce, aad);
      SignatureHeader tamperedHeader = signNotify(tamperedBody, wechatPayPair.getPrivate());
      UseNotifyData tamperedData = service.getMarketingFavorService().parseNotifyData(tamperedBody, tamperedHeader);
      assertThrows(WxPayException.class,
        () -> service.getMarketingFavorService().decryptNotifyDataResource(tamperedData));
    }
  }

  private static String buildNotifyJson(String ciphertext, String nonce, String associatedData) {
    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", "coupon");

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-FAVOR-001");
    notify.addProperty("create_time", "2025-05-20T13:29:35+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", "COUPON.USE");
    notify.addProperty("summary", "代金券核销通知");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey) throws Exception {
    String timestamp = "1747718975";
    String signNonce = "nonce-favor-123";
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
