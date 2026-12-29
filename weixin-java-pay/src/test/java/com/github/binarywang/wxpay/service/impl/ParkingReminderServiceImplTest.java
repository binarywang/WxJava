package com.github.binarywang.wxpay.service.impl;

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
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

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
