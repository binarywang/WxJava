package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaCustomserviceWorkService;
import cn.binarywang.wx.miniapp.api.WxMaEmployeeRelationService;
import cn.binarywang.wx.miniapp.api.WxMaImmediateDeliveryService;
import cn.binarywang.wx.miniapp.api.WxMaKefuService;
import cn.binarywang.wx.miniapp.api.WxMaMediaService;
import cn.binarywang.wx.miniapp.api.WxMaMsgService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaKefuMessage;
import cn.binarywang.wx.miniapp.bean.customservice.WxMaCustomserviceResult;
import cn.binarywang.wx.miniapp.bean.delivery.AbnormalConfirmRequest;
import cn.binarywang.wx.miniapp.bean.delivery.AddOrderRequest;
import cn.binarywang.wx.miniapp.bean.delivery.AddOrderResponse;
import cn.binarywang.wx.miniapp.bean.delivery.AddTipRequest;
import cn.binarywang.wx.miniapp.bean.delivery.AddTipResponse;
import cn.binarywang.wx.miniapp.bean.delivery.BindAccountResponse;
import cn.binarywang.wx.miniapp.bean.delivery.CancelOrderRequest;
import cn.binarywang.wx.miniapp.bean.delivery.CancelOrderResponse;
import cn.binarywang.wx.miniapp.bean.delivery.DeliveryUpdateOrderRequest;
import cn.binarywang.wx.miniapp.bean.delivery.FollowWaybillRequest;
import cn.binarywang.wx.miniapp.bean.delivery.GetAllImmeDeliveryResponse;
import cn.binarywang.wx.miniapp.bean.delivery.GetOrderRequest;
import cn.binarywang.wx.miniapp.bean.delivery.GetOrderResponse;
import cn.binarywang.wx.miniapp.bean.delivery.MockUpdateOrderRequest;
import cn.binarywang.wx.miniapp.bean.delivery.PreAddOrderResponse;
import cn.binarywang.wx.miniapp.bean.delivery.TraceWaybillRequest;
import cn.binarywang.wx.miniapp.bean.delivery.WaybillGoodsInfo;
import cn.binarywang.wx.miniapp.bean.delivery.WxMaDeliveryAgent;
import cn.binarywang.wx.miniapp.bean.employee.WxMaSendEmployeeMsgRequest;
import cn.binarywang.wx.miniapp.bean.employee.WxMaUnbindEmployeeRequest;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfInfo;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfList;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfSessionList;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfAccountRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfSessionRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfTypingRequest;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.Serializable;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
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
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 小程序即时配送（#75~#85）、客服与微信客服（#86~#94）及用工关系（#95）离线审计单测.
 */
public class WxMaDeliveryKefuEmployeeBatch2AuditTest {

