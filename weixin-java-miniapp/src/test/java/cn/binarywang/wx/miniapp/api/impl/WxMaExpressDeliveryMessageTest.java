package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaExpressService;
import cn.binarywang.wx.miniapp.api.WxMaService;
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

public class WxMaExpressDeliveryMessageTest {

  @Test
  public void deliveryUserQueryUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/userquery";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"exist\":1}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaExpressDeliveryUserBindingResult result = express.deliveryUserQuery(WxMaExpressDeliveryUserQueryRequest.builder().phone("FAKE_PHONE").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"phone\":\"FAKE_PHONE\"}"));
    assertEquals(result.getExist(), Integer.valueOf(1));
  }

  @Test
  public void deliveryPathNotifyUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/pathnotify";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"exist\":0}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaExpressDeliveryUserBindingResult result = express.deliveryPathNotify(WxMaExpressDeliveryPathNotifyRequest.builder().waybillId("FAKE_WAYBILL").createTime(2200000000L)
        .sender(WxMaExpressDeliveryPathNotifyRequest.Party.builder().province("甲省").city("甲市").area("甲区").build())
        .receiver(WxMaExpressDeliveryPathNotifyRequest.Party.builder().name("示例收件人").phone("FAKE_PHONE")
          .province("乙省").city("乙市").area("乙区").street("示例街道").id("FAKE_ADDRESS").build())
        .path(WxMaExpressDeliveryPathNotifyRequest.PathNode.builder().actionTime(2200000050L).actionType(300002)
          .actionMsg("正在派送").deliveryCourierName("示例派件员").deliveryCourierPhone("FAKE_COURIER_PHONE").build()).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"waybill_id\":\"FAKE_WAYBILL\",\"create_time\":2200000000,\"sender\":{\"province\":\"甲省\",\"city\":\"甲市\","
        + "\"area\":\"甲区\"},\"receiver\":{\"name\":\"示例收件人\",\"phone\":\"FAKE_PHONE\",\"province\":\"乙省\",\"city\":\"乙市\","
        + "\"area\":\"乙区\",\"street\":\"示例街道\",\"id\":\"FAKE_ADDRESS\"},\"path\":{\"action_time\":2200000050,"
        + "\"action_type\":300002,\"action_msg\":\"正在派送\",\"delivery_courier_name\":\"示例派件员\","
        + "\"delivery_courier_phone\":\"FAKE_COURIER_PHONE\"}}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
    assertEquals(result.getExist(), Integer.valueOf(0));
  }
}
