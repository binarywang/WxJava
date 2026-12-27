package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.binarywang.wxjava.store.bean.base.TimeRange;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.present.*;
import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WxStorePresentOrderTest {
  private static final String ORDER_ID = "4226341196275651234";
  private static final String SUB_ORDER_ID = "3732433407897635328";
  private static final String OPEN_ID = "offline-openid";
  private static final String QUERY = "ticket=offline-ticket";
  private static final String OK = "{\"errcode\":0,\"errmsg\":\"ok\"}";

  private HttpServer server;
  private WxStoreServiceImpl service;
  private volatile String requestLine;
  private volatile String requestBody;
  private volatile String response;

  @BeforeMethod
  public void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        requestBody = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
        requestLine = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();
    WxStoreDefaultConfigImpl config = new WxStoreDefaultConfigImpl();
    config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
    config.updateAccessToken("offline-token", 7200);
    service = new WxStoreServiceImpl();
    service.setConfig(config);
  }

  @AfterMethod(alwaysRun = true)
  public void stop() throws IOException {
    if (server != null) {
      server.stop(0);
    }
    if (service != null && service.getRequestHttpClient() != null) {
      service.getRequestHttpClient().close();
    }
  }

  @Test
  public void shouldSetReceiverAndReturnExternalAppJump() throws WxErrorException {
    response = "{\"errcode\":0,\"business_type\":\"wxStoreGiftReceive\",\"query\":\"" + QUERY + "\"}";
    PresentReceiverSetParam.Receiver receiver = new PresentReceiverSetParam.Receiver();
    receiver.setOrderId(SUB_ORDER_ID);
    receiver.setOpenId(OPEN_ID);
    PresentReceiverSetParam param = new PresentReceiverSetParam();
    param.setPresentOrderId(ORDER_ID);
    param.setSubOrderList(Collections.singletonList(receiver));
    param.setFromExternalApp(1);

    PresentAppJumpResponse result = service.getPresentService().setPresentReceiver(param);

    verifyPost("presentorder/receiver/set", "{\"present_order_id\":\"" + ORDER_ID + "\",\"from_external_app\":1,"
      + "\"sub_order_list\":[{\"order_id\":\"" + SUB_ORDER_ID + "\",\"openid\":\"" + OPEN_ID + "\"}]}");
    assertEquals(result.getBusinessType(), "wxStoreGiftReceive");
    assertEquals(result.getQuery(), QUERY);
    assertFalse(result.toString().contains(QUERY));
    assertFalse(receiver.toString().contains(OPEN_ID));
  }

  @Test
  public void shouldCreatePresentWithIdempotencyKeyAndStringIds() throws WxErrorException {
    response = "{\"errcode\":0,\"present_order_id\":" + ORDER_ID + ",\"business_type\":\"test-jump\","
      + "\"query\":\"" + QUERY + "\"}";
    PresentOrderCreateParam param = new PresentOrderCreateParam();
    param.setActivityId("111");
    param.setOpenId(OPEN_ID);
    param.setShopAppId("offline-shop");
    param.setWishMessage("祝福你");
    param.setProductId("222");
    param.setSkuId("333");
    param.setIdempotentId("offline-request");

    PresentOrderCreateResponse result = service.getPresentService().createPresentOrder(param);

    verifyPost("presentorder/create", "{\"activity_id\":\"111\",\"openid\":\"" + OPEN_ID + "\","
      + "\"shop_appid\":\"offline-shop\",\"wishmessage\":\"祝福你\",\"product_id\":\"222\","
      + "\"sku_id\":\"333\",\"idempotent_id\":\"offline-request\"}");
    assertEquals(result.getPresentOrderId(), ORDER_ID);
    assertEquals(result.getBusinessType(), "test-jump");
    assertEquals(result.getQuery(), QUERY);
    assertFalse(param.toString().contains("祝福你"));
  }

  @Test
  public void shouldReadArrayAndSingleOrderListFormats() throws WxErrorException {
    PresentOrderListParam param = new PresentOrderListParam();
    param.setShopAppId("offline-shop");
    param.setCreateTimeRange(timeRange());
    param.setPageSize(10);
    response = "{\"errcode\":0,\"present_order_list\":[{\"present_order_id\":\"" + ORDER_ID + "\"}],"
      + "\"next_key\":\"offline-page\"}";
    PresentOrderListResponse first = service.getPresentService().listPresentOrders(param);
    verifyPost("presentlist/get", "{\"shop_appid\":\"offline-shop\",\"page_size\":10,"
      + "\"create_time_range\":{\"start_time\":1749007175,\"end_time\":1749008175}}");
    assertEquals(first.getPresentOrderList().get(0).getPresentOrderId(), ORDER_ID);

    response = "{\"errcode\":0,\"present_order_list\":{\"present_order_id\":\"" + ORDER_ID + "\"},\"next_key\":\"\"}";
    param.setNextKey(first.getNextKey());
    PresentOrderListResponse second = service.getPresentService().listPresentOrders(param);
    verifyPost("presentlist/get", "{\"shop_appid\":\"offline-shop\",\"page_size\":10,\"next_key\":\"offline-page\","
      + "\"create_time_range\":{\"start_time\":1749007175,\"end_time\":1749008175}}");
    assertEquals(second.getPresentOrderList().get(0).getPresentOrderId(), ORDER_ID);
  }

  @Test
  public void shouldListReceiverOrdersWithCorrectTimeFilter() throws WxErrorException {
    response = "{\"errcode\":0,\"order_list\":[{\"present_order_id\":\"" + ORDER_ID + "\","
      + "\"order_id\":\"" + SUB_ORDER_ID + "\"}],\"next_key\":\"offline-page\"}";
    PresentReceiverOrderListParam param = new PresentReceiverOrderListParam();
    param.setShopAppId("offline-shop");
    param.setOpenId(OPEN_ID);
    param.setUpdateTimeRange(timeRange());
    param.setPageSize(100);

    PresentReceiverOrderListResponse result = service.getPresentService().listReceiverOrders(param);

    verifyPost("receiverorderlist/get", "{\"shop_appid\":\"offline-shop\",\"openid\":\"" + OPEN_ID + "\","
      + "\"page_size\":100,\"update_time_range\":{\"start_time\":1749007175,\"end_time\":1749008175}}");
    assertEquals(result.getOrderList().get(0).getOrderId(), SUB_ORDER_ID);
    assertEquals(result.getOrderList().get(0).getPresentOrderId(), ORDER_ID);
    assertEquals(result.getNextKey(), "offline-page");
  }

  @Test
  public void shouldGetPresentDetailIncludingUnassignedOrder() throws WxErrorException {
    response = "{\"errcode\":0,\"present\":{\"present_order_id\":\"" + ORDER_ID + "\",\"create_time\":1763713709,"
      + "\"present_detail\":{\"price_info\":{\"order_price\":100},\"pay_info\":{\"pay_time\":1763715605},"
      + "\"wishmessage\":\"祝福你\"},\"sub_order_list\":[{\"order_id\":\"" + SUB_ORDER_ID + "\","
      + "\"openid\":\"" + OPEN_ID + "\",\"status\":30},{\"order_id\":\"unassigned\",\"status\":12}],"
      + "\"is_b2c_free_present\":false,\"activity_id\":\"777\"}}";

    PresentOrderResponse.PresentOrder result = service.getPresentService().getPresentOrder(ORDER_ID).getPresent();

    verifyPost("present/get", "{\"present_order_id\":\"" + ORDER_ID + "\"}");
    assertEquals(result.getActivityId(), "777");
    assertFalse(result.getB2cFreePresent());
    assertEquals(result.getPresentDetail().getPriceInfo().getOrderPrice(), Long.valueOf(100));
    assertEquals(result.getPresentDetail().getPayInfo().getPayTime(), Long.valueOf(1763715605L));
    assertEquals(result.getPresentDetail().getWishMessage(), "祝福你");
    assertEquals(result.getSubOrderList().get(0).getOpenId(), OPEN_ID);
    assertEquals(result.getSubOrderList().get(1).getStatus(), Integer.valueOf(12));
    assertNull(result.getSubOrderList().get(1).getOpenId());
  }

  @Test
  public void shouldUseWishMessageWireNameAndProtectApiError() throws WxErrorException {
    response = OK;

    assertTrue(service.getPresentService().setPresentWishMessage(ORDER_ID, "合作礼物").isSuccess());
    verifyPost("presentorder/wishmessage/set", "{\"present_order_id\":\"" + ORDER_ID + "\",\"wish_message\":\"合作礼物\"}");

    response = "{\"errcode\":40097,\"errmsg\":\"" + QUERY + "\"}";
    WxErrorException failure = expectThrows(WxErrorException.class,
      () -> service.getPresentService().setPresentWishMessage(ORDER_ID, "合作礼物"));
    assertEquals(failure.getError().getErrorCode(), 40097);
    assertNull(failure.getCause());
    assertFalse(failure.getMessage().contains(QUERY));
  }

  @Test
  public void shouldReturnInternalErrorForMalformedSensitivePayload() throws WxErrorException {
    response = "{\"errcode\":0,\"business_type\":\"test-jump\",\"query\":{\"ticket\":\"offline-ticket\"}}";
    PresentReceiverSetParam param = new PresentReceiverSetParam();
    param.setPresentOrderId(ORDER_ID);

    assertEquals(service.getPresentService().setPresentReceiver(param).getErrCode(), WxStoreBaseResponse.INTERNAL_ERROR_CODE);
  }

  private static TimeRange timeRange() {
    TimeRange range = new TimeRange();
    range.setStartTime(1749007175L);
    range.setEndTime(1749008175L);
    return range;
  }

  private void verifyPost(String path, String payload) {
    assertEquals(requestLine, "POST /channels/ec/order/" + path + "?access_token=offline-token");
    assertEquals(GsonParser.parse(requestBody), GsonParser.parse(payload));
  }
}
