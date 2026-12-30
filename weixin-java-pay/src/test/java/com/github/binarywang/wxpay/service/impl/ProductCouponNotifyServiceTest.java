package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.productcoupon.CouponNotifyConfig;
import com.github.binarywang.wxpay.bean.productcoupon.ProductCouponImageNotifyResult;
import com.github.binarywang.wxpay.bean.productcoupon.ProductCouponSendNotifyResult;
import com.github.binarywang.wxpay.bean.productcoupon.SetNotifyConfigRequest;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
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

public class ProductCouponNotifyServiceTest {
  @Test
  public void getNotifyConfig() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"notify_url\":\"url\"}");
    CouponNotifyConfig result = client.getProductCouponService().getNotifyConfig();
    client.check("GET", "/v3/marketing/partner/product-coupon/notify-configs",
      null);
    assertEquals(result.getNotifyUrl(), "url");
  }

  @Test
  public void setNotifyConfig() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"notify_url\":\"url\"}");
    SetNotifyConfigRequest request = new SetNotifyConfigRequest()
      .setNotifyUrl("https://notify.example");
    CouponNotifyConfig result = client.getProductCouponService().setNotifyConfig(request);
    client.check("POST", "/v3/marketing/partner/product-coupon/notify-configs",
      "{\"notify_url\":\"https://notify.example\"}");
    assertEquals(result.getNotifyUrl(), "url");
  }

  @Test
  public void parseSendAndImageNotificationsVerifyDecryptAndMaskSensitiveFields() throws Exception {
    String publicKeyId = "PUB_KEY_ID_PRODUCT_COUPON_TEST";
    String apiV3Key = "0123456789abcdef0123456789abcdef";
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject sendPlain = new JsonObject();
    sendPlain.addProperty("brand_id", "12345");
    sendPlain.addProperty("coupon_code", "1227944959000000911017");
    sendPlain.addProperty("product_coupon_id", "1000932014");
    sendPlain.addProperty("stock_id", "1000932014001");
    sendPlain.addProperty("stock_bundle_id", "100093201412323");
    sendPlain.addProperty("user_coupon_bundle_id", "123446565767");
    sendPlain.addProperty("appid", "wx233544546545989");
    sendPlain.addProperty("openid", "pc_send_openid_secret");
    sendPlain.addProperty("unionid", "pc_send_unionid_secret");
    sendPlain.addProperty("receive_time", "2025-05-20T13:29:35.120+08:00");
    sendPlain.addProperty("send_request_no", "SEND120395730984");
    sendPlain.addProperty("send_channel", "API");
    sendPlain.addProperty("valid_begin_time", "2025-05-20T13:29:35.120+08:00");
    sendPlain.addProperty("valid_end_time", "2025-05-25T23:59:59.000+08:00");
    sendPlain.addProperty("phone_number", "13212345678");
    sendPlain.addProperty("country_code", "86");
    sendPlain.addProperty("attach", "brand_custom_attach");
    sendPlain.addProperty("channel_custom_info", "{\"secret_channel\":\"k1\"}");

    String nonce = "123456789012";
    String sendAad = "product_coupon_send";
    String sendCipher = encryptAesGcm(sendPlain.toString(), sendAad, nonce, apiV3Key);
    String sendBody = buildNotifyJson("PRODUCT_COUPON_SP.SEND", "product_coupon", sendCipher, nonce, sendAad);
    SignatureHeader sendHeader = signNotify(sendBody, wechatPayPair.getPrivate(), publicKeyId);
    SignatureHeader badSendHeader = signNotify(sendBody, wrongPair.getPrivate(), publicKeyId);

    JsonObject combineImg = new JsonObject();
    combineImg.addProperty("image_url", "https://wxpaylogo.qpic.cn/combine/secret.jpg");
    JsonObject cutOutImg = new JsonObject();
    cutOutImg.addProperty("image_url", "https://wxpaylogo.qpic.cn/cutout/secret.jpg");
    JsonObject imgPlain = new JsonObject();
    imgPlain.addProperty("task_id", "image_generation_task_1");
    imgPlain.addProperty("brand_id", "12345");
    imgPlain.addProperty("image_generation_type", "COMBINE_IMAGE");
    imgPlain.addProperty("task_state", "SUCCESS");
    imgPlain.add("combine_image_result", combineImg);
    imgPlain.add("cut_out_result", cutOutImg);

    String imgAad = "image_generation";
    String imgCipher = encryptAesGcm(imgPlain.toString(), imgAad, nonce, apiV3Key);
    String imgBody = buildNotifyJson("PRODUCT_COUPON_SP.IMAGE_GENERATION", "image_generation", imgCipher, nonce, imgAad);
    SignatureHeader imgHeader = signNotify(imgBody, wechatPayPair.getPrivate(), publicKeyId);
    SignatureHeader badImgHeader = signNotify(imgBody, wrongPair.getPrivate(), publicKeyId);

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      WxPayConfig config = new WxPayConfig();
      config.setApiV3Key(apiV3Key);
      config.setPublicKeyId(publicKeyId);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), publicKeyId));
      service.setConfig(config);

      ProductCouponSendNotifyResult sendResult = service.getProductCouponService()
        .parseSendNotification(sendBody, sendHeader);
      assertNotNull(sendResult.getResult());
      assertEquals(sendResult.getResult().getBrandId(), "12345");
      assertEquals(sendResult.getResult().getCouponCode(), "1227944959000000911017");
      assertEquals(sendResult.getResult().getStockBundleId(), "100093201412323");
      assertEquals(sendResult.getResult().getUserCouponBundleId(), "123446565767");
      assertEquals(sendResult.getResult().getPhoneNumber(), "13212345678");
      assertEquals(sendResult.getResult().getOpenid(), "pc_send_openid_secret");
      assertEquals(sendResult.getResult().getUnionid(), "pc_send_unionid_secret");
      assertFalse(sendResult.toString().contains("1227944959000000911017"));
      assertFalse(sendResult.toString().contains("pc_send_openid_secret"));
      assertFalse(sendResult.toString().contains("pc_send_unionid_secret"));
      assertFalse(sendResult.toString().contains("13212345678"));
      assertFalse(sendResult.toString().contains("secret_channel"));
      assertFalse(sendResult.toString().contains(sendCipher));

      assertThrows(WxPayException.class,
        () -> service.getProductCouponService().parseSendNotification(sendBody, badSendHeader));

      ProductCouponImageNotifyResult imageResult = service.getProductCouponService()
        .parseImageGenerationNotification(imgBody, imgHeader);
      assertNotNull(imageResult.getResult());
      assertEquals(imageResult.getResult().getTaskId(), "image_generation_task_1");
      assertEquals(imageResult.getResult().getImageGenerationType(), "COMBINE_IMAGE");
      assertEquals(imageResult.getResult().getTaskState(), "SUCCESS");
      assertEquals(imageResult.getResult().getCombineImageResult().getImageUrl(),
        "https://wxpaylogo.qpic.cn/combine/secret.jpg");
      assertEquals(imageResult.getResult().getCutOutResult().getImageUrl(),
        "https://wxpaylogo.qpic.cn/cutout/secret.jpg");
      assertFalse(imageResult.toString().contains("https://wxpaylogo.qpic.cn/combine/secret.jpg"));
      assertFalse(imageResult.toString().contains("https://wxpaylogo.qpic.cn/cutout/secret.jpg"));
      assertFalse(imageResult.toString().contains(imgCipher));

      assertThrows(WxPayException.class,
        () -> service.getProductCouponService().parseImageGenerationNotification(imgBody, badImgHeader));

      byte[] rawCipher = Base64.getDecoder().decode(imgCipher);
      rawCipher[0] ^= 0x01;
      String tamperedImgBody = buildNotifyJson("PRODUCT_COUPON_SP.IMAGE_GENERATION", "image_generation",
        Base64.getEncoder().encodeToString(rawCipher), nonce, imgAad);
      SignatureHeader tamperedImgHeader = signNotify(tamperedImgBody, wechatPayPair.getPrivate(), publicKeyId);
      assertThrows(WxPayException.class,
        () -> service.getProductCouponService().parseImageGenerationNotification(tamperedImgBody, tamperedImgHeader));
    }
  }

  private static String buildNotifyJson(String eventType, String originalType, String ciphertext,
                                        String nonce, String associatedData) {
    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", originalType);

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-PC-001");
    notify.addProperty("create_time", "2025-05-20T13:29:35+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", eventType);
    notify.addProperty("summary", "商品券回调通知");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey, String publicKeyId) throws Exception {
    String timestamp = "1747718975";
    String signNonce = "nonce-pc-123";
    String msg = timestamp + "\n" + signNonce + "\n" + body + "\n";
    Signature sig = Signature.getInstance("SHA256withRSA");
    sig.initSign(privateKey);
    sig.update(msg.getBytes(StandardCharsets.UTF_8));
    return SignatureHeader.builder()
      .serial(publicKeyId)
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
