package me.chanjar.weixin.cp.api.impl;

import java.time.LocalDate;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpMiniAppPayService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayBill;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrder;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrderRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayPrepay;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefund;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundDetail;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPaySign;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpMiniAppPayTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cp;
  private WxCpMiniAppPayService service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    service = new WxCpMiniAppPayServiceImpl(cp);
  }

  private WxCpMiniAppPayOrderRequest order() {
    WxCpMiniAppPayOrderRequest.Goods goods = new WxCpMiniAppPayOrderRequest.Goods()
      .setMerchantGoodsId("01").setQuantity(1).setUnitPrice(101);
    return new WxCpMiniAppPayOrderRequest().setAppId("app").setMchId("001")
      .setOutTradeNo("order1").setDescription("商品").setSceneKey("scene")
      .setAmount(new WxCpMiniAppPayOrderRequest.Amount().setCurrency("CNY").setTotal(101))
      .setPayer(new WxCpMiniAppPayOrderRequest.Payer().setOpenId("buyer"))
      .setDetail(new WxCpMiniAppPayOrderRequest.Detail().setInvoiceId("002")
        .setGoodsDetail(Collections.singletonList(goods)))
      .setSceneInfo(new WxCpMiniAppPayOrderRequest.SceneInfo().setPayerClientIp("192.0.2.1")
        .setStoreInfo(new WxCpMiniAppPayOrderRequest.StoreInfo().setId("s")));
  }

  @Test
  public void createOrder() throws Exception {
    WxCpService client = new WxCpServiceImpl();
    assertSame(client.getMiniAppPayService(), client.getMiniAppPayService());
    assertTrue(client.getMiniAppPayService() instanceof WxCpMiniAppPayServiceImpl);
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/create_order"), anyString())).thenAnswer(call -> {
      com.google.gson.Gson gson = new com.google.gson.Gson();
      String expected = "{\"appid\":\"app\",\"mchid\":\"001\",\"out_trade_no\":\"order1\","
      + "\"description\":\"商品\",\"scenekey\":\"scene\",\"amount\":{\"total\":101,"
      + "\"currency\":\"CNY\"},\"payer\":{\"openid\":\"buyer\"},"
      + "\"detail\":{\"invoice_id\":\"002\","
      + "\"goods_detail\":[{\"merchant_goods_id\":\"01\",\"quantity\":1,"
      + "\"unit_price\":101}]},\"scene_info\":{\"payer_client_ip\":\"192.0.2.1\","
      + "\"store_info\":{\"id\":\"s\"}}}";
      assertEquals(gson.fromJson(call.getArgument(1, String.class), Object.class),
        gson.fromJson(expected, Object.class));
      return "{\"errcode\":0,\"prepay_id\":\"session\"}";
    });
    WxCpMiniAppPayPrepay result = service.createOrder(order());
    assertEquals(result.getPrepayId(), "session");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidGoods() throws Exception {
    WxCpMiniAppPayOrderRequest request = order();
    request.getDetail().getGoodsDetail().get(0).setQuantity(0);
    service.createOrder(request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsZeroAmount() throws Exception {
    service.createOrder(order().setAmount(new WxCpMiniAppPayOrderRequest.Amount().setTotal(0).setCurrency("CNY")));
  }

  @Test
  public void hidesOrderErrorData() throws Exception {
    when(cp.post(anyString(), anyString())).thenReturn("{\"errcode\":48002,\"errmsg\":\"private-buyer\"}");
    try {
      service.createOrder(order());
      fail("Expected API error");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 48002);
      assertFalse(ex.getMessage().contains("private-buyer"));
    }
  }

  @Test
  public void getSignUsesPrepayId() throws Exception {
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/create_order"), anyString()))
      .thenReturn("{\"errcode\":0,\"prepay_id\":\"session\"}");
    String prepayId = service.createOrder(order()).getPrepayId();
    when(cp.post(HOST + "/cgi-bin/miniapppay/get_sign",
      "{\"appid\":\"app\",\"prepay_id\":\"session\",\"sign_type\":\"RSA\","
      + "\"nonce\":\"n123\",\"timestamp\":3000000000}"))
      .thenReturn("{\"errcode\":0,\"pay_sign\":\"test-signature\"}");
    WxCpMiniAppPaySign result = service.getSign("app", prepayId, "n123", 3000000000L);
    assertEquals(result.getPaySign(), "test-signature");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidNonce() throws Exception {
    service.getSign("app", "session", "not-valid", 1);
  }

  @Test
  public void getOrder() throws Exception {
    when(cp.post(HOST + "/cgi-bin/miniapppay/get_order", "{\"mchid\":\"001\",\"out_trade_no\":\"order1\"}"))
      .thenReturn("{\"errcode\":0,\"mchid\":\"001\",\"out_trade_no\":\"order1\","
      + "\"trade_state\":\"SUCCESS\",\"transaction_id\":\"00123\","
      + "\"payer\":{\"openid\":\"buyer\"},\"amount\":{\"total\":101,"
      + "\"payer_total\":90},\"scene_info\":{\"total\":\"device\"},"
      + "\"promotion_detail\":[{\"coupon_id\":\"01\",\"amount\":11,"
      + "\"goods_detail\":[{\"goods_id\":\"g\",\"discount_amount\":11}]}]}")
      .thenReturn("{\"errcode\":0,\"trade_state\":\"NOTPAY\",\"scene_info\":{\"device_id\":\"d\"}}");
    WxCpMiniAppPayOrder result = service.getOrder("001", "order1");
    assertEquals(result.getTradeState(), "SUCCESS");
    assertEquals(result.getTransactionId(), "00123");
    assertEquals(result.getPayer().getOpenId(), "buyer");
    assertEquals(result.getAmount().getPayerTotal().intValue(), 90);
    assertEquals(result.getSceneInfo().getDeviceId(), "device");
    assertEquals(result.getPromotionDetail().get(0).getGoodsDetail().get(0).getDiscountAmount().intValue(), 11);
    WxCpMiniAppPayOrder unpaid = service.getOrder("001", "order1");
    assertNull(unpaid.getAmount());
    assertEquals(unpaid.getSceneInfo().getDeviceId(), "d");
  }

  @Test
  public void closeOrder() throws Exception {
    String url = HOST + "/cgi-bin/miniapppay/close_order";
    String request = "{\"mchid\":\"001\",\"out_trade_no\":\"order1\"}";
    when(cp.post(url, request)).thenReturn("{\"errcode\":0}");
    service.closeOrder("001", "order1");
    verify(cp).post(url, request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsShortOrderId() throws Exception {
    service.closeOrder("001", "short");
  }

  private WxCpMiniAppPayRefundRequest refundRequest() {
    return new WxCpMiniAppPayRefundRequest().setMchId("001").setAppId("app").setOutTradeNo("order1")
      .setOutRefundNo("refund@1").setReason("退货").setFundsAccount("AVAILABLE")
      .setAmount(new WxCpMiniAppPayRefundRequest.Amount().setTotal(101).setRefund(51).setCurrency("CNY"));
  }

  @Test
  public void refund() throws Exception {
    when(cp.post(HOST + "/cgi-bin/miniapppay/refund",
      "{\"mchid\":\"001\",\"appid\":\"app\",\"out_trade_no\":\"order1\","
      + "\"out_refund_no\":\"refund@1\",\"reason\":\"退货\","
      + "\"funds_account\":\"AVAILABLE\",\"amount\":{\"refund\":51,\"total\":101,"
      + "\"currency\":\"CNY\"}}"))
      .thenReturn("{\"errcode\":0,\"out_refund_no\":\"refund@1\",\"amount\":{\"refund\":51,"
      + "\"payer_refund\":50,\"discount_refund\":1,\"currency\":\"CNY\"},"
      + "\"promotion_detail\":[{\"promotion_id\":\"001\",\"scope\":\"GLOBAL\","
      + "\"type\":\"COUPON\",\"amount\":2,\"refund_amount\":1}]}");
    WxCpMiniAppPayRefund result = service.refund(refundRequest());
    assertEquals(result.getOutRefundNo(), "refund@1");
    assertEquals(result.getAmount().getPayerRefund().intValue(), 50);
    assertEquals(result.getPromotionDetail().get(0).getRefundAmount(), result.getAmount().getDiscountRefund());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOverRefund() throws Exception {
    WxCpMiniAppPayRefundRequest request = refundRequest();
    request.getAmount().setRefund(102);
    service.refund(request);
  }

  @Test
  public void getRefundDetailAfterAcceptance() throws Exception {
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/refund"), anyString()))
      .thenReturn("{\"errcode\":0,\"out_refund_no\":\"refund@1\"}");
    String no = service.refund(refundRequest()).getOutRefundNo();
    when(cp.post(HOST + "/cgi-bin/miniapppay/get_refund_detail",
      "{\"mchid\":\"001\",\"out_refund_no\":\"refund@1\"}"))
      .thenReturn("{\"errcode\":0,\"status\":\"PROCESSING\"}")
      .thenReturn("{\"errcode\":0,\"status\":\"SUCCESS\",\"refund_id\":\"001\","
      + "\"transaction_id\":\"002\",\"amount\":{\"refund\":51,\"currency\":\"CNY\"},"
      + "\"success_time\":\"2025-01-02T00:00:00+08:00\"}");
    WxCpMiniAppPayRefundDetail first = service.getRefundDetail("001", no);
    assertEquals(first.getStatus(), "PROCESSING");
    assertNull(first.getSuccessTime());
    WxCpMiniAppPayRefundDetail last = service.getRefundDetail("001", no);
    assertEquals(last.getStatus(), "SUCCESS");
    assertEquals(last.getRefundId(), "001");
    assertEquals(last.getTransactionId(), "002");
    assertEquals(last.getAmount().getRefund().intValue(), 51);
    assertEquals(last.getSuccessTime(), "2025-01-02T00:00:00+08:00");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingRefundNo() throws Exception {
    service.getRefundDetail("001", "");
  }

  @Test
  public void getBill() throws Exception {
    LocalDate date = LocalDate.of(2026, 1, 2);
    String url = HOST + "/cgi-bin/miniapppay/get_bill";
    when(cp.post(url, "{\"bill_date\":\"2026-01-02\",\"mchid\":\"00123456\"}"))
      .thenReturn("{\"download_url\":\"https://example.test/file\",\"hash_type\":\"SHA1\","
      + "\"hash_value\":\"digest\"}");
    WxCpMiniAppPayBill result = service.getBill("00123456", date, null, null);
    assertEquals(result.getDownloadUrl(), "https://example.test/file");
    assertEquals(result.getHashValue(), "digest");
    assertNull(result.getAuth());
    when(cp.post(url, "{\"bill_date\":\"2026-01-02\",\"mchid\":\"00123456\","
      + "\"bill_type\":\"REFUND\",\"tar_type\":\"GZIP\"}"))
      .thenReturn("{\"errcode\":0,\"auth\":\"Authorization: example\"}");
    assertEquals(service.getBill("00123456", date, "REFUND", "GZIP").getAuth(), "Authorization: example");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsUnknownBillType() throws Exception {
    service.getBill("00123456", LocalDate.of(2026, 1, 2), "OTHER", null);
  }
}
