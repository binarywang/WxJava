package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusContractNotifyResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusContractResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderNotifyResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderQueryResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPlateInfo;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusSceneInfo;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertThrows;

/**
 * 高速手机+免密支付服务离线单元测试.
 */
public class MobilePlusServiceImplTest {

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientThrowsUnsupportedOperationException() {
    new WxPayServiceJoddHttpImpl().getMobilePlusService();
  }

  @Test
  public void preSignWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{\"pre_sign_token\":\"0044de6c799739c2e8534b\"}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      MobilePlusPreSignRequest request = MobilePlusPreSignRequest.newBuilder()
        .appid("wx8888888888888888")
        .openid("oUpF8uMuAJOM2pxb1Q")
        .planId("101164396123311331")
        .outContractCode("OUT_CONTRACT_001")
        .notifyUrl("https://example.com/notify")
        .signScene("MINIPROGRAM")
        .plate(MobilePlusPlateInfo.newBuilder()
          .plateNo("京A12345")
          .plateColor("BLUE")
          .carType("CAR")
          .build())
        .build();

      MobilePlusPreSignResult result = service.getMobilePlusService().preSign(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mobileplus/contract/presign");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("out_contract_code").getAsString(), "OUT_CONTRACT_001");
      assertEquals(reqJson.getAsJsonObject("plate").get("plate_no").getAsString(), "京A12345");
      assertFalse(request.toString().contains("oUpF8uMuAJOM2pxb1Q"));
      assertFalse(request.toString().contains("京A12345"));
      assertFalse(request.getPlate().toString().contains("京A12345"));
      assertFalse(result.toString().contains("0044de6c799739c2e8534b"));
      assertEquals(result.getPreSignToken(), "0044de6c799739c2e8534b");
    }
  }

