package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result.JsapiResult;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class PayJsapiTest {
  private static final String URL = "/wechat/pay/orders/shop-1/jsapi";
  private static final String CALLBACK = "https://example.org/wechat/pay/notify";

  private static MockMvc endpoint(WxPayService pay, PayJsapiService.Orders orders) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.getConfig().getAppId()).thenReturn("app");
    when(pay.getConfig().getNotifyUrl()).thenReturn(CALLBACK);
    return MockMvcBuilders.standaloneSetup(new PayJsapiController(new PayJsapiService(pay, orders))).build();
  }

  private static JsapiResult launch() {
    return new JsapiResult().setAppId("app").setTimeStamp("123").setNonceStr("nonce")
        .setPackageValue("prepay_id=mock").setPrepayId("mock").setSignType("RSA").setPaySign("mock-signature");
  }

  @Test
  public void claimOnceAndUseServerFields() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayJsapiService.Orders orders = mock(PayJsapiService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayJsapiService.Order(1259, "buyer-open", "order")).thenReturn(null);
    when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(launch());
    mvc.perform(post(URL).principal(() -> "buyer").param("profit_sharing", "true").param("total", "1").param("openid", "other")
        .param("notifyUrl", "http://example.org/ignored"))
        .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"));
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.JSAPI), request.capture());
    assertEquals(request.getValue().getAppid(), "app");
    assertEquals(request.getValue().getMchid(), "merchant");
    assertEquals(request.getValue().getAmount().getTotal().intValue(), 1259);
    assertEquals(request.getValue().getAmount().getCurrency(), "CNY");
    assertEquals(request.getValue().getOutTradeNo(), "shop-1");
    assertEquals(request.getValue().getPayer().getOpenid(), "buyer-open");
    assertEquals(request.getValue().getNotifyUrl(), CALLBACK);
    assertNull(request.getValue().getSettleInfo());
    verify(orders).recordPrepay("merchant", "shop-1", "mock");
  }

  @Test
  public void rejectUnauthorizedOrInvalidOrderAndAvoidRetry() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayJsapiService.Orders orders = mock(PayJsapiService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "other")).andExpect(status().isConflict());
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayJsapiService.Order(0, "buyer-open", "order"),
            new PayJsapiService.Order(300, "buyer-open", "order"));
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    verify(pay, never()).createOrderV3(any(), any());
    when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenThrow(new WxPayException("mock"));
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isBadGateway())
        .andExpect(content().string(""));
    verify(pay).createOrderV3(eq(TradeTypeEnum.JSAPI), any());
    verify(orders, never()).recordPrepay(anyString(), anyString(), anyString());
  }

  @Test
  public void returnSixLaunchStrings() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayJsapiService.Orders orders = mock(PayJsapiService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayJsapiService.Order(300, "buyer-open", "order"));
    when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(launch());
    String body = mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
    JsonObject fields = new Gson().fromJson(body, JsonObject.class);
    assertEquals(fields.size(), 6);
    assertTrue(fields.entrySet().stream().allMatch(e -> e.getValue().getAsJsonPrimitive().isString()));
    assertEquals(fields.get("appId").getAsString(), "app");
    assertEquals(fields.get("timeStamp").getAsString(), launch().getTimeStamp());
    assertEquals(fields.get("nonceStr").getAsString(), "nonce");
    assertEquals(fields.get("package").getAsString(), "prepay_id=mock");
    assertEquals(fields.get("signType").getAsString(), "RSA");
    assertEquals(fields.get("paySign").getAsString(), launch().getPaySign());
  }

  @Test
  public void rejectInvalidLaunchWithoutRecordingOrRetrying() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayJsapiService.Orders orders = mock(PayJsapiService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    JsapiResult[] invalid = {null, launch().setAppId("other"), launch().setPrepayId(" "),
        launch().setPackageValue("prepay_id=other"), launch().setTimeStamp(null),
        launch().setNonceStr(""), launch().setSignType("MD5"), launch().setPaySign(" ")};
    for (int i = 0; i < invalid.length; i++) {
      String no = "shop-" + i;
      when(orders.claim("buyer", no, "merchant", "app"))
          .thenReturn(new PayJsapiService.Order(300, "buyer-open", "order"));
      when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(invalid[i]);
      mvc.perform(post("/wechat/pay/orders/{orderNo}/jsapi", no).principal(() -> "buyer"))
          .andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
    verify(pay, times(invalid.length)).createOrderV3(eq(TradeTypeEnum.JSAPI), any());
    verify(orders, never()).recordPrepay(anyString(), anyString(), anyString());
  }

  @Test
  public void markProfitSharingFromServerOrderOnly() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayJsapiService.Orders orders = mock(PayJsapiService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayJsapiService.Order(1259, "buyer-open", "order", true));
    when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(launch());
    mvc.perform(post(URL).principal(() -> "buyer").param("profit_sharing", "false"))
        .andExpect(status().isOk());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.JSAPI), request.capture());
    JsonObject json = new Gson().toJsonTree(request.getValue()).getAsJsonObject();
    assertTrue(json.getAsJsonObject("settle_info").get("profit_sharing").getAsBoolean());
  }
}
