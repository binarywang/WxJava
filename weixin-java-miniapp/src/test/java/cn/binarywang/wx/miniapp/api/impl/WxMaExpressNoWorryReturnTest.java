package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaExpressDeliveryReturnService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.express.request.*;
import cn.binarywang.wx.miniapp.bean.express.result.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaExpressNoWorryReturnTest {

  @Test
  public void addReturnIdUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/no_worry_return/add";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"return_id\":\"FAKE_RETURN_ID\"}");
    WxMaExpressDeliveryReturnService express = new WxMaExpressDeliveryReturnServiceImpl(service);
    WxMaExpressReturnInfoResult result = express.addReturnId(request());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"shop_order_id\":\"FAKE_SHOP_ORDER\",\"openid\":\"FAKE_OPENID\",\"order_path\":\"pages/return\","
        + "\"order_price\":4900,\"wx_pay_id\":\"FAKE_INSURED_PAYMENT\",\"biz_addr\":{\"name\":\"门店\",\"address\":\"示例街道\","
        + "\"mobile\":\"FAKE_NUMBER\"},\"goods_list\":[{\"name\":\"示例商品\",\"url\":\"https://example.test/goods\"}]}"));
    assertEquals(result.getReturnId(), "FAKE_RETURN_ID");
  }

  @Test
  public void getReturnIdUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/no_worry_return/get";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"status\":\"1\",\"order_status\":0,\"waybill_id\":\"FAKE_WAYBILL\","
        + "\"delivery_id\":\"FAKE_CARRIER\",\"delivery_name\":\"示例快递\"}");
    WxMaExpressDeliveryReturnService express = new WxMaExpressDeliveryReturnServiceImpl(service);
    WxMaExpressReturnInfoResult result = express.getReturnId("FAKE_RETURN_ID");
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"return_id\":\"FAKE_RETURN_ID\"}"));
    assertEquals(result.getStatus(), "1");
    assertEquals(result.getOrderStatus(), "0");
    assertEquals(result.getWaybillId(), "FAKE_WAYBILL");
    assertEquals(result.getDeliveryId(), "FAKE_CARRIER");
    assertEquals(result.getDeliveryName(), "示例快递");
  }

  @Test
  public void unbindReturnIdUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/no_worry_return/unbind";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaExpressDeliveryReturnService express = new WxMaExpressDeliveryReturnServiceImpl(service);
    WxMaBaseResponse result = express.unbindReturnId("FAKE_RETURN_ID");
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"return_id\":\"FAKE_RETURN_ID\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }


  private WxMaExpressAddReturnIdRequest request() {
    WxMaExpressAddReturnIdRequest request = new WxMaExpressAddReturnIdRequest();
    request.setShopOrderId("FAKE_SHOP_ORDER");
    request.setOpenid("FAKE_OPENID");
    request.setOrderPath("pages/return");
    request.setOrderPrice(4900);
    request.setWxPayId("FAKE_INSURED_PAYMENT");
    WxMaExpressOrderPerson address = new WxMaExpressOrderPerson();
    address.setName("门店");
    address.setAddress("示例街道");
    address.setMobile("FAKE_NUMBER");
    request.setBizAddr(address);
    WxMaExpressReturnOrder goods = new WxMaExpressReturnOrder();
    goods.setName("示例商品");
    goods.setUrl("https://example.test/goods");
    request.setGoodsList(Collections.singletonList(goods));
    return request;
  }
}
