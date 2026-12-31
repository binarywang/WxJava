package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaImmediateDeliveryService;
import cn.binarywang.wx.miniapp.api.WxMaIntracityService;
import cn.binarywang.wx.miniapp.api.WxMaOrderShippingService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.delivery.FollowWaybillRequest;
import cn.binarywang.wx.miniapp.bean.delivery.QueryFollowTraceRequest;
import cn.binarywang.wx.miniapp.bean.delivery.QueryWaybillTraceRequest;
import cn.binarywang.wx.miniapp.bean.delivery.TraceWaybillRequest;
import cn.binarywang.wx.miniapp.bean.delivery.UpdateWaybillGoodsRequest;
import cn.binarywang.wx.miniapp.bean.intractiy.*;
import cn.binarywang.wx.miniapp.bean.shop.request.shipping.*;
import cn.binarywang.wx.miniapp.bean.shop.response.WxMaOrderShippingInfoBaseResponse;
import cn.binarywang.wx.miniapp.bean.shop.response.WxMaOrderShippingInfoGetListResponse;
import cn.binarywang.wx.miniapp.bean.shop.response.WxMaOrderShippingInfoGetResponse;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 小程序发货信息管理（#61~#69）与微信物流/同城配送（#74~#94）离线审计单测.
 */
public class WxMaOrderAndExpressBatch3AuditTest {