  @Test
  @SuppressWarnings("unchecked")
  public void shouldHandleImmediateDeliveryApisSafely() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"resultcode\":0,\"resultmsg\":\"ok\"}");

    WxMaService maService = mock(WxMaService.class);
    when(maService.post(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String body = inv.getArgument(1);
      uriRef.set(url);
      bodyRef.set(body);
      if (body != null && body.contains("trigger_sanitize")) {
        throw new WxErrorException("请求失败 access_token=tok_deliv_secret");
      }
      return respRef.get();
    });
    when(maService.post(anyString(), any(Object.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      Object req = inv.getArgument(1);
      String json = WxMaGsonBuilder.create().toJson(req);
      uriRef.set(url);
      bodyRef.set(json);
      if (json.contains("trigger_sanitize")) {
        throw new WxErrorException("请求失败 access_token=tok_deliv_secret");
      }
      return respRef.get();
    });

    WxMaImmediateDeliveryService delivery = new WxMaImmediateDeliveryServiceImpl(maService);

    // #75 getAllImmeDelivery
    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\",\"list\":[{\"delivery_id\":\"SFTC\",\"delivery_name\":\"顺丰同城\"}]}");
    GetAllImmeDeliveryResponse allImme = delivery.getAllImmeDelivery();
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/delivery/getall");
    assertEquals(allImme.getList().size(), 1);
    assertEquals(allImme.getList().get(0).getDeliveryId(), "SFTC");

    // #81 preAddOrder & #76 addOrder & #83 reOrder + 脱敏
    AddOrderRequest orderReq = new AddOrderRequest();
    orderReq.setDeliveryToken("pre_token_secret_123");
    orderReq.setShopId("shop_001").setAppSecret("app_secret_999").setShopOrderId("ord_001")
      .setDeliveryId("SFTC").setOpenid("secret_openid_deliv").setShopNo("store_1");
    orderReq.setSender(new AddOrderRequest.Sender()
      .setName("寄件张三").setCity("上海").setAddress("保密街道1号").setAddressDetail("保密室101")
      .setLng(new BigDecimal("121.123456")).setLat(new BigDecimal("31.123456")).setPhone("13800001111"));
    orderReq.setReceiver(new AddOrderRequest.Receiver()
      .setName("收件李四").setCity("上海").setAddress("保密大厦2号").setAddressDetail("保密室202")
      .setLng(new BigDecimal("121.654321")).setLat(new BigDecimal("31.654321")).setPhone("13900002222"));

    assertFalse(orderReq.toString().contains("app_secret_999"));
    assertFalse(orderReq.toString().contains("secret_openid_deliv"));
    assertFalse(orderReq.toString().contains("pre_token_secret_123"));
    assertFalse(orderReq.toString().contains("13800001111"));
    assertFalse(orderReq.getSender().toString().contains("寄件张三"));
    assertFalse(orderReq.getSender().toString().contains("13800001111"));
    assertFalse(orderReq.getReceiver().toString().contains("收件李四"));
    assertFalse(orderReq.getReceiver().toString().contains("保密大厦2号"));

    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\",\"fee\":8.5,\"deliverfee\":10.0,\"couponFee\":1.5,"
      + "\"insurancefee\":0.5,\"distance\":1200,\"delivery_token\":\"tok_pre_xyz\",\"dispatch_duration\":300}");
    PreAddOrderResponse preAddResp = delivery.preAddOrder(orderReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/pre_add");
    assertEquals(preAddResp.getDeliveryToken(), "tok_pre_xyz");
    assertEquals(preAddResp.getCouponFee(), new BigDecimal("1.5"));
    assertEquals(preAddResp.getInsuranceFee(), new BigDecimal("0.5"));
    assertFalse(preAddResp.toString().contains("tok_pre_xyz"));

    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\",\"waybill_id\":\"WB_001\",\"fee\":8.5}");
    AddOrderResponse addResp = delivery.addOrder(orderReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/add");
    assertEquals(addResp.getWaybillId(), "WB_001");
    assertTrue(bodyRef.get().contains("\"delivery_token\":\"pre_token_secret_123\""));

    AddOrderResponse reResp = delivery.reOrder(orderReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/readd");
    assertEquals(reResp.getWaybillId(), "WB_001");

    // #77 addTips
    AddTipRequest tipReq = new AddTipRequest().setWaybillId("WB_001").setTips(new BigDecimal("5.0")).setRemark("加急");
    tipReq.setShopId("shop_001").setAppSecret("app_secret_999").setShopOrderId("ord_001").setShopNo("store_1");
    assertFalse(tipReq.toString().contains("app_secret_999"));
    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\"}");
    AddTipResponse tipResp = delivery.addTip(tipReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/addtips");
    assertTrue(tipResp.success());

    // #82 preCancelOrder & #78 cancelOrder
    CancelOrderRequest cancelReq = new CancelOrderRequest().setWaybillId("WB_001").setCancelReasonId(1).setCancelReason("不需要");
    cancelReq.setShopId("shop_001").setAppSecret("app_secret_999").setShopOrderId("ord_001");
    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\",\"deduct_fee\":2.0,\"desc\":\"扣除2元\"}");
    CancelOrderResponse preCancelResp = delivery.preCancelOrder(cancelReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/precancel");
    assertEquals(preCancelResp.getDeductFee(), new BigDecimal("2.0"));
    delivery.cancelOrder(cancelReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/cancel");

    // #79 abnormalConfirm
    AbnormalConfirmRequest abReq = new AbnormalConfirmRequest().setWaybillId("WB_001").setRemark("已收回");
    abReq.setShopId("shop_001").setAppSecret("app_secret_999").setShopOrderId("ord_001");
    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\"}");
    assertTrue(delivery.abnormalConfirm(abReq).success());
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/confirm_return");

    // #80 getOrder & 骑手脱敏
    GetOrderRequest getOrderReq = new GetOrderRequest();
    getOrderReq.setShopId("shop_001").setAppSecret("app_secret_999").setShopOrderId("ord_001");
    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\",\"order_status\":301,\"waybill_id\":\"WB_001\","
      + "\"rider_name\":\"骑手王\",\"rider_phone\":\"13700003333\",\"rider_lng\":121.5,\"rider_lat\":31.2}");
    GetOrderResponse getOrderResp = delivery.getOrder(getOrderReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/order/get");
    assertEquals(getOrderResp.getRiderName(), "骑手王");
    assertFalse(getOrderResp.toString().contains("骑手王"));
    assertFalse(getOrderResp.toString().contains("13700003333"));

    // #84 getBindAccount
    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\",\"shop_list\":[]}");
    BindAccountResponse bindResp = delivery.getBindAccount();
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/shop/get");
    assertTrue(bindResp.success());

    // #85 mockUpdateOrder 含 actionMsg
    MockUpdateOrderRequest mockReq = new MockUpdateOrderRequest()
      .setShopOrderId("ord_001").setActionTime(1700000000L).setOrderStatus(302).setActionMsg("已送达");
    respRef.set("{\"resultcode\":0,\"resultmsg\":\"ok\"}");
    assertTrue(delivery.mockUpdateOrder(mockReq).success());
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/express/local/business/test_update_order");
    assertTrue(bodyRef.get().contains("\"action_msg\":\"已送达\""));

    // 其他 delivery Bean 脱敏与序列化
    DeliveryUpdateOrderRequest updReq = new DeliveryUpdateOrderRequest()
      .setWxToken("wx_tok_secret").setAgent(new DeliveryUpdateOrderRequest.Agent().setName("骑手A").setPhone("13600004444"));
    assertFalse(updReq.toString().contains("wx_tok_secret"));
    assertFalse(updReq.getAgent().toString().contains("13600004444"));
    WxMaDeliveryAgent agent = new WxMaDeliveryAgent().setName("骑手B").setPhone("13500005555");
    assertFalse(agent.toString().contains("13500005555"));
    FollowWaybillRequest followReq = FollowWaybillRequest.builder()
      .openid("op_follow").senderPhone("13100001111").receiverPhone("13200002222").build();
    assertFalse(followReq.toString().contains("op_follow"));
    assertFalse(followReq.toString().contains("13200002222"));
    TraceWaybillRequest traceReq = TraceWaybillRequest.builder()
      .openid("op_trace").senderPhone("13100001111").receiverPhone("13200002222").build();
    assertFalse(traceReq.toString().contains("op_trace"));
    assertTrue(Serializable.class.isAssignableFrom(WaybillGoodsInfo.GoodsItem.class));

    // 空参拒斥与异常脱敏
    expectThrows(WxErrorException.class, () -> delivery.addOrder(null));
    expectThrows(WxErrorException.class, () -> delivery.preAddOrder(null));
    expectThrows(WxErrorException.class, () -> delivery.reOrder(null));
    expectThrows(WxErrorException.class, () -> delivery.addTip(null));
    expectThrows(WxErrorException.class, () -> delivery.preCancelOrder(null));
    expectThrows(WxErrorException.class, () -> delivery.cancelOrder(null));
    expectThrows(WxErrorException.class, () -> delivery.abnormalConfirm(null));
    expectThrows(WxErrorException.class, () -> delivery.getOrder(null));
    expectThrows(WxErrorException.class, () -> delivery.mockUpdateOrder(null));
    expectThrows(WxErrorException.class, () -> delivery.bindLocalAccount(" "));

    AddOrderRequest sanitizeReq = new AddOrderRequest();
    sanitizeReq.setShopId("shop_001").setAppSecret("app_secret").setShopOrderId("trigger_sanitize");
    WxErrorException delivErr = expectThrows(WxErrorException.class, () -> delivery.addOrder(sanitizeReq));
    assertFalse(delivErr.getMessage().contains("tok_deliv_secret"));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void shouldHandleKefuMediaWorkAndEmployeeApisSafely() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> queryRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaService maService = mock(WxMaService.class);
    RequestHttp requestHttp = mock(RequestHttp.class);
    when(requestHttp.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(maService.getRequestHttp()).thenReturn(requestHttp);

    when(maService.get(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String query = inv.getArgument(1);
      uriRef.set(url);
      queryRef.set(query);
      if ((url != null && url.contains("trigger_sanitize")) || (query != null && query.contains("trigger_sanitize"))) {
        throw new WxErrorException("GET错误 access_token=tok_kefu_secret");
      }
      return respRef.get();
    });
    when(maService.post(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String body = inv.getArgument(1);
      uriRef.set(url);
      bodyRef.set(body);
      if (body != null && body.contains("trigger_sanitize")) {
        throw new WxErrorException("POST错误 access_token=tok_kefu_secret");
      }
      return respRef.get();
    });
    when(maService.post(anyString(), any(com.google.gson.JsonObject.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String body = inv.getArgument(1).toString();
      uriRef.set(url);
      bodyRef.set(body);
      if (body.contains("trigger_sanitize")) {
        throw new WxErrorException("POST错误 access_token=tok_work_secret");
      }
      return respRef.get();
    });
    when(maService.upload(anyString(), any(CommonUploadParam.class))).thenAnswer(inv -> {
      uriRef.set(inv.getArgument(0));
      return "{\"type\":\"image\",\"media_id\":\"MID_UPLOAD_01\",\"created_at\":1700000000}";
    });
    File downloadedFile = new File("downloaded.tmp");
    when(maService.execute(any(RequestExecutor.class), anyString(), anyString())).thenAnswer(inv -> {
      uriRef.set(inv.getArgument(1));
      queryRef.set(inv.getArgument(2));
      return downloadedFile;
    });

    // #86, #90, #91 客服账号
    WxMaKefuService kefu = new WxMaKefuServiceImpl(maService);
    respRef.set("{\"kf_list\":[{\"kf_account\":\"kf1@wx\",\"kf_nick\":\"客服1\",\"kf_wx\":\"wx_secret_1\","
      + "\"invite_wx\":\"inv_secret_2\",\"kf_openid\":\"kfop_secret_3\"}]}");
    WxMaKfList kfList = kefu.kfList("biz 1&2");
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/customservice/getkflist");
    assertEquals(queryRef.get(), "business_id=biz+1%262");
    WxMaKfInfo info = kfList.getKfList().get(0);
    assertEquals(info.getKfOpenid(), "kfop_secret_3");
    assertFalse(info.toString().contains("wx_secret_1"));
    assertFalse(info.toString().contains("inv_secret_2"));
    assertFalse(info.toString().contains("kfop_secret_3"));
    // 验证保留 8 参构造器兼容
    assertNotNull(new WxMaKfInfo("a", "b", "c", "d", "w", "i", 1L, "waiting"));

    WxMaKfAccountRequest accReq = WxMaKfAccountRequest.builder()
      .kfAccount("kf1@wx").kfNick("客服昵称").kfPwd("pwd_secret_888").businessId("biz_9").build();
    assertFalse(accReq.toString().contains("pwd_secret_888"));
    assertNotNull(new WxMaKfAccountRequest("kf1@wx", "客服", "pwd"));
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\"}");
    assertTrue(kefu.kfAccountAdd(accReq));
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/customservice/kfaccount/add");
    assertTrue(bodyRef.get().contains("\"nickname\":\"客服昵称\""));
    assertNull(accReq.getNickname()); // 确认未篡改调用方原始入参

    assertTrue(kefu.kfAccountDel("kf 1@wx"));
    assertTrue(uriRef.get().endsWith("kf_account=kf+1%40wx"));
    assertTrue(kefu.kfAccountDel("kf1@wx", "biz_9"));
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/customservice/kfaccount/del");
    assertTrue(bodyRef.get().contains("\"business_id\":\"biz_9\""));

    expectThrows(WxErrorException.class, () -> kefu.kfAccountAdd(null));
    expectThrows(WxErrorException.class, () -> kefu.kfAccountDel(" "));
    expectThrows(WxErrorException.class, () -> kefu.kfAccountDel(" ", "biz_9"));
    expectThrows(WxErrorException.class, () -> kefu.kfSessionGet(" "));
    expectThrows(WxErrorException.class, () -> kefu.kfSessionList(" "));
    WxErrorException kfErr = expectThrows(WxErrorException.class, () -> kefu.kfList("trigger_sanitize"));
    assertFalse(kfErr.getMessage().contains("tok_kefu_secret"));

    // 会话与输入状态 Bean 脱敏
    WxMaKfSessionRequest sessReq = WxMaKfSessionRequest.builder().kfAccount("kf1").openid("op_sess_secret").build();
    assertFalse(sessReq.toString().contains("op_sess_secret"));
    WxMaKfSessionList.SessionInfo sessInfo = WxMaKfSessionList.SessionInfo.builder().openid("op_sess_secret").build();
    assertFalse(sessInfo.toString().contains("op_sess_secret"));
    WxMaKfTypingRequest typingReq = WxMaKfTypingRequest.builder().touser("op_type_secret").command("Typing").build();
    assertFalse(typingReq.toString().contains("op_type_secret"));

    // #87, #88 临时素材上传下载 + 编码 + 空参校验
    WxMaMediaService media = new WxMaMediaServiceImpl(maService);
    WxMediaUploadResult upRes = media.uploadMedia("image & test", "txt",
      new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));
    assertEquals(upRes.getMediaId(), "MID_UPLOAD_01");
    assertTrue(uriRef.get().endsWith("type=image+%26+test"));
    assertNotNull(media.getMedia("MID 1&2"));
    assertEquals(queryRef.get(), "media_id=MID+1%262");
    expectThrows(WxErrorException.class, () -> media.getMedia(" "));
    expectThrows(WxErrorException.class, () -> media.uploadMedia(" ", "jpg", new ByteArrayInputStream(new byte[0])));
    expectThrows(WxErrorException.class, () -> media.uploadMedia("image", "jpg", null));
    expectThrows(WxErrorException.class, () -> media.uploadMedia("image", null));

    // #89 发送客服消息 + businessId + 脱敏
    WxMaMsgService msgService = new WxMaMsgServiceImpl(maService);
    WxMaKefuMessage kefuMsg = WxMaKefuMessage.newTextBuilder().toUser("op_msg_secret").content("保密回复").build();
    kefuMsg.setBusinessId("biz_msg_1");
    assertFalse(kefuMsg.toString().contains("op_msg_secret"));
    assertFalse(kefuMsg.toString().contains("保密回复"));
    assertTrue(msgService.sendKefuMsg(kefuMsg));
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/message/custom/send");
    assertTrue(bodyRef.get().contains("\"businessid\":\"biz_msg_1\""));
    expectThrows(WxErrorException.class, () -> msgService.sendKefuMsg(null));

    // #92~#94 微信客服绑定
    WxMaCustomserviceWorkService work = new WxMaCustomserviceWorkServiceImpl(maService);
    respRef.set("{\"errcode\":0,\"entityName\":\"示例主体\",\"corpid\":\"ww_secret_corp\",\"bindTime\":1700000}");
    WxMaCustomserviceResult workRes = work.getCustomservice();
    assertEquals(workRes.getCorpid(), "ww_secret_corp");
    assertFalse(workRes.toString().contains("ww_secret_corp"));
    assertNotNull(work.bindCustomservice("ww_corp_1"));
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/customservice/work/bind");
    assertNotNull(work.unbindCustomservice("ww_corp_1"));
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/customservice/work/unbind");
    expectThrows(WxErrorException.class, () -> work.bindCustomservice(" "));
    expectThrows(WxErrorException.class, () -> work.unbindCustomservice(" "));
    WxErrorException workErr = expectThrows(WxErrorException.class, () -> work.bindCustomservice("trigger_sanitize"));
    assertFalse(workErr.getMessage().contains("tok_work_secret"));

    // #95 用工消息推送与解绑
    WxMaEmployeeRelationService employee = new WxMaEmployeeRelationServiceImpl(maService);
    WxMaSendEmployeeMsgRequest empReq = WxMaSendEmployeeMsgRequest.newBuilder()
      .templateId("T1").page("p/1").touser("op_emp_secret").data("{\"secret\":\"123\"}").build();
    assertFalse(empReq.toString().contains("op_emp_secret"));
    assertFalse(empReq.toString().contains("{\"secret\":\"123\"}"));
    employee.sendEmployeeMsg(empReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/message/wxopen/employeerelationmsg/send");

    WxMaUnbindEmployeeRequest unbindEmpReq = WxMaUnbindEmployeeRequest.newBuilder()
      .openidList(Collections.singletonList("op_emp_secret")).build();
    assertFalse(unbindEmpReq.toString().contains("op_emp_secret"));
    employee.unbindEmployee(unbindEmpReq);
    expectThrows(WxErrorException.class, () -> employee.sendEmployeeMsg(null));
    expectThrows(WxErrorException.class, () -> employee.unbindEmployee(null));
    WxErrorException empErr = expectThrows(WxErrorException.class, () -> employee.sendEmployeeMsg(
      WxMaSendEmployeeMsgRequest.newBuilder().touser("trigger_sanitize").build()));
    assertFalse(empErr.getMessage().contains("tok_kefu_secret"));

    // 敏感路由覆盖校验
    WxMaServiceHttpClientImpl sensitiveCheck = new WxMaServiceHttpClientImpl();
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/express/local/business/order/add"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/customservice/getkflist"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/message/custom/send"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/customservice/kfaccount/add"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/customservice/kfaccount/del"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/customservice/work/get"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/customservice/work/bind"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/message/wxopen/employeerelationmsg/send"));
  }
}
