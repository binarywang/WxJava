package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationListResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationSubmitRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationSubmitResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationWithdrawResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingChargingRule;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingEntrySyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingEntrySyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExitSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExitSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExtPaymentSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExtPaymentSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingFeeQueryRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingFeeQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingLotInfo;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingLotQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingPaymentSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingPaymentSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingQueryTransInfoNotifyResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingQueryTransInfoReply;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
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
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertThrows;

/**
 * 停车缴费提醒服务离线单元测试.
 */
public class ParkingReminderServiceImplTest {

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientThrowsUnsupportedOperationException() {
    new WxPayServiceJoddHttpImpl().getParkingReminderService();
  }

  @Test
  public void submitApplicationWorksAcrossHttpClientsAndExcludesPhoneNumberToString() throws Exception {
    String respJson = "{\"parking_lot_audit_no\":\"PLA202604230001\"}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      ParkingLotInfo lot = ParkingLotInfo.newBuilder()
        .parkingLotName("阳光海岸停车场")
        .outParkingLotId("OUT_LOT_001")
        .parkingLotAddress("深圳市南山区科技园1号")
        .longitude("113.934567")
        .latitude("22.541234")
        .parkingLotType("PARKING_LOT_TYPE_BUSINESS_DISTRICT")
        .phoneNumber("4008889999")
        .paymentMiniProgAppid("wx1234567890abcdef")
        .paymentPath("pages/pay/index")
        .chargingRule(ParkingChargingRule.newBuilder()
          .ruleType("CHARGING_RULE_FIXED_INTERVAL")
          .freeEntryDuration(15L)
          .fixedIntervalRule(Collections.singletonList(ParkingChargingRule.FixedIntervalRule.newBuilder()
            .dayType("DAY_TYPE_ALL_DAY")
            .firstDuration(60L)
            .firstAmount(500L)
            .intervalDuration(30L)
            .intervalAmount(200L)
            .build()))
          .build())
        .build();
      ParkingApplicationSubmitRequest request = ParkingApplicationSubmitRequest.newBuilder()
        .parkingLot(lot)
        .build();

      ParkingApplicationSubmitResult result = service.getParkingReminderService().submitApplication(request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/parking/reminders/application");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.getAsJsonObject("parking_lot").get("out_parking_lot_id").getAsString(), "OUT_LOT_001");
      assertEquals(reqJson.getAsJsonObject("parking_lot").get("phone_number").getAsString(), "4008889999");
      assertFalse(lot.toString().contains("4008889999"));
      assertEquals(result.getParkingLotAuditNo(), "PLA202604230001");
    }
  }