  @Test
  public void shouldHandleAll9OrderShippingApisSafely() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaService maService = mock(WxMaService.class);
    when(maService.post(anyString(), any(Object.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      Object body = inv.getArgument(1);
      uriRef.set(url);
      if (body != null && body.toString().contains("trigger_sanitize")) {
        throw new WxErrorException("SHIP异常 access_token=tok_ship_secret");
      }
      return respRef.get();
    });

    WxMaOrderShippingService shipping = new WxMaOrderShippingServiceImpl(maService);

    // #61~#69 发货信息管理 9 接口 + 敏感 Bean 脱敏
    PayerBean payer = PayerBean.builder().openid("op_ship_secret_1").build();
    ContactBean contact = ContactBean.builder().consignorContact("138****1111").receiverContact("139****2222").build();
    OrderKeyBean orderKey = OrderKeyBean.builder().orderNumberType(1).transactionId("TX_SECRET_99").mchId("MCH_88").outTradeNo("OUT_1").build();
    assertFalse(payer.toString().contains("op_ship_secret_1"));
    assertFalse(contact.toString().contains("138****1111"));
    assertFalse(contact.toString().contains("139****2222"));
    assertFalse(orderKey.toString().contains("TX_SECRET_99"));
    assertFalse(orderKey.toString().contains("MCH_88"));

    WxMaOrderShippingInfoUploadRequest uploadReq = WxMaOrderShippingInfoUploadRequest.builder()
      .orderKey(orderKey).logisticsType(1).deliveryMode(1).payer(payer)
      .shippingList(Collections.singletonList(ShippingListBean.builder().trackingNo("TRK1").expressCompany("SF").itemDesc("商品").contact(contact).build()))
      .build();
    assertEquals(shipping.upload(uploadReq).getErrCode(), Integer.valueOf(0));
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/upload_shipping_info"));

    WxMaOrderCombinedShippingInfoUploadRequest combReq = WxMaOrderCombinedShippingInfoUploadRequest.builder()
      .orderKey(orderKey).payer(payer).subOrders(Collections.emptyList()).build();
    assertEquals(shipping.upload(combReq).getErrCode(), Integer.valueOf(0));
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/upload_combined_shipping_info"));

    WxMaOrderShippingInfoGetRequest getReq = WxMaOrderShippingInfoGetRequest.builder()
      .transactionId("TX_SECRET_99").merchantId("MCH_88").subMerchantId("SUB_77").merchantTradeNo("OUT_1").build();
    assertFalse(getReq.toString().contains("TX_SECRET_99"));
    assertFalse(getReq.toString().contains("MCH_88"));
    assertFalse(getReq.toString().contains("SUB_77"));
    respRef.set("{\"errcode\":0,\"order\":{\"transaction_id\":\"TX_RES_1\",\"merchant_id\":\"MCH_RES_2\",\"sub_merchant_id\":\"SUB_RES_3\","
      + "\"openid\":\"op_res_secret\",\"shipping\":{\"shipping_list\":[{\"contact\":{\"consignor_contact\":\"136****0001\",\"receiver_contact\":\"137****0002\"}}]}}}");
    WxMaOrderShippingInfoGetResponse getRes = shipping.get(getReq);
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/get_order"));
    assertFalse(getRes.getOrder().toString().contains("TX_RES_1"));
    assertFalse(getRes.getOrder().toString().contains("op_res_secret"));
    assertFalse(getRes.getOrder().toString().contains("136****0001"));
    assertFalse(getRes.getOrder().getShipping().getShippingList().get(0).getContact().toString().contains("137****0002"));

    WxMaOrderShippingInfoGetListRequest listReq = WxMaOrderShippingInfoGetListRequest.builder().openId("op_list_secret").pageSize(10L).build();
    assertFalse(listReq.toString().contains("op_list_secret"));
    respRef.set("{\"errcode\":0,\"has_more\":false,\"order_list\":[]}");
    WxMaOrderShippingInfoGetListResponse listRes = shipping.getList(listReq);
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/get_order_list"));
    assertNotNull(listRes);

    respRef.set("{\"errcode\":0,\"is_trade_managed\":true}");
    assertTrue(shipping.isTradeManaged("wx_app").getTradeManaged());
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/is_trade_managed"));

    respRef.set("{\"errcode\":0,\"completed\":true}");
    assertTrue(shipping.isTradeManagementConfirmationCompleted("wx_app").getCompleted());
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/is_trade_management_confirmation_completed"));

    respRef.set("{\"errcode\":0}");
    assertEquals(shipping.notifyConfirmReceive(WxMaOrderShippingInfoNotifyConfirmRequest.builder().transactionId("T1").build()).getErrCode(), Integer.valueOf(0));
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/notify_confirm_receive"));
    assertEquals(shipping.setMsgJumpPath("pages/order").getErrCode(), Integer.valueOf(0));
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/set_msg_jump_path"));
    assertEquals(shipping.opSpecialOrder("ORD_1", 2, null).getErrCode(), Integer.valueOf(0));
    assertTrue(uriRef.get().endsWith("/wxa/sec/order/opspecialorder"));

    expectThrows(WxErrorException.class, () -> shipping.isTradeManaged(" "));
    expectThrows(WxErrorException.class, () -> shipping.isTradeManagementConfirmationCompleted(" "));
    expectThrows(WxErrorException.class, () -> shipping.upload((WxMaOrderShippingInfoUploadRequest) null));
    expectThrows(WxErrorException.class, () -> shipping.upload((WxMaOrderCombinedShippingInfoUploadRequest) null));
    expectThrows(WxErrorException.class, () -> shipping.get(null));
    expectThrows(WxErrorException.class, () -> shipping.getList(null));
    expectThrows(WxErrorException.class, () -> shipping.notifyConfirmReceive(null));
    expectThrows(WxErrorException.class, () -> shipping.setMsgJumpPath(" "));
    expectThrows(WxErrorException.class, () -> shipping.opSpecialOrder(" ", 1, null));

    WxErrorException shipErr = expectThrows(WxErrorException.class, () -> shipping.setMsgJumpPath("trigger_sanitize"));
    assertFalse(shipErr.getMessage().contains("tok_ship_secret"));
  }

  @Test
  public void shouldHandleExpressMsgAndAll15IntracityApisSafely() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaService maService = mock(WxMaService.class);
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wx_test_app");
    when(maService.getWxMaConfig()).thenReturn(config);

