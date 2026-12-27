package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaComplaintService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.complaint.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.math.BigInteger;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxMaTradeComplaintTest {

  @Test
  public void respondComplaintUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/minishop/bussiRespondComplaint";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaComplaintService api = new WxMaComplaintServiceImpl(service);
    WxMaBaseResponse result = api.respondComplaint(WxMaTradeRespondComplaintRequest.builder().complaintOrderId(new BigInteger("2921020570379436032"))
      .content("示例回应").bussiHandle(1).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"complaintOrderId\":2921020570379436032,\"content\":\"示例回应\",\"bussiHandle\":1}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void supplyComplaintProofUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/minishop/bussiSupplyProof";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaComplaintService api = new WxMaComplaintServiceImpl(service);
    WxMaBaseResponse result = api.supplyComplaintProof(WxMaTradeComplaintEvidenceRequest.builder().complaintOrderId(new BigInteger("2921020570379436032"))
      .mediaIdList(Collections.singletonList("FAKE_MEDIA")).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"complaintOrderId\":2921020570379436032,\"mediaIdList\":[\"FAKE_MEDIA\"]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void supplyComplaintRefundUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/minishop/bussiSupplyRefund";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaComplaintService api = new WxMaComplaintServiceImpl(service);
    WxMaBaseResponse result = api.supplyComplaintRefund(WxMaTradeComplaintRefundRequest.builder().complaintOrderId(new BigInteger("2921020570379436032"))
      .mediaIdList(Collections.singletonList("FAKE_MEDIA")).acceptReturn(1).returnId(new BigInteger("9223372036854775808")).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"complaintOrderId\":2921020570379436032,\"mediaIdList\":[\"FAKE_MEDIA\"],\"acceptReturn\":1,"
        + "\"returnId\":9223372036854775808}"));
    assertEquals(GsonParser.parse(body.getValue()).get("complaintOrderId").getAsString(), "2921020570379436032");
    assertEquals(GsonParser.parse(body.getValue()).get("returnId").getAsString(), "9223372036854775808");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void getComplaintOrderDetailUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/minishop/complaintOrderDetail";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, "complaintOrderId=FAKE%2F%2B%26%3D")).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"complaintOrder\":{\"complaintOrderId\":\"FAKE\",\"openId\":\"FAKE_OPENID\","
        + "\"createTime\":2200000000,\"phoneNumber\":\"08000000\",\"totalCost\":1213},\"item\":[{\"itemType\":1,"
        + "\"time\":2200000001,\"phoneNumber\":7000000}],\"returnBill\":{\"returnId\":\"FAKE_RETURN\","
        + "\"waybillId\":\"FAKE_WAYBILL\",\"deliveryName\":\"示例快递\",\"orderStatus\":4}}");
    WxMaComplaintService api = new WxMaComplaintServiceImpl(service);
    WxMaTradeComplaintOrderDetailResponse result = api.getComplaintOrderDetail("FAKE/+&=");
    verify(service).get(url, "complaintOrderId=FAKE%2F%2B%26%3D");
    assertEquals(result.getComplaintOrder().getOpenid(), "FAKE_OPENID");
    assertEquals(result.getComplaintOrder().getPhoneNumber(), "08000000");
    assertEquals(result.getComplaintOrder().getTotalCost(), "1213");
    assertEquals(result.getItem().get(0).getTime(), Long.valueOf(2200000001L));
    assertEquals(result.getItem().get(0).getPhoneNumber(), "7000000");
    assertEquals(result.getReturnBill().getReturnId(), "FAKE_RETURN");
  }

  @Test
  public void getSingleProgressObjectUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/minishop/complaintOrderDetail";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, "complaintOrderId=FAKE")).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"item\":{\"itemType\":1,\"content\":\"示例说明\"}}");
    WxMaComplaintService api = new WxMaComplaintServiceImpl(service);
    WxMaTradeComplaintOrderDetailResponse result = api.getComplaintOrderDetail("FAKE");
    verify(service).get(url, "complaintOrderId=FAKE");
    assertEquals(result.getItem().get(0).getContent(), "示例说明");
  }

  @Test
  public void appealComplaintUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/minishop/busiAppeal";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaComplaintService api = new WxMaComplaintServiceImpl(service);
    WxMaBaseResponse result = api.appealComplaint(WxMaTradeComplaintEvidenceRequest.builder().complaintOrderId(new BigInteger("2921020570379436032"))
      .content("示例申诉").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"complaintOrderId\":2921020570379436032,\"content\":\"示例申诉\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
