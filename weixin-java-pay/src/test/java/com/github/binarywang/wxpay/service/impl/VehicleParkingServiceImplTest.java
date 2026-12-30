package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.VehicleParkingNotifyResult;
import com.github.binarywang.wxpay.bean.notify.VehicleTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.parking.ParkingCreateRequest;
import com.github.binarywang.wxpay.bean.parking.ParkingCreateResult;
import com.github.binarywang.wxpay.bean.parking.ParkingTransactionRequest;
import com.github.binarywang.wxpay.bean.parking.ParkingTransactionResult;
import com.github.binarywang.wxpay.bean.parking.PlateServiceQueryRequest;
import com.github.binarywang.wxpay.bean.parking.PlateServiceResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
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
import java.security.Signature;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 微信支付分停车服务单元测试.
 */
public class VehicleParkingServiceImplTest {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_0123456789ABCDEF";
  private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void createParkingSendsExpectedPayloadAndParsesResult() throws Exception {
    String respJson = "{"
      + "\"id\":\"5K8264ILTKCH16CQ250\","
      + "\"out_parking_no\":\"1231243\","
      + "\"plate_number\":\"粤B888888\","
      + "\"plate_color\":\"BLUE\","
      + "\"start_time\":\"2017-08-26T10:43:39+08:00\","
      + "\"parking_name\":\"欢乐海岸停车场\","
      + "\"free_duration\":3600,"
      + "\"state\":\"NORMAL\""
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      configureMockHttpClient(service, 200, respJson, methodRef, uriRef, bodyRef);

      ParkingCreateRequest request = ParkingCreateRequest.newBuilder()
        .outParkingNo("1231243")
        .plateNumber("粤B888888")
        .plateColor("BLUE")
        .notifyUrl("https://www.weixin.qq.com/wxpay/pay.php")
        .startTime("2017-08-26T10:43:39+08:00")
        .parkingName("欢乐海岸停车场")
        .freeDuration(3600L)
        .build();

      ParkingCreateResult result = service.getVehicleParkingService().createParking(request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/vehicle/parking/parkings");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("out_parking_no").getAsString(), "1231243");
      assertEquals(reqJson.get("plate_number").getAsString(), "粤B888888");
      assertEquals(reqJson.get("plate_color").getAsString(), "BLUE");
      assertEquals(reqJson.get("free_duration").getAsLong(), 3600L);

      assertEquals(result.getId(), "5K8264ILTKCH16CQ250");
      assertEquals(result.getState(), "NORMAL");
      assertEquals(result.getFreeDuration(), Long.valueOf(3600L));
    }
  }