    when(maService.post(anyString(), any(Object.class))).thenAnswer(inv -> {
      uriRef.set(inv.getArgument(0));
      return respRef.get();
    });
    when(maService.post(anyString(), nullable(String.class))).thenAnswer(inv -> {
      uriRef.set(inv.getArgument(0));
      return respRef.get();
    });
    when(maService.postWithSignature(anyString(), any(JsonObject.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      JsonObject body = inv.getArgument(1);
      uriRef.set(url);
      if (body != null && body.toString().contains("trigger_sanitize")) {
        throw new WxErrorException("INTRACITY异常 access_token=tok_intra_secret");
      }
      return respRef.get();
    });
    when(maService.postWithSignature(anyString(), any(Object.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      Object body = inv.getArgument(1);
      uriRef.set(url);
      if (body != null && body.toString().contains("trigger_sanitize")) {
        throw new WxErrorException("INTRACITY异常 access_token=tok_intra_secret");
      }
      return respRef.get();
    });

    // #74~#79 微信物流消息与查询
    WxMaImmediateDeliveryService express = new WxMaImmediateDeliveryServiceImpl(maService);
    assertNotNull(express.followWaybill(FollowWaybillRequest.builder().openid("op").waybillId("W1").build()));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/delivery/open_msg/follow_waybill"));
    assertNotNull(express.queryFollowTrace(new QueryFollowTraceRequest()));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/delivery/open_msg/query_follow_trace"));
    assertNotNull(express.getDeliveryList());
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/delivery/open_msg/get_delivery_list"));
    assertNotNull(express.queryWaybillTrace(new QueryWaybillTraceRequest()));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/delivery/open_msg/query_trace"));
    assertNotNull(express.traceWaybill(TraceWaybillRequest.builder().openid("op").waybillId("W1").build()));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/delivery/open_msg/trace_waybill"));
    assertNotNull(express.updateWaybillGoods(new UpdateWaybillGoodsRequest()));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/delivery/open_msg/update_waybill_goods"));

    // #80~#94 同城配送 15 接口 + 脱敏 + Serializable
    WxMaIntracityService intra = new WxMaIntracityServiceImpl(maService);
    intra.apply();
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/apply"));

    WxMaStore store = new WxMaStore();
    store.setOutStoreId("OUT_S1");
    store.setStoreName("测试门店");
    WxMaStore.AddressInfo addr = new WxMaStore.AddressInfo();
    addr.setProvince("上海");
    addr.setCity("上海市");
    addr.setArea("浦东新区");
    addr.setStreet("秘密路");
    addr.setHouse("秘密号999");
    addr.setPhone("13800008888");
    addr.setLng(121.5);
    addr.setLat(31.2);
    store.setAddressInfo(addr);
    assertFalse(addr.toString().contains("秘密路"));
    assertFalse(addr.toString().contains("13800008888"));
    assertFalse(store.toString().contains("13800008888"));
    assertTrue(store instanceof Serializable);

    respRef.set("{\"wx_store_id\":\"WX_S1\"}");
    assertEquals(intra.createStore(store), "WX_S1");
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/createstore"));

    store.setWxStoreId("WX_S1");
    respRef.set("{\"errcode\":0}");
    intra.updateStore(store);
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/updatestore"));

    respRef.set("{\"store_list\":[{\"wx_store_id\":\"WX_S1\"}]}");
    assertEquals(intra.queryStoreByWxStoreId("WX_S1").getWxStoreId(), "WX_S1");
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/querystore"));

    respRef.set("{\"payurl\":\"https://pay.example/1\"}");
    WxMaStoreChargeRequest chargeReq = new WxMaStoreChargeRequest();
    chargeReq.setWxStoreId("WX_S1");
    assertEquals(intra.storeCharge(chargeReq), "https://pay.example/1");
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/storecharge"));

    respRef.set("{\"refund_amount\":100}");
    assertEquals(intra.storeRefund(new WxMaStoreRefundRequest()), 100);
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/storerefund"));

    respRef.set("{\"flow_list\":[{\"wx_order_id\":\"WO1\",\"openid\":\"op_flow_secret\"}]}");
    WxMaQueryFlowRequest flowReq = new WxMaQueryFlowRequest();
    flowReq.setWxStoreId("WX_S1");
    flowReq.setFlowType(3);
    WxMaStoreFlowResponse<?> flowRes = intra.queryFlow(flowReq);
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/queryflow"));
    assertFalse(flowRes.toString().contains("op_flow_secret"));
    assertTrue(flowRes instanceof Serializable);

    respRef.set("{\"all_balance\":500}");
    assertNotNull(intra.balanceQuery("WX_S1", null, PayMode.STORE));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/balancequery"));

    respRef.set("{\"errcode\":0}");
    intra.setPayMode(PayMode.STORE);
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/setpaymode"));
    respRef.set("{\"pay_mode\":\"PAY_MODE_STORE\"}");
    assertNotNull(intra.getPayMode());
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/getpaymode"));

    WxMaPreAddOrderRequest preAddReq = new WxMaPreAddOrderRequest();
    preAddReq.setWxStoreId("WX_S1");
    preAddReq.setUserName("寄件保密人");
    preAddReq.setUserPhone("13911112222");
    preAddReq.setUserAddress("保密大厦10层");
    assertFalse(preAddReq.toString().contains("寄件保密人"));
    assertFalse(preAddReq.toString().contains("13911112222"));
    assertFalse(preAddReq.toString().contains("保密大厦10层"));
    respRef.set("{\"fee\":100}");
    assertNotNull(intra.preAddOrder(preAddReq));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/preaddorder"));

    WxMaAddOrderRequest addReq = new WxMaAddOrderRequest();
    addReq.setWxStoreId("WX_S1");
    addReq.setUserOpenid("op_intra_secret");
    addReq.setCallbackUrl("https://cb.example/secret");
    addReq.setUserPhone("13911112222");
    assertFalse(addReq.toString().contains("op_intra_secret"));
    assertFalse(addReq.toString().contains("13911112222"));
    assertFalse(addReq.toString().contains("cb.example"));
    respRef.set("{\"wx_order_id\":\"WO1\"}");
    assertEquals(intra.addOrder(addReq).getWxOrderId(), "WO1");
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/addorder"));

    respRef.set("{\"wx_order_id\":\"WO1\",\"fetch_code\":\"9988\",\"recv_code\":\"7766\","
      + "\"transporter_info\":{\"transporter_name\":\"骑手张\",\"transporter_phone\":\"13600001111\"},"
      + "\"store_info\":{\"wx_store_id\":\"WX_S1\",\"address\":\"门店秘址\",\"phone_num\":\"021-8888\"},"
      + "\"receiver_info\":{\"receiver_name\":\"收件李\",\"address\":\"收件秘址\",\"phone_num\":\"13700002222\"}}");
    WxMaOrder orderRes = intra.queryOrderByWxOrderId("WO1");
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/queryorder"));
    assertFalse(orderRes.toString().contains("9988"));
    assertFalse(orderRes.toString().contains("7766"));
    assertFalse(orderRes.toString().contains("13600001111"));
    assertFalse(orderRes.toString().contains("13700002222"));
    assertFalse(orderRes.getTransporterInfo().toString().contains("骑手张"));
    assertFalse(orderRes.getStoreInfo().toString().contains("门店秘址"));
    assertFalse(orderRes.getReceiverInfo().toString().contains("收件秘址"));

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(orderRes);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      WxMaOrder decoded = (WxMaOrder) ois.readObject();
      assertEquals(decoded.getWxOrderId(), "WO1");
    }

    respRef.set("{\"deductfee\":0}");
    assertNotNull(intra.cancelOrderByWxOrderId("WO1", 1, "cancel"));
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/cancelorder"));

    respRef.set("{\"support_list\":[{\"city_name\":\"上海\"}]}");
    assertEquals(intra.getCity(null).size(), 1);
    assertTrue(uriRef.get().endsWith("/cgi-bin/express/intracity/getcity"));

    // 空参拒斥与异常脱敏
    expectThrows(WxErrorException.class, () -> intra.createStore(null));
    expectThrows(WxErrorException.class, () -> intra.updateStore(null));
    expectThrows(WxErrorException.class, () -> intra.storeCharge(null));
    expectThrows(WxErrorException.class, () -> intra.storeRefund(null));
    expectThrows(WxErrorException.class, () -> intra.setPayMode(null));
    expectThrows(WxErrorException.class, () -> intra.preAddOrder(null));
    expectThrows(WxErrorException.class, () -> intra.addOrder(null));
    expectThrows(WxErrorException.class, () -> intra.queryOrderByWxOrderId(" "));
    expectThrows(WxErrorException.class, () -> intra.cancelOrderByStoreOrderId(" ", "s1", 1, null));
    expectThrows(WxErrorException.class, () -> intra.mockNotify(null));

    WxErrorException intraErr = expectThrows(WxErrorException.class, () -> intra.queryOrderByWxOrderId("trigger_sanitize"));
    assertFalse(intraErr.getMessage().contains("tok_intra_secret"));

    // 敏感路由覆盖校验
    WxMaServiceHttpClientImpl sensitiveCheck = new WxMaServiceHttpClientImpl();
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/sec/order/upload_shipping_info?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/sec/order/get_order?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/express/delivery/open_msg/trace_waybill?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/express/intracity/addorder?access_token=t"));
  }
}