  @Test
  public void queryContractByContractNoWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{"
      + "\"contract_no\":\"2045011120563805041758214605\","
      + "\"appid\":\"wx8888888888888888\","
      + "\"openid\":\"oUpF8uMuAJOM2pxb1Q\","
      + "\"plan_id\":\"101164396123311331\","
      + "\"contract_state\":\"SIGNED\","
      + "\"out_contract_no\":\"20190806125346\","
      + "\"plate\":{\"plate_no\":\"京A12345\",\"plate_color\":\"BLUE\",\"car_type\":\"CAR\"}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      MobilePlusContractResult result = service.getMobilePlusService()
        .queryContractByContractNo("oUpF8uMuAJOM2pxb1Q", "2045011120563805041758214605");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mobileplus/contract/querycontractbycontractno?openid=oUpF8uMuAJOM2pxb1Q&contract_no=2045011120563805041758214605");
      assertEquals(result.getContractState(), "SIGNED");
      assertEquals(result.getPlate().getPlateNo(), "京A12345");
      assertFalse(result.toString().contains("oUpF8uMuAJOM2pxb1Q"));
      assertFalse(result.toString().contains("京A12345"));
    }
  }

  @Test
  public void queryContractByOutContractNoWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"contract_no\":\"2045011120563805041758214605\","
      + "\"openid\":\"oUpF8uMuAJOM2pxb1Q\","
      + "\"plan_id\":\"101164396123311331\","
      + "\"contract_state\":\"SIGNED\","
      + "\"out_contract_no\":\"20190806125346\""
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      MobilePlusContractResult result = service.getMobilePlusService()
        .queryContractByOutContractNo("oUpF8uMuAJOM2pxb1Q", "101164396123311331", "20190806125346");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mobileplus/contract/querycontractbyoutcontractno?openid=oUpF8uMuAJOM2pxb1Q&plan_id=101164396123311331&out_contract_no=20190806125346");
      assertEquals(result.getOutContractNo(), "20190806125346");
      assertEquals(result.getContractState(), "SIGNED");
    }
  }

  @Test
  public void terminateContractWorksAcrossHttpClientsAndExcludesOpenidToString() throws Exception {
    String respJson = "{}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      MobilePlusTerminateContractRequest request = MobilePlusTerminateContractRequest.newBuilder()
        .openid("oUpF8uMuAJOM2pxb1Q")
        .contractNo("2045011120563805041758214605")
        .terminateScene("MERCHANT_TERMINATE")
        .build();

      MobilePlusTerminateContractResult result = service.getMobilePlusService().terminateContract(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mobileplus/contract/terminatecontract");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("contract_no").getAsString(), "2045011120563805041758214605");
      assertFalse(request.toString().contains("oUpF8uMuAJOM2pxb1Q"));
      assertEquals(result.getErrorMessage(), null);
    }
  }

  @Test
  public void createOrderWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{\"appid\":\"wx8888888888888888\"}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      MobilePlusOrderRequest request = MobilePlusOrderRequest.newBuilder()
        .appid("wx8888888888888888")
        .openid("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
        .body("高速通行费")
        .outTradeNo("1217752501201407033233368018")
        .totalFee(100L)
        .notifyUrl("https://example.com/notify")
        .contractNo("2045011120563805041758214605")
        .sceneInfo(MobilePlusSceneInfo.Wrapper.newBuilder()
          .mobilePlusInfo(MobilePlusSceneInfo.newBuilder()
            .plateNumber("粤B888888")
            .plateColor("BLUE")
            .startTime("2017-08-26T09:43:39+08:00")
            .endTime("2017-08-26T10:43:39+08:00")
            .channelType("MOBILE_PLUS")
            .carType("CAR")
            .entrance("沿江深圳-大铲湾")
            .exit("广珠东线-珠海站")
            .build())
          .build())
        .build();

      MobilePlusOrderResult result = service.getMobilePlusService().createOrder(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mobileplus/orders");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("total_fee").getAsLong(), 100L);
      assertEquals(reqJson.getAsJsonObject("scene_info").getAsJsonObject("mobile_plus_info")
        .get("plate_number").getAsString(), "粤B888888");
      assertFalse(request.toString().contains("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o"));
      assertFalse(request.toString().contains("粤B888888"));
      assertEquals(result.getAppid(), "wx8888888888888888");
    }
  }

  @Test
  public void queryOrderByOutTradeNoWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{"
      + "\"appid\":\"wx8888888888888888\","
      + "\"mchid\":\"1900000109\","
      + "\"out_trade_no\":\"1217752501201407033233368018\","
      + "\"transaction_id\":\"4200000001202609031234567890\","
      + "\"contract_no\":\"2045011120563805041758214605\","
      + "\"trade_type\":\"PAP\","
      + "\"trade_state\":\"SUCCESS\","
      + "\"payer\":{\"openid\":\"oUpF8uMuAJO_M2pxb1Q9zNjWeS6o\"},"
      + "\"amount\":{\"total\":100,\"currency\":\"CNY\"},"
      + "\"scene_info\":{\"mobile_plus_info\":{\"plate_number\":\"粤B888888\",\"plate_color\":\"BLUE\",\"car_type\":\"CAR\"}}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      MobilePlusOrderQueryResult result = service.getMobilePlusService()
        .queryOrderByOutTradeNo("1217752501201407033233368018");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mobileplus/orders/out-trade-no/1217752501201407033233368018");
      assertEquals(result.getTradeState(), "SUCCESS");
      assertEquals(result.getAmount().getTotal(), Long.valueOf(100L));
      assertEquals(result.getSceneInfo().getMobilePlusInfo().getPlateNumber(), "粤B888888");
      assertFalse(result.toString().contains("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o"));
      assertFalse(result.toString().contains("粤B888888"));
    }
  }

  @Test
  public void parseContractNotifyVerifiesAndDecryptsBothMchIdFormatsAndMasksSensitiveFields() throws Exception {
    String publicKeyId = "PUB_KEY_ID_MOBILEPLUS_TEST";
    String apiV3Key = "0123456789abcdef0123456789abcdef";
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject plain = new JsonObject();
    plain.addProperty("mch_id", "1900000109");
    plain.addProperty("sub_mchid", "1900000110");
    plain.addProperty("appid", "wx8888888888888888");
    plain.addProperty("sub_appid", "wx9999999999999999");
    plain.addProperty("openid", "mp_contract_openid_secret");
    plain.addProperty("sub_openid", "mp_contract_sub_openid_secret");
    plain.addProperty("plan_id", "101164396123311331");
    plain.addProperty("contract_id", "2045011120563805041758214605");
    plain.addProperty("contract_code", "20190806125346");
    plain.addProperty("change_type", "ADD");
    plain.addProperty("operate_time", "2026-09-03T10:00:00+08:00");
    plain.addProperty("plate_number", "粤B88888");
    plain.addProperty("plate_color", "1");

    String nonce = "123456789012";
    String aad = "entrust";
    String ciphertext = encryptAesGcm(plain.toString(), aad, nonce, apiV3Key);
    String notifyBody = buildNotifyJson("ENTRUST.SIGN", "entrust", ciphertext, nonce, aad);
    SignatureHeader header = signNotify(notifyBody, wechatPayPair.getPrivate(), publicKeyId);
    SignatureHeader badHeader = signNotify(notifyBody, wrongPair.getPrivate(), publicKeyId);

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      configureNotifyVerifier(service, wechatPayPair, publicKeyId, apiV3Key);
      MobilePlusContractNotifyResult parsed = service.getMobilePlusService()
        .parseContractNotifyResult(notifyBody, header);

      assertNotNull(parsed.getResult());
      assertEquals(parsed.getResult().getMchid(), "1900000109");
      assertEquals(parsed.getResult().getSubMchid(), "1900000110");
      assertEquals(parsed.getResult().getChangeType(), "ADD");
      assertEquals(parsed.getResult().getOpenid(), "mp_contract_openid_secret");
      assertEquals(parsed.getResult().getSubOpenid(), "mp_contract_sub_openid_secret");
      assertEquals(parsed.getResult().getPlateNumber(), "粤B88888");
      assertFalse(parsed.toString().contains("mp_contract_openid_secret"));
      assertFalse(parsed.toString().contains("mp_contract_sub_openid_secret"));
      assertFalse(parsed.toString().contains("粤B88888"));
      assertFalse(parsed.toString().contains(ciphertext));

      assertThrows(WxPayException.class,
        () -> service.getMobilePlusService().parseContractNotifyResult(notifyBody, badHeader));

      byte[] rawCipher = Base64.getDecoder().decode(ciphertext);
      rawCipher[0] ^= 0x01;
      String tamperedBody = buildNotifyJson("ENTRUST.SIGN", "entrust",
        Base64.getEncoder().encodeToString(rawCipher), nonce, aad);
      SignatureHeader tamperedHeader = signNotify(tamperedBody, wechatPayPair.getPrivate(), publicKeyId);
      assertThrows(WxPayException.class,
        () -> service.getMobilePlusService().parseContractNotifyResult(tamperedBody, tamperedHeader));
    }
  }

  @Test
  public void parseOrderNotifyVerifiesAndDecryptsAndMasksSensitiveFields() throws Exception {
    String publicKeyId = "PUB_KEY_ID_MOBILEPLUS_TEST";
    String apiV3Key = "0123456789abcdef0123456789abcdef";
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject payer = new JsonObject();
    payer.addProperty("openid", "mp_order_openid_secret");
    payer.addProperty("sub_openid", "mp_order_sub_openid_secret");

    JsonObject amount = new JsonObject();
    amount.addProperty("total", 1200);
    amount.addProperty("payer_total", 1000);
    amount.addProperty("currency", "CNY");
    amount.addProperty("discount_total", 200);

    JsonObject deviceInfo = new JsonObject();
    deviceInfo.addProperty("device_id", "GATE_001");
    deviceInfo.addProperty("device_ip", "192.168.10.25");

    JsonObject promo = new JsonObject();
    promo.addProperty("promotion_id", "promo_1");
    promo.addProperty("name", "ETC立减");
    promo.addProperty("scope", "GLOBAL");
    promo.addProperty("type", "CASH");
    promo.addProperty("amount", 200);
    promo.addProperty("activity_id", "act_1");
    promo.addProperty("wxpay_contribute", 200);
    promo.addProperty("merchant_contribute", 0);
    promo.addProperty("other_contribute", 0);
    JsonArray promos = new JsonArray();
    promos.add(promo);

    JsonObject plain = new JsonObject();
    plain.addProperty("mchid", "10000100");
    plain.addProperty("sub_mchid", "1900000109");
    plain.addProperty("appid", "wx2421b1c4370ec43b");
    plain.addProperty("sub_appid", "wx2421b1c4370ec999");
    plain.addProperty("out_trade_no", "20150806125346");
    plain.addProperty("transaction_id", "4200000001201508061234567890");
    plain.addProperty("attach", "高速通行费");
    plain.addProperty("trade_type", "AUTH");
    plain.addProperty("trade_state", "SUCCESS");
    plain.addProperty("trade_state_desc", "支付成功");
    plain.addProperty("bank_type", "CMC_SECRET_BANK");
    plain.addProperty("success_time", "2026-09-03T10:43:39+08:00");
    plain.add("payer", payer);
    plain.add("amount", amount);
    plain.add("device_info", deviceInfo);
    plain.add("promotion_detail", promos);

    String nonce = "123456789012";
    String aad = "transaction";
    String ciphertext = encryptAesGcm(plain.toString(), aad, nonce, apiV3Key);
    String notifyBody = buildNotifyJson("TRANSACTION.INDUSTRY_SUCCESS", "transaction", ciphertext, nonce, aad);
    SignatureHeader header = signNotify(notifyBody, wechatPayPair.getPrivate(), publicKeyId);
    SignatureHeader badHeader = signNotify(notifyBody, wrongPair.getPrivate(), publicKeyId);

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      configureNotifyVerifier(service, wechatPayPair, publicKeyId, apiV3Key);
      MobilePlusOrderNotifyResult parsed = service.getMobilePlusService()
        .parseOrderNotifyResult(notifyBody, header);

      assertNotNull(parsed.getResult());
      assertEquals(parsed.getResult().getOutTradeNo(), "20150806125346");
      assertEquals(parsed.getResult().getAmount().getDiscountTotal(), Integer.valueOf(200));
      assertEquals(parsed.getResult().getDeviceInfo().getDeviceIp(), "192.168.10.25");
      assertEquals(parsed.getResult().getPromotionDetail().get(0).getPromotionId(), "promo_1");
      assertEquals(parsed.getResult().getPayer().getSubOpenid(), "mp_order_sub_openid_secret");

      assertFalse(parsed.toString().contains("mp_order_openid_secret"));
      assertFalse(parsed.toString().contains("mp_order_sub_openid_secret"));
      assertFalse(parsed.toString().contains("CMC_SECRET_BANK"));
      assertFalse(parsed.toString().contains("192.168.10.25"));
      assertFalse(parsed.toString().contains(ciphertext));

      assertThrows(WxPayException.class,
        () -> service.getMobilePlusService().parseOrderNotifyResult(notifyBody, badHeader));
    }
  }

  private static void configureNotifyVerifier(WxPayService service, KeyPair wechatPayPair,
                                              String publicKeyId, String apiV3Key) {
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(apiV3Key);
    config.setPublicKeyId(publicKeyId);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), publicKeyId));
    service.setConfig(config);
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
    notify.addProperty("id", "EV-MP-001");
    notify.addProperty("create_time", "2026-09-03T10:00:00+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", eventType);
    notify.addProperty("summary", "回调通知");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey, String publicKeyId) throws Exception {
    String timestamp = "1756864800";
    String signNonce = "nonce-mp-123";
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

  protected static void configureMock(WxPayService service, String respJson,
                                      AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                                      AtomicReference<String> bodyRef) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("PUB_KEY_ID_TEST");
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        methodRef.set(request.getRequestLine().getMethod());
        uriRef.set(request.getRequestLine().getUri());
        if (request instanceof HttpEntityEnclosingRequest) {
          bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
        }
        return new JsonResponse(200, respJson);
      }

      @Override
      public void close() {
      }

      @Override
      public org.apache.http.params.HttpParams getParams() {
        return null;
      }

      @Override
      public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
        return null;
      }
    });
    service.setConfig(config);
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(HttpVersion.HTTP_1_1, statusCode, "OK");
      setHeader("Content-Type", "application/json; charset=UTF-8");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
    }

    @Override
    public Locale getLocale() {
      return Locale.CHINA;
    }

    @Override
    public void close() {
    }
  }
}
