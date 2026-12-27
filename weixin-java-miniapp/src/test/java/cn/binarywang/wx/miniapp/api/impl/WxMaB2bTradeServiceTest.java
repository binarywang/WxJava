package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaB2bService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.b2b.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaB2bTradeServiceTest {
  private final WxMaService client = mock(WxMaService.class);
  private final WxMaB2bService service = new WxMaB2bServiceImpl(client);

  @Test
  public void getAppKey() throws Exception {
    WxMaB2bGetAppKeyRequest request = new WxMaB2bGetAppKeyRequest()
      .setMchid("m");
    when(client.post("https://api.weixin.qq.com/retail/B2b/getappkey",
      "{\"mchid\":\"m\"}"))
      .thenReturn("{\"errcode\":0,\"sandbox_appkey\":\"test-key\"}");
    assertEquals(service.getAppKey(request).getSandboxAppkey(), "test-key");
  }

  @Test
  public void getOrder() throws Exception {
    WxMaB2bGetOrderRequest request = new WxMaB2bGetOrderRequest()
      .setMchid("m")
      .setOutTradeNo("t");
    when(client.post("https://api.weixin.qq.com/retail/B2b/getorder"
      + "?pay_sig=38bc9a74399985a97d7a9e3c7070e7664bb74da9168212910a17a5ae294c4bcc",
      "{\"mchid\":\"m\",\"out_trade_no\":\"t\"}"))
      .thenReturn("{\"errcode\":0,\"amount\":{\"order_amount\":5000000000}}");
    assertEquals(service.getOrder(request, "test-key").getAmount().getOrderAmount().longValue(), 5000000000L);
  }

  @Test
  public void closeOrder() throws Exception {
    WxMaB2bGetOrderRequest request = new WxMaB2bGetOrderRequest()
      .setMchid("m")
      .setOrderId("id");
    when(client.post("https://api.weixin.qq.com/retail/B2b/closeb2border"
      + "?pay_sig=582321c7f6208a367eaef9f3582e36329a90d4f5c92f4e6fbea62edee43af22a",
      "{\"mchid\":\"m\",\"order_id\":\"id\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.closeOrder(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void refund() throws Exception {
    WxMaB2bRefundRequest request = new WxMaB2bRefundRequest()
      .setMchid("m")
      .setOrderId("id")
      .setOutRefundNo("r")
      .setRefundAmount(30L)
      .setRefundFrom(1)
      .setDescription("测试&<>");
    when(client.post("https://api.weixin.qq.com/retail/B2b/refund"
      + "?pay_sig=5026048ce2f9aca9577226fd22d509b269b8ad50f736cfc4856f54a52fd92046",
      "{\"mchid\":\"m\",\"order_id\":\"id\",\"out_refund_no\":\"r\",\"refund_amount\":30,"
      + "\"refund_from\":1,\"description\":\"测试&<>\"}"))
      .thenReturn("{\"errcode\":0,\"refund_id\":\"refund\"}");
    assertEquals(service.refund(request, "test-key").getRefundId(), "refund");
  }

  @Test
  public void getRefund() throws Exception {
    WxMaB2bGetRefundRequest request = new WxMaB2bGetRefundRequest()
      .setMchid("m")
      .setOutRefundNo("r");
    when(client.post("https://api.weixin.qq.com/retail/B2b/getrefund"
      + "?pay_sig=5ccc55373e6e608df18e51b3dacb71df8f591899c082a1b5870bf8977fa736ca",
      "{\"mchid\":\"m\",\"out_refund_no\":\"r\"}"))
      .thenReturn("{\"errcode\":0,\"amount\":{\"order_amount\":500}}");
    assertEquals(service.getRefund(request, "test-key").getAmount().getOrderAmount().longValue(), 500L);
  }
}