  @Test
  public void queryApplicationWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"wx_parking_lot_id\":\"WX_LOT_001\","
      + "\"application\":{"
      + "\"parking_lot_audit_no\":\"PLA202604230001\","
      + "\"audit_status\":\"AUDIT_STATUS_APPROVED\","
      + "\"submit_time\":1719128975,"
      + "\"parking_lot\":{\"parking_lot_name\":\"阳光海岸停车场\",\"out_parking_lot_id\":\"OUT_LOT_001\",\"phone_number\":\"4008889999\"},"
      + "\"audit_comment\":{\"recommendation\":\"通过\",\"fields\":[{\"field\":\"parking_lot_name\",\"comment\":\"ok\"}]}"
      + "}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      ParkingApplicationQueryResult result = service.getParkingReminderService()
        .queryApplication("PLA202604230001", "OUT_LOT_001");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/parking/reminders/application/query?parking_lot_audit_no=PLA202604230001&out_parking_lot_id=OUT_LOT_001");
      assertEquals(result.getWxParkingLotId(), "WX_LOT_001");
      assertEquals(result.getApplication().getAuditStatus(), "AUDIT_STATUS_APPROVED");
      assertEquals(result.getApplication().getAuditComment().getRecommendation(), "通过");
      assertFalse(result.toString().contains("4008889999"));
    }
  }

  @Test
  public void listApplicationsWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"wx_parking_lot_id\":\"WX_LOT_001\","
      + "\"application_list\":[{\"parking_lot_audit_no\":\"PLA202604230001\",\"audit_status\":\"AUDIT_STATUS_PENDING\"}]"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      ParkingApplicationListResult result = service.getParkingReminderService()
        .listApplications("OUT_LOT_001", 0L, 10L);
      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/parking/reminders/applications?out_parking_lot_id=OUT_LOT_001&offset=0&limit=10");
      assertEquals(result.getWxParkingLotId(), "WX_LOT_001");
      assertEquals(result.getApplicationList().size(), 1);
      assertEquals(result.getApplicationList().get(0).getParkingLotAuditNo(), "PLA202604230001");

      service.getParkingReminderService().listApplications("OUT_LOT_001", null, null);
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/parking/reminders/applications?out_parking_lot_id=OUT_LOT_001");
    }
  }

  @Test
  public void withdrawApplicationWorksAcrossHttpClients() throws Exception {
    String respJson = "{}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      ParkingApplicationWithdrawResult result = service.getParkingReminderService()
        .withdrawApplication("PLA202604230001", "OUT_LOT_001");
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/parking/reminders/application/withdraw");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("parking_lot_audit_no").getAsString(), "PLA202604230001");
      assertEquals(reqJson.get("out_parking_lot_id").getAsString(), "OUT_LOT_001");
      assertEquals(result.getCode(), null);
    }
  }

  @Test
  public void syncEntryWorksAcrossHttpClientsAndExcludesPlateNumberToString() throws Exception {
    String respJson = "{\"serial_number\":\"WX202604230001\"}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      ParkingEntrySyncRequest request = ParkingEntrySyncRequest.newBuilder()
        .outSerialNumber("SERIAL_001")
        .parkingId("WX_LOT_001")
        .plateNumber("粤B12345")
        .enterTimestamp(1719128975L)
        .plateColor("PLATE_COLOR_BLUE")
        .carType("PLATE_TYPE_TEMPORARY")
        .vehicleType("VEHICLE_TYPE_SMALL")
        .entranceNumber("A01")
        .entranceName("北门入口")
        .discountTemplateId(Collections.singletonList(101L))
        .build();

      ParkingEntrySyncResult result = service.getParkingReminderService().syncEntry(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/parking/reminders/entry");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("plate_number").getAsString(), "粤B12345");
      assertEquals(reqJson.get("enter_timestamp").getAsLong(), 1719128975L);
      assertFalse(request.toString().contains("粤B12345"));
      assertEquals(result.getSerialNumber(), "WX202604230001");
    }
  }

  @Test
  public void syncExitWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      ParkingExitSyncRequest request = ParkingExitSyncRequest.newBuilder()
        .outSerialNumber("SERIAL_001")
        .exitTimestamp(1719132575L)
        .plateNumber("粤B12345")
        .plateColor("PLATE_COLOR_BLUE")
        .parkingId("WX_LOT_001")
        .payState("PAY_STATUS_PAID")
        .payType("PAY_TYPE_WXPAY")
        .outTradeNo("TRADE_001")
        .totalAmount(500L)
        .paidAmount(500L)
        .openid("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
        .payChannel("PAY_CHANNEL_WECHAT_PAY_NOTIF")
        .payTime(1719132500L)
        .token("ANTI_FAKE_TOKEN_SECRET")
        .wxTradeNo("4200000001")
        .build();

      ParkingExitSyncResult result = service.getParkingReminderService().syncExit(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/parking/reminders/exit");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("exit_timestamp").getAsLong(), 1719132575L);
      assertEquals(reqJson.get("token").getAsString(), "ANTI_FAKE_TOKEN_SECRET");
      assertFalse(request.toString().contains("粤B12345"));
      assertFalse(request.toString().contains("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o"));
      assertFalse(request.toString().contains("ANTI_FAKE_TOKEN_SECRET"));
      assertEquals(result.getCode(), null);
    }
  }

  @Test
  public void syncPaymentWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      ParkingPaymentSyncRequest request = ParkingPaymentSyncRequest.newBuilder()
        .outSerialNumber("SERIAL_001")
        .plateNumber("粤B12345")
        .parkingId("WX_LOT_001")
        .parkingState("PARKING_STATUS_PARKING")
        .payType("PAY_TYPE_WXPAY")
        .openid("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
        .subMchid("1900000109")
        .totalAmount(500L)
        .paidAmount(500L)
        .outTradeNo("TRADE_001")
        .payChannel("PAY_CHANNEL_WECHAT_PAY_NOTIF")
        .payTime(1719132500L)
        .token("ANTI_FAKE_TOKEN_SECRET")
        .wxTradeNo("4200000001")
        .build();

      ParkingPaymentSyncResult result = service.getParkingReminderService().syncPayment(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/parking/reminders/payment");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("parking_state").getAsString(), "PARKING_STATUS_PARKING");
      assertEquals(reqJson.get("sub_mchid").getAsString(), "1900000109");
      assertFalse(request.toString().contains("粤B12345"));
      assertFalse(request.toString().contains("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o"));
      assertFalse(request.toString().contains("ANTI_FAKE_TOKEN_SECRET"));
      assertEquals(result.getCode(), null);
    }
  }

  @Test
  public void syncExtPaymentWorksAcrossHttpClients() throws Exception {
    String respJson = "{}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      ParkingExtPaymentSyncRequest request = ParkingExtPaymentSyncRequest.newBuilder()
        .outTradeNo("EXT_TRADE_001")
        .feeItems(Collections.singletonList(ParkingExtPaymentSyncRequest.FeeItem.newBuilder()
          .feeType("EXT_PARKING_PAYMENT_FEE_TYPE_MONTHLY")
          .amount(30000L)
          .build()))
        .payTime(1719132500L)
        .wxParkingLotId("WX_LOT_001")
        .wxTradeNo("4200000002")
        .build();

      ParkingExtPaymentSyncResult result = service.getParkingReminderService().syncExtPayment(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/parking/reminders/ext-payment");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("out_trade_no").getAsString(), "EXT_TRADE_001");
      assertEquals(reqJson.getAsJsonArray("fee_items").get(0).getAsJsonObject().get("fee_type").getAsString(),
        "EXT_PARKING_PAYMENT_FEE_TYPE_MONTHLY");
      assertEquals(result.getCode(), null);
    }
  }

  @Test
  public void queryParkingLotWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"wx_parking_lot_id\":\"WX_LOT_001\","
      + "\"out_parking_lot_id\":\"OUT_LOT_001\","
      + "\"parking_lot_name\":\"阳光海岸停车场\","
      + "\"payment_mini_prog_path\":\"pages/pay/index\","
      + "\"enabled_state\":\"ENABLED_STATE_ENABLED\""
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      ParkingLotQueryResult byOut = service.getParkingReminderService().queryParkingLot("OUT_LOT_001", null);
      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/parking/reminders/parking-lot?out_parking_lot_id=OUT_LOT_001");
      assertEquals(byOut.getWxParkingLotId(), "WX_LOT_001");
      assertEquals(byOut.getPaymentMiniProgPath(), "pages/pay/index");
      assertEquals(byOut.getEnabledState(), "ENABLED_STATE_ENABLED");

      service.getParkingReminderService().queryParkingLot(null, "WX_LOT_001");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/parking/reminders/parking-lot?wx_parking_lot_id=WX_LOT_001");
    }
  }

  @Test
  public void queryParkingFeeWorksAcrossHttpClientsAndExcludesPlateNumberToString() throws Exception {
    String respJson = "{"
      + "\"total_amount\":1000,"
      + "\"parking_timestamp\":1719128975,"
      + "\"parking_state\":\"PARKING_STATE_ENTERED\","
      + "\"pay_state\":\"PAY_STATUS_UNPAID\","
      + "\"allowed_exit_timestamp\":1719132575,"
      + "\"next_raise_price\":200,"
      + "\"next_raise_timestamp\":1719134375,"
      + "\"payable_amount\":1000,"
      + "\"paid_amount\":0"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      ParkingFeeQueryRequest request = ParkingFeeQueryRequest.newBuilder()
        .outSerialNumber("SERIAL_001")
        .plateNumber("粤B12345")
        .outParkingId("OUT_LOT_001")
        .build();

      ParkingFeeQueryResult result = service.getParkingReminderService().queryParkingFee(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/parking/reminders/parking-fee");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("out_serial_number").getAsString(), "SERIAL_001");
      assertEquals(reqJson.get("out_parking_id").getAsString(), "OUT_LOT_001");
      assertFalse(request.toString().contains("粤B12345"));
      assertEquals(result.getTotalAmount(), Long.valueOf(1000L));
      assertEquals(result.getParkingState(), "PARKING_STATE_ENTERED");
      assertEquals(result.getPayableAmount(), Long.valueOf(1000L));
    }
  }

  @Test
  public void parseQueryTransInfoNotifyVerifiesAndDecryptsAndSerializesReply() throws Exception {
    String publicKeyId = "PUB_KEY_ID_PARKING_QUERY_TEST";
    String apiV3Key = "0123456789abcdef0123456789abcdef";
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject plain = new JsonObject();
    plain.addProperty("out_serial_number", "PARK20260423001");
    plain.addProperty("plate_number", "粤B12345");
    plain.addProperty("out_parking_id", "lot_sz_tencent_001");

    String nonce = "123456789012";
    String aad = "parking_fee";
    String ciphertext = encryptAesGcm(plain.toString(), aad, nonce, apiV3Key);

    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", aad);
    resource.addProperty("original_type", "parking_fee");

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-PK-001");
    notify.addProperty("create_time", "2026-04-23T12:00:00+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", "PARKING_FEE.QUERY_TRANS_INFO");
    notify.addProperty("summary", "商户查费回调");
    notify.add("resource", resource);
    String notifyBody = notify.toString();

    SignatureHeader header = signNotify(notifyBody, wechatPayPair.getPrivate(), publicKeyId);
    SignatureHeader badHeader = signNotify(notifyBody, wrongPair.getPrivate(), publicKeyId);

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      WxPayConfig config = new WxPayConfig();
      config.setApiV3Key(apiV3Key);
      config.setPublicKeyId(publicKeyId);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), publicKeyId));
      service.setConfig(config);

      ParkingQueryTransInfoNotifyResult parsed = service.getParkingReminderService()
        .parseQueryTransInfoNotifyResult(notifyBody, header);
      assertNotNull(parsed.getResult());
      assertEquals(parsed.getResult().getOutSerialNumber(), "PARK20260423001");
      assertEquals(parsed.getResult().getPlateNumber(), "粤B12345");
      assertEquals(parsed.getResult().getOutParkingId(), "lot_sz_tencent_001");
      assertFalse(parsed.toString().contains("粤B12345"));
      assertFalse(parsed.toString().contains(ciphertext));

      assertThrows(WxPayException.class,
        () -> service.getParkingReminderService().parseQueryTransInfoNotifyResult(notifyBody, badHeader));

      byte[] rawCipher = Base64.getDecoder().decode(ciphertext);
      rawCipher[0] ^= 0x01;
      resource.addProperty("ciphertext", Base64.getEncoder().encodeToString(rawCipher));
      notify.add("resource", resource);
      String tamperedBody = notify.toString();
      SignatureHeader tamperedHeader = signNotify(tamperedBody, wechatPayPair.getPrivate(), publicKeyId);
      assertThrows(WxPayException.class,
        () -> service.getParkingReminderService().parseQueryTransInfoNotifyResult(tamperedBody, tamperedHeader));
      resource.addProperty("ciphertext", ciphertext);
      notify.add("resource", resource);
    }

    ParkingQueryTransInfoReply reply = new ParkingQueryTransInfoReply()
      .setCode("SUCCESS")
      .setMessage("")
      .setTotalAmount(1500L)
      .setParkingTimestamp(3600L)
      .setParkingState("PARKING_STATUS_PARKING")
      .setPayState("PAY_STATUS_UNPAID")
      .setAllowedExitTimestamp(900L)
      .setNextRaisePrice(2000L)
      .setNextRaiseTimestamp(1719132575L)
      .setPayableAmount(1500L)
      .setPaidAmount(0L);
    JsonObject replyJson = new JsonParser().parse(reply.toJson()).getAsJsonObject();
    assertEquals(replyJson.get("code").getAsString(), "SUCCESS");
    assertEquals(replyJson.get("total_amount").getAsLong(), 1500L);
    assertEquals(replyJson.get("parking_state").getAsString(), "PARKING_STATUS_PARKING");
    assertEquals(replyJson.get("pay_state").getAsString(), "PAY_STATUS_UNPAID");
    assertEquals(replyJson.get("payable_amount").getAsLong(), 1500L);
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey, String publicKeyId) throws Exception {
    String timestamp = "1745380800";
    String signNonce = "nonce-pk-123";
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