  @Test
  public void createParkingRejectsInvalidParams() {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    ParkingCreateRequest badColor = validParkingCreateRequest().setPlateColor("PURPLE");
    try {
      service.getVehicleParkingService().createParking(badColor);
      fail("非法车牌颜色应拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }

    ParkingCreateRequest badNotifyUrl = validParkingCreateRequest().setNotifyUrl("http://example.com/notify");
    try {
      service.getVehicleParkingService().createParking(badNotifyUrl);
      fail("非 HTTPS 回调地址应拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }
  }

  @Test
  public void parseParkingNotifyResultVerifiesAndDecrypts() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(API_V3_KEY);
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    service.setConfig(config);

    JsonObject plain = new JsonObject();
    plain.addProperty("sp_mchid", "10000100");
    plain.addProperty("sub_mchid", "1230000109");
    plain.addProperty("parking_id", "5K8264ILTKCH16CQ250");
    plain.addProperty("out_parking_no", "1212313");
    plain.addProperty("plate_number", "粤B888888");
    plain.addProperty("plate_color", "BLUE");
    plain.addProperty("start_time", "2017-08-26T10:43:39+08:00");
    plain.addProperty("parking_name", "欢乐海岸停车场");
    plain.addProperty("free_duration", 3600);
    plain.addProperty("parking_state", "BLOCKED");
    plain.addProperty("blocked_state_description", "PAUSE");
    plain.addProperty("state_update_time", "2015-05-20T13:29:35.120+08:00");

    String notifyBody = buildEncryptedNotifyBody("VEHICLE.PARKING_CHANGE", "parking", plain.toString());
    SignatureHeader header = signNotify(notifyBody, wechatPayPair);

    VehicleParkingNotifyResult result = service.getVehicleParkingService().parseParkingNotifyResult(notifyBody, header);
    assertEquals(result.getResult().getSpMchid(), "10000100");
    assertEquals(result.getResult().getSubMchid(), "1230000109");
    assertEquals(result.getResult().getParkingId(), "5K8264ILTKCH16CQ250");
    assertEquals(result.getResult().getParkingState(), "BLOCKED");
    assertEquals(result.getResult().getBlockedStateDescription(), "PAUSE");
    assertFalse(result.toString().contains("粤B888888"));
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientRejectsVehicleParkingService() {
    new WxPayServiceJoddHttpImpl().getVehicleParkingService();
  }

  @Test
  public void findPlateServiceEncodesQueryAndParsesResult() throws Exception {
    String respJson = "{"
      + "\"plate_number\":\"粤B888888\","
      + "\"plate_color\":\"BLUE\","
      + "\"service_open_time\":\"2017-08-26T10:43:39+08:00\","
      + "\"openid\":\"oUpF8uMuAJOM2pxb1Q\","
      + "\"service_state\":\"NORMAL\""
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      configureMockHttpClient(service, 200, respJson, methodRef, uriRef, bodyRef);
      service.getConfig().setAppId("wxcbda96de0b165486");

      PlateServiceResult result = service.getVehicleParkingService().findPlateService(
        PlateServiceQueryRequest.newBuilder()
          .plateNumber("粤B888888")
          .plateColor("BLUE")
          .openid("oUpF8uMuAJOM2pxb1Q")
          .build());

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/vehicle/parking/services/find"
        + "?appid=wxcbda96de0b165486&plate_number=%E7%B2%A4B888888&plate_color=BLUE&openid=oUpF8uMuAJOM2pxb1Q");
      assertEquals(result.getServiceState(), "NORMAL");
      assertEquals(result.getPlateNumber(), "粤B888888");
      assertEquals(result.getServiceOpenTime(), "2017-08-26T10:43:39+08:00");
    }
  }

  @Test
  public void createTransactionSendsExpectedPayloadAndParsesResult() throws Exception {
    String respJson = "{"
      + "\"appid\":\"wxcbda96de0b165486\","
      + "\"sp_mchid\":\"1230000109\","
      + "\"description\":\"停车场扣费\","
      + "\"create_time\":\"2017-08-26T10:43:39+08:00\","
      + "\"out_trade_no\":\"20150806125346\","
      + "\"transaction_id\":\"1009660380201506130728806387\","
      + "\"trade_state\":\"ACCEPTED\","
      + "\"trade_scene\":\"PARKING\","
      + "\"payer\":{\"openid\":\"oUpF8uMuAJOM2pxb1Q\"},"
      + "\"amount\":{\"total\":888,\"currency\":\"CNY\",\"payer_total\":888,\"discount_total\":0},"
      + "\"parking_info\":{\"parking_id\":\"5K8264ILTKCH16CQ250\",\"plate_number\":\"粤B888888\","
      + "\"plate_color\":\"BLUE\",\"start_time\":\"2017-08-26T10:43:39+08:00\","
      + "\"end_time\":\"2017-08-26T11:43:39+08:00\",\"parking_name\":\"欢乐海岸停车场\","
      + "\"charging_duration\":3600,\"device_id\":\"12313\"}"
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      configureMockHttpClient(service, 200, respJson, methodRef, uriRef, bodyRef);
      service.getConfig().setAppId("wxcbda96de0b165486");

      ParkingTransactionRequest request = ParkingTransactionRequest.newBuilder()
        .description("停车场扣费")
        .attach("深圳分店")
        .outTradeNo("20150806125346")
        .tradeScene("PARKING")
        .notifyUrl("https://www.weixin.qq.com/wxpay/pay.php")
        .profitSharing("Y")
        .amount(ParkingTransactionRequest.Amount.newBuilder().total(888L).currency("CNY").build())
        .parkingInfo(ParkingTransactionRequest.ParkingInfo.newBuilder()
          .parkingId("5K8264ILTKCH16CQ250")
          .plateNumber("粤B888888")
          .plateColor("BLUE")
          .startTime("2017-08-26T10:43:39+08:00")
          .endTime("2017-08-26T11:43:39+08:00")
          .parkingName("欢乐海岸停车场")
          .chargingDuration(3600L)
          .deviceId("12313")
          .build())
        .build();

      ParkingTransactionResult result = service.getVehicleParkingService().createTransaction(request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/vehicle/transactions/parking");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("appid").getAsString(), "wxcbda96de0b165486");
      assertEquals(reqJson.getAsJsonObject("amount").get("total").getAsLong(), 888L);
      assertEquals(reqJson.getAsJsonObject("parking_info").get("parking_id").getAsString(), "5K8264ILTKCH16CQ250");
      assertNull(request.getAppid());

      assertEquals(result.getTradeState(), "ACCEPTED");
      assertEquals(result.getAmount().getTotal(), Long.valueOf(888L));
      assertEquals(result.getPayer().getOpenid(), "oUpF8uMuAJOM2pxb1Q");
    }
  }

  @Test
  public void queryTransactionByOutTradeNoAndParseTransactionNotify() throws Exception {
    String respJson = "{"
      + "\"appid\":\"wxcbda96de0b165486\","
      + "\"sp_mchid\":\"1230000109\","
      + "\"description\":\"停车场扣费\","
      + "\"create_time\":\"2017-08-26T10:43:39+08:00\","
      + "\"out_trade_no\":\"20150806125346\","
      + "\"transaction_id\":\"1009660380201506130728806387\","
      + "\"trade_state\":\"SUCCESS\","
      + "\"user_repaid\":\"Y\","
      + "\"bank_type\":\"BPA\","
      + "\"trade_scene\":\"PARKING\","
      + "\"payer\":{\"openid\":\"oUpF8uMuAJOM2pxb1Q\"},"
      + "\"amount\":{\"total\":888,\"currency\":\"CNY\",\"payer_total\":883,\"discount_total\":5},"
      + "\"promotion_detail\":[{\"coupon_id\":\"109519\",\"name\":\"单品惠-6\",\"scope\":\"SINGLE\","
      + "\"type\":\"CASH\",\"stock_id\":\"931386\",\"amount\":5,\"wechatpay_contribute\":1,"
      + "\"merchant_contribute\":1,\"other_contribute\":0,\"currency\":\"CNY\"}]"
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      configureMockHttpClient(service, 200, respJson, methodRef, uriRef, bodyRef);

      ParkingTransactionResult result = service.getVehicleParkingService().queryTransactionByOutTradeNo("20150806125346");
      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/vehicle/transactions/out-trade-no/20150806125346");
      assertEquals(result.getTradeState(), "SUCCESS");
      assertEquals(result.getUserRepaid(), "Y");
      assertEquals(result.getPromotionDetail().get(0).getCouponId(), "109519");
      assertEquals(result.getPromotionDetail().get(0).getStockId(), "931386");
    }

    KeyPair wechatPayPair = generateRsaKeyPair();
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(API_V3_KEY);
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    service.setConfig(config);

    String notifyJson = "{"
      + "\"appid\":\"wxcbda96de0b165486\","
      + "\"sub_appid\":\"wxd678efh567hg6797\","
      + "\"sp_mchid\":\"1230000109\","
      + "\"sub_mchid\":\"10000109\","
      + "\"description\":\"停车场扣费\","
      + "\"create_time\":\"2017-08-26T10:43:39+08:00\","
      + "\"out_trade_no\":\"20150806125346\","
      + "\"transaction_id\":\"1009660380201506130728806387\","
      + "\"trade_state\":\"SUCCESS\","
      + "\"user_repaid\":\"Y\","
      + "\"bank_type\":\"BPA\","
      + "\"trade_scene\":\"PARKING\","
      + "\"payer\":{\"openid\":\"oUpF8uMuAJOM2pxb1Q\",\"sub_openid\":\"oSubOpenId123\"},"
      + "\"amount\":{\"total\":888,\"currency\":\"CNY\",\"payer_total\":883,\"discount_total\":5},"
      + "\"parking_info\":{\"parking_id\":\"5K8264ILTKCH16CQ250\",\"plate_number\":\"粤B888888\",\"plate_color\":\"BLUE\"}"
      + "}";

    String notifyBody = buildEncryptedNotifyBody("TRANSACTION.PAY_BACK", "transaction", notifyJson);
    SignatureHeader header = signNotify(notifyBody, wechatPayPair);
    VehicleTransactionNotifyResult notifyResult = service.getVehicleParkingService().parseTransactionNotifyResult(notifyBody, header);
    assertEquals(notifyResult.getRawData().getEventType(), "TRANSACTION.PAY_BACK");
    assertEquals(notifyResult.getResult().getSubAppid(), "wxd678efh567hg6797");
    assertEquals(notifyResult.getResult().getSubMchid(), "10000109");
    assertEquals(notifyResult.getResult().getPayer().getSubOpenid(), "oSubOpenId123");
    assertEquals(notifyResult.getResult().getTransactionId(), "1009660380201506130728806387");
    assertEquals(notifyResult.getResult().getAmount().getPayerTotal(), Long.valueOf(883L));
    assertFalse(notifyResult.toString().contains("oUpF8uMuAJOM2pxb1Q"));
    assertFalse(notifyResult.toString().contains("oSubOpenId123"));
    assertFalse(notifyResult.toString().contains("粤B888888"));
    assertFalse(notifyResult.toString().contains("BPA"));
  }

  private static ParkingCreateRequest validParkingCreateRequest() {
    return ParkingCreateRequest.newBuilder()
      .outParkingNo("1231243")
      .plateNumber("粤B888888")
      .plateColor("BLUE")
      .notifyUrl("https://www.weixin.qq.com/wxpay/pay.php")
      .startTime("2017-08-26T10:43:39+08:00")
      .parkingName("欢乐海岸停车场")
      .freeDuration(3600L)
      .build();
  }

  protected static void configureMockHttpClient(WxPayService service, int statusCode, String respJson,
                                                AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                                                AtomicReference<String> bodyRef) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        methodRef.set(request.getRequestLine().getMethod());
        uriRef.set(request.getRequestLine().getUri());
        if (request instanceof HttpEntityEnclosingRequest) {
          bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
        }
        return new JsonResponse(statusCode, respJson);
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

  protected static String buildEncryptedNotifyBody(String eventType, String originalType, String plaintext) throws Exception {
    String nonce = "123456789012";
    String associatedData = originalType;
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    SecretKeySpec keySpec = new SecretKeySpec(API_V3_KEY.getBytes(StandardCharsets.UTF_8), "AES");
    GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
    cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec);
    cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
    String ciphertext = Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));

    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", originalType);

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-2018022511223320873");
    notify.addProperty("create_time", "2015-05-20T13:29:35+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", eventType);
    notify.addProperty("summary", "通知");
    notify.add("resource", resource);
    return notify.toString();
  }

  protected static SignatureHeader signNotify(String notifyBody, KeyPair keyPair) throws Exception {
    String timestamp = "1747718975";
    String signNonce = "nonce-123";
    String signMessage = timestamp + "\n" + signNonce + "\n" + notifyBody + "\n";
    Signature sig = Signature.getInstance("SHA256withRSA");
    sig.initSign(keyPair.getPrivate());
    sig.update(signMessage.getBytes(StandardCharsets.UTF_8));
    return SignatureHeader.builder()
      .serial(PUBLIC_KEY_ID)
      .timeStamp(timestamp)
      .nonce(signNonce)
      .signature(Base64.getEncoder().encodeToString(sig.sign()))
      .build();
  }

  protected static KeyPair generateRsaKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(new ProtocolVersion("HTTP", 1, 1), statusCode, "OK");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
      setHeader("Content-Type", "application/json; charset=UTF-8");
    }

    @Override
    public void close() {
    }
  }
}
