package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaExpressService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.express.request.*;
import cn.binarywang.wx.miniapp.bean.express.result.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaExpressScatterTest {

  @Test
  public void scatterCancelOrderUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/single_waybill/cancel_order";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaBaseResponse result = express.scatterCancelOrder(WxMaExpressScatterCancelOrderRequest.builder().token("FAKE_TOKEN").reason("示例原因").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"token\":\"FAKE_TOKEN\",\"reason\":\"示例原因\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void scatterUpdateOrderFeeUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/single_waybill/fee";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaBaseResponse result = express.scatterUpdateOrderFee(WxMaExpressScatterUpdateFeeRequest.builder()
        .token("FAKE_TOKEN").waybillId("FAKE_WAYBILL").needPay(2).fee(2500L).originalFee(2800L).baseFee(2000L)
        .insuredFee(500L).otherFee(300L).remark(1).payGoodsName("示例运费").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"token\":\"FAKE_TOKEN\",\"waybill_id\":\"FAKE_WAYBILL\",\"need_pay\":2,\"fee\":2500,\"original_fee\":2800,"
        + "\"base_fee\":2000,\"insured_fee\":500,\"other_fee\":300,\"remark\":1,\"pay_goods_name\":\"示例运费\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void scatterRefundOrderUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/single_waybill/refund_order";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaBaseResponse result = express.scatterRefundOrder(WxMaExpressScatterRefundOrderRequest.builder().token("FAKE_TOKEN").fee(430L).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"token\":\"FAKE_TOKEN\",\"fee\":430}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void scatterUpdateOrderStatusUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/single_waybill/update";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaBaseResponse result = express.scatterUpdateOrderStatus(WxMaExpressScatterUpdateStatusRequest.builder()
        .token("FAKE_TOKEN").waybillId("FAKE_WAYBILL").actionTime(2200000000L).actionType(90002).actionMsg("已分配")
        .pickupCourierName("示例取件员").pickupCourierPhone("FAKE_PICKUP_PHONE")
        .deliveryCourierName("示例派件员").deliveryCourierPhone("FAKE_DELIVERY_PHONE").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"token\":\"FAKE_TOKEN\",\"waybill_id\":\"FAKE_WAYBILL\",\"action_time\":2200000000,\"action_type\":90002,"
        + "\"action_msg\":\"已分配\",\"pickup_courier_name\":\"示例取件员\",\"pickup_courier_phone\":\"FAKE_PICKUP_PHONE\","
        + "\"delivery_courier_name\":\"示例派件员\",\"delivery_courier_phone\":\"FAKE_DELIVERY_PHONE\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
