package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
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

public class PayNativeTest {
  private static final String URL = "/wechat/pay/orders/shop-1/native";
  private static final String CALLBACK = "https://example.org/wechat/pay/notify";
  private static final String QR = "weixin://wxpay/bizpayurl?pr=mock";

  private static MockMvc endpoint(WxPayService pay, PayNativeService.Orders orders) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.getConfig().getAppId()).thenReturn("app");
    when(pay.getConfig().getNotifyUrl()).thenReturn(CALLBACK);
    return MockMvcBuilders.standaloneSetup(new PayNativeController(new PayNativeService(pay, orders))).build();
  }

  @Test
  public void issueOnceUsingServerOrderAndReturnOnlyCodeUrl() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayNativeService.Orders orders = mock(PayNativeService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayNativeService.Order("shop-1", 1259, "order")).thenReturn(null);
    WxPayUnifiedOrderV3Result result = new WxPayUnifiedOrderV3Result();
    result.setCodeUrl(QR);
    String codeUrl = result.getPayInfo(TradeTypeEnum.NATIVE, null, null, null);
    when(pay.createOrderV3(eq(TradeTypeEnum.NATIVE), any())).thenReturn(codeUrl);
    String response = mvc.perform(post(URL).principal(() -> "buyer").param("profit_sharing", "true").param("total", "1").param("openid", "other")
        .param("notifyUrl", "https://example.org/ignored").param("description", "ignored"))
        .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
        .andReturn().getResponse().getContentAsString();
    JsonObject fields = new Gson().fromJson(response, JsonObject.class);
    assertEquals(fields.size(), 1);
    assertEquals(fields.get("codeUrl").getAsString(), QR);
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.NATIVE), request.capture());
    assertEquals(request.getValue().getAppid(), "app");
    assertEquals(request.getValue().getMchid(), "merchant");
    assertEquals(request.getValue().getOutTradeNo(), "shop-1");
    assertEquals(request.getValue().getDescription(), "order");
    assertEquals(request.getValue().getAmount().getTotal().intValue(), 1259);
    assertEquals(request.getValue().getAmount().getCurrency(), "CNY");
    assertEquals(request.getValue().getNotifyUrl(), CALLBACK);
    assertNull(request.getValue().getSettleInfo());
    assertNull(request.getValue().getPayer());
    verify(orders).recordIssued("merchant", "shop-1");
  }

  @Test
  public void rejectUnauthorizedOrInvalidOrdersBeforeCheckout() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayNativeService.Orders orders = mock(PayNativeService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "other")).andExpect(status().isConflict());
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayNativeService.Order("shop-2", 300, "order"),
            new PayNativeService.Order("shop-1", 0, "order"), new PayNativeService.Order("shop-1", 300, " "));
    for (int i = 0; i < 3; i++) {
      mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    }
    verify(pay, never()).createOrderV3(eq(TradeTypeEnum.NATIVE), any());
    verify(orders, never()).recordIssued(anyString(), anyString());
  }

  @Test
  public void reconcileTimeoutOrMissingCodeBeforeAnotherAttempt() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayNativeService.Orders orders = mock(PayNativeService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayNativeService.Order("shop-1", 300, "order")).thenReturn(null);
    when(orders.claim("buyer", "shop-2", "merchant", "app"))
        .thenReturn(new PayNativeService.Order("shop-2", 400, "order"));
    when(pay.createOrderV3(eq(TradeTypeEnum.NATIVE), any())).thenThrow(new WxPayException("timeout")).thenReturn(" ");
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "buyer")).andExpect(status().isConflict());
    mvc.perform(post("/wechat/pay/orders/shop-2/native").principal(() -> "buyer"))
        .andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(pay, times(2)).createOrderV3(eq(TradeTypeEnum.NATIVE), any());
    verify(orders, never()).recordIssued(anyString(), anyString());
  }

  @Test
  public void markProfitSharingFromServerOrderOnly() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayNativeService.Orders orders = mock(PayNativeService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayNativeService.Order("shop-1", 1259, "order", true));
    when(pay.createOrderV3(eq(TradeTypeEnum.NATIVE), any())).thenReturn(QR);
    mvc.perform(post(URL).principal(() -> "buyer").param("profit_sharing", "false"))
        .andExpect(status().isOk());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.NATIVE), request.capture());
    JsonObject json = new Gson().toJsonTree(request.getValue()).getAsJsonObject();
    assertTrue(json.getAsJsonObject("settle_info").get("profit_sharing").getAsBoolean());
  }
}
