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

public class WxMaExpressProviderTest {

  @Test
  public void updateBusinessUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/service/business/update";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaBaseResponse result = express.updateBusiness(WxMaExpressUpdateBusinessRequest.builder()
        .shopAppId("FAKE_SHOP").bizId("FAKE_BIZ").resultCode(2).resultMsg("资料缺失").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"shop_app_id\":\"FAKE_SHOP\",\"biz_id\":\"FAKE_BIZ\",\"result_code\":2,\"result_msg\":\"资料缺失\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void updatePathUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/path/update";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaBaseResponse result = express.updatePath(WxMaExpressUpdatePathRequest.builder()
        .token("FAKE_TOKEN").waybillId("FAKE_WAYBILL").actionTime(2200000000L).actionType(300002).actionMsg("正在派送").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"token\":\"FAKE_TOKEN\",\"waybill_id\":\"FAKE_WAYBILL\",\"action_time\":2200000000,\"action_type\":300002,"
        + "\"action_msg\":\"正在派送\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void previewTemplateUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/template/preview";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"waybill_id\":\"FAKE_WAYBILL\",\"rendered_waybill_template\":\"dGVzdA==\"}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaExpressPreviewTemplateResult result = express.previewTemplate(WxMaExpressPreviewTemplateRequest.builder()
        .waybillId("FAKE_WAYBILL").waybillTemplate("dGVzdA==").waybillData("FAKE_DATA")
        .custom(WxMaExpressAddOrderRequest.builder().orderId("FAKE_ORDER").addSource(0).build()).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"waybill_id\":\"FAKE_WAYBILL\",\"waybill_template\":\"dGVzdA==\",\"waybill_data\":\"FAKE_DATA\","
        + "\"custom\":{\"order_id\":\"FAKE_ORDER\",\"add_source\":0}}"));
    assertEquals(result.getWaybillId(), "FAKE_WAYBILL");
    assertEquals(result.getRenderedWaybillTemplate(), "dGVzdA==");
  }

  @Test
  public void getContactUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/contact/get";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"waybill_id\":\"FAKE_WAYBILL\",\"sender\":{\"address\":\"寄件地址\",\"name\":\"寄件人\",\"tel\":\"FAKE_LANDLINE\","
        + "\"mobile\":\"FAKE_MOBILE\"},\"receiver\":{\"address\":\"收件地址\",\"name\":\"收件人\",\"tel\":\"FAKE_RECEIVER_LANDLINE\","
        + "\"mobile\":\"FAKE_RECEIVER_MOBILE\"}}");
    WxMaExpressService express = new WxMaExpressServiceImpl(service);
    WxMaExpressGetContactResult result = express.getContact(WxMaExpressGetContactRequest.builder().token("FAKE_TOKEN").waybillId("FAKE_WAYBILL").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"token\":\"FAKE_TOKEN\",\"waybill_id\":\"FAKE_WAYBILL\"}"));
    assertEquals(result.getWaybillId(), "FAKE_WAYBILL");
    assertEquals(result.getSender().getMobile(), "FAKE_MOBILE");
    assertEquals(result.getSender().getTel(), "FAKE_LANDLINE");
    assertEquals(result.getReceiver().getName(), "收件人");
    assertEquals(result.getReceiver().getAddress(), "收件地址");
  }
}
