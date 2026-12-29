package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result.AppResult;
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

public class PayAppTest {
  private static final String URL = "/wechat/pay/orders/shop-1/app";
  private static final String CALLBACK = "https://example.org/wechat/pay/notify";

  private static AppResult launch() {
    return new AppResult().setAppid("app").setPartnerId("merchant").setPrepayId("prepay")
        .setPackageValue("Sign=WXPay").setNoncestr("mock-nonce").setTimestamp("1700000000").setSign("mock-sign");
  }

  private static MockMvc endpoint(WxPayService pay, PayAppService.Orders orders) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.getConfig().getAppId()).thenReturn("app");
    when(pay.getConfig().getNotifyUrl()).thenReturn(CALLBACK);
    return MockMvcBuilders.standaloneSetup(new PayAppController(new PayAppService(pay, orders))).build();
  }

  @Test
  public void prepareOnceUsingServerOrder() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayAppService.Orders orders = mock(PayAppService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayAppService.Order("shop-1", 1259, "order")).thenReturn(null);
    when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenReturn(launch());
    mvc.perform(post(URL).principal(() -> "buyer").param("profit_sharing", "true").param("total", "1").param("openid", "other")
        .param("notifyUrl", "https://example.org/ignored").param("description", "ignored"))
        .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"));
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.APP), request.capture());
    assertEquals(request.getValue().getAppid(), "app");
    assertEquals(request.getValue().getMchid(), "merchant");
    assertEquals(request.getValue().getOutTradeNo(), "shop-1");
    assertEquals(request.getValue().getDescription(), "order");
    assertEquals(request.getValue().getAmount().getTotal().intValue(), 1259);
    assertEquals(request.getValue().getAmount().getCurrency(), "CNY");
    assertEquals(request.getValue().getNotifyUrl(), CALLBACK);
    assertNull(request.getValue().getSettleInfo());
    assertNull(request.getValue().getPayer());
    verify(orders).recordPrepay("merchant", "shop-1", "prepay");
  }

  @Test
  public void rejectUnauthorizedOrInvalidOrdersBeforeCheckout() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayAppService.Orders orders = mock(PayAppService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "other")).andExpect(status().isConflict());
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayAppService.Order("shop-2", 300, "order"),
            new PayAppService.Order("shop-1", 0, "order"), new PayAppService.Order("shop-1", 300, " "));
    for (int i = 0; i < 3; i++) {
      mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    }
    verify(pay, never()).createOrderV3(eq(TradeTypeEnum.APP), any());
    verify(orders, never()).recordPrepay(anyString(), anyString(), anyString());
  }

  @Test
  public void returnExactlyTheMobileLaunchFields() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayAppService.Orders orders = mock(PayAppService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayAppService.Order("shop-1", 300, "order"));
    AppResult result = launch();
    when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenReturn(result);
    String body = mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
    JsonObject fields = new Gson().fromJson(body, JsonObject.class);
    assertEquals(fields.size(), 7);
    assertEquals(fields.get("appid").getAsString(), result.getAppid());
    assertEquals(fields.get("partnerid").getAsString(), result.getPartnerId());
    assertEquals(fields.get("prepayid").getAsString(), result.getPrepayId());
    assertEquals(fields.get("package").getAsString(), result.getPackageValue());
    assertEquals(fields.get("noncestr").getAsString(), result.getNoncestr());
    assertEquals(fields.get("timestamp").getAsString(), result.getTimestamp());
    assertEquals(fields.get("sign").getAsString(), result.getSign());
    assertTrue(fields.entrySet().stream().allMatch(e -> e.getValue().getAsJsonPrimitive().isString()));
  }

  @Test
  public void rejectIncompleteOrMismatchedLaunchFields() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayAppService.Orders orders = mock(PayAppService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    AppResult[] invalid = {null, launch().setAppid("other"), launch().setPartnerId("other"),
        launch().setPrepayId(" "), launch().setPackageValue("prepay_id=other"), launch().setNoncestr(""),
        launch().setTimestamp(null), launch().setSign(" ")};
    for (int i = 0; i < invalid.length; i++) {
      String no = "shop-" + i;
      when(orders.claim("buyer", no, "merchant", "app")).thenReturn(new PayAppService.Order(no, 300, "order"));
      when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenReturn(invalid[i]);
      mvc.perform(post("/wechat/pay/orders/{orderNo}/app", no).principal(() -> "buyer"))
          .andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
    verify(pay, times(invalid.length)).createOrderV3(eq(TradeTypeEnum.APP), any());
    verify(orders, never()).recordPrepay(anyString(), anyString(), anyString());
  }

  @Test
  public void reconcileTimeoutBeforeAnotherAttempt() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayAppService.Orders orders = mock(PayAppService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayAppService.Order("shop-1", 300, "order")).thenReturn(null);
    when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenThrow(new WxPayException("timeout"));
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    verify(pay).createOrderV3(eq(TradeTypeEnum.APP), any());
    verify(orders, never()).recordPrepay(anyString(), anyString(), anyString());
  }

  @Test
  public void markProfitSharingFromServerOrderOnly() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayAppService.Orders orders = mock(PayAppService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayAppService.Order("shop-1", 1259, "order", true));
    when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenReturn(launch());
    mvc.perform(post(URL).principal(() -> "buyer").param("profit_sharing", "false"))
        .andExpect(status().isOk());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.APP), request.capture());
    JsonObject json = new Gson().toJsonTree(request.getValue()).getAsJsonObject();
    assertTrue(json.getAsJsonObject("settle_info").get("profit_sharing").getAsBoolean());
  }
}
