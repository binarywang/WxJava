package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.payscore.PostPayment;
import com.github.binarywang.wxpay.bean.payscore.TimeRange;
import com.github.binarywang.wxpay.bean.payscore.WxPartnerPayScoreRequest;
import com.github.binarywang.wxpay.bean.payscore.WxPayScoreRequest;
import com.github.binarywang.wxpay.bean.payscore.WxPayScoreResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public class PayScoreDirectCompleteTest {
  private static class RecordingService extends WxPayServiceImpl {
    private final WxPayConfig config = new WxPayConfig();
    private String url;
    private JsonObject body;
    private String response = "";

    RecordingService() {
      config.setAppId("app");
      config.setServiceId("service");
      config.setPayScoreNotifyUrl("https://example.com/notify");
      config.setSubAppId("sub-app");
    }

    @Override
    public WxPayConfig getConfig() {
      return config;
    }

    @Override
    public String postV3(String url, String request) {
      this.url = url;
      this.body = new JsonParser().parse(request).getAsJsonObject();
      return response;
    }
  }

  private void fillOrder(WxPayScoreRequest request, int amount) {
    PostPayment payment = new PostPayment();
    payment.setName("租金");
    payment.setDescription("按小时计费");
    payment.setAmount(amount);
    TimeRange time = new TimeRange();
    time.setStartTime("20260101120000");
    time.setEndTime("20260101130000");
    request.setOutOrderNo("order-1").setOpenid("user").setServiceIntroduction("租赁")
      .setTimeRange(time).setTotalAmount(amount).setPostPayments(Collections.singletonList(payment));
  }

  @Test
  public void merchantReturnsOrder() throws Exception {
    RecordingService pay = new RecordingService();
    pay.response = "{\"order_id\":\"wx-order\",\"state\":\"FINISHED\",\"total_amount\":100}";
    WxPayScoreRequest request = new WxPayScoreRequest();
    fillOrder(request, 100);
    WxPayScoreResult result = pay.getPayScoreService().directCompleteService(request);

    assertEquals(pay.url, pay.getPayBaseUrl() + "/v3/payscore/serviceorder/direct-complete");
    assertEquals(pay.body.get("appid").getAsString(), "app");
    assertEquals(pay.body.get("service_id").getAsString(), "service");
    assertEquals(pay.body.get("notify_url").getAsString(), "https://example.com/notify");
    assertEquals(pay.body.get("out_order_no").getAsString(), "order-1");
    assertEquals(pay.body.getAsJsonArray("post_payments").get(0).getAsJsonObject().get("amount").getAsInt(), 100);
    assertEquals(result.getOrderId(), "wx-order");
    assertEquals(result.getState(), "FINISHED");
    assertEquals(result.getTotalAmount().intValue(), 100);
  }

  @Test
  public void freeOrderOmitsNotifyUrl() throws Exception {
    RecordingService pay = new RecordingService();
    pay.response = "{}";
    WxPayScoreRequest request = new WxPayScoreRequest();
    fillOrder(request, 0);
    pay.getPayScoreService().directCompleteService(request);
    assertFalse(pay.body.has("notify_url"));
  }

  @Test
  public void partnerAcceptsNoContent() throws Exception {
    RecordingService pay = new RecordingService();
    WxPartnerPayScoreRequest request = new WxPartnerPayScoreRequest();
    fillOrder(request, 100);
    request.setSubMchid("sub-merchant");
    request.setAppid("partner").setServiceId("custom").setNotifyUrl("https://example.com/custom");
    pay.getPartnerPayScoreService().directCompleteService(request);

    assertEquals(pay.url, pay.getPayBaseUrl() + "/v3/payscore/partner/serviceorder/direct-complete");
    assertEquals(pay.body.get("appid").getAsString(), "partner");
    assertEquals(pay.body.get("service_id").getAsString(), "custom");
    assertEquals(pay.body.get("sub_appid").getAsString(), "sub-app");
    assertEquals(pay.body.get("sub_mchid").getAsString(), "sub-merchant");
    assertEquals(pay.body.get("notify_url").getAsString(), "https://example.com/custom");
    assertEquals(pay.body.get("total_amount").getAsInt(), 100);
    assertEquals(pay.body.get("out_order_no").getAsString(), "order-1");
  }
}
