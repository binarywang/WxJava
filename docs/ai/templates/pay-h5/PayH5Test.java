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

import java.net.InetAddress;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class PayH5Test {
  private static final String URL = "/wechat/pay/orders/shop-1/h5";
  private static final String CALLBACK = "https://example.org/wechat/pay/notify";
  private static final String LINK = "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?prepay_id=mock&package=mock";

  private static InetAddress client() throws Exception {
    return InetAddress.getByAddress(new byte[]{(byte) 192, 0, 2, 9});
  }

  private static MockMvc endpoint(WxPayService pay, PayH5Service.Orders orders) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.getConfig().getAppId()).thenReturn("app");
    when(pay.getConfig().getNotifyUrl()).thenReturn(CALLBACK);
    return MockMvcBuilders.standaloneSetup(new PayH5Controller(new PayH5Service(pay, orders))).build();
  }

  @Test
  public void issueOnceUsingServerOrderAndReturnOnlyH5Url() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayH5Service.Orders orders = mock(PayH5Service.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayH5Service.Order("shop-1", 1259, "order")).thenReturn(null);
    WxPayUnifiedOrderV3Result result = new WxPayUnifiedOrderV3Result();
    result.setH5Url(LINK);
    String h5Url = result.getPayInfo(TradeTypeEnum.H5, null, null, null);
    when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenReturn(h5Url);
    String response = mvc.perform(post(URL).requestAttr("verifiedPayerIp", client()).principal(() -> "buyer")
        .param("profit_sharing", "true").param("total", "1").param("openid", "other")
        .param("notifyUrl", "https://example.org/ignored").param("description", "ignored"))
        .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
        .andReturn().getResponse().getContentAsString();
    JsonObject fields = new Gson().fromJson(response, JsonObject.class);
    assertEquals(fields.size(), 1);
    assertEquals(fields.get("h5Url").getAsString(), LINK);
    mvc.perform(post(URL).requestAttr("verifiedPayerIp", client()).principal(() -> "buyer")).andExpect(status().isConflict());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.H5), request.capture());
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
    PayH5Service.Orders orders = mock(PayH5Service.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "buyer").header("X-Forwarded-For", "192.0.2.99")
        .param("verifiedPayerIp", "192.0.2.99")).andExpect(status().isBadRequest());
    verifyNoInteractions(orders);
    mvc.perform(post(URL).requestAttr("verifiedPayerIp", client()).principal(() -> "other")).andExpect(status().isConflict());
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayH5Service.Order("shop-2", 300, "order"),
            new PayH5Service.Order("shop-1", 0, "order"), new PayH5Service.Order("shop-1", 300, " "));
    for (int i = 0; i < 3; i++) {
      mvc.perform(post(URL).requestAttr("verifiedPayerIp", client()).principal(() -> "buyer")).andExpect(status().isConflict());
    }
    verify(pay, never()).createOrderV3(eq(TradeTypeEnum.H5), any());
    verify(orders, never()).recordIssued(anyString(), anyString());
  }

  @Test
  public void useVerifiedClientAddressForWapScene() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayH5Service.Orders orders = mock(PayH5Service.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenReturn(LINK);
    for (int i = 1; i <= 2; i++) {
      String no = "shop-" + i;
      InetAddress address = InetAddress.getByAddress(new byte[]{(byte) 192, 0, 2, (byte) i});
      when(orders.claim("buyer", no, "merchant", "app")).thenReturn(new PayH5Service.Order(no, 300, "order"));
      mvc.perform(post("/wechat/pay/orders/{orderNo}/h5", no).principal(() -> "buyer")
          .requestAttr("verifiedPayerIp", address).header("X-Forwarded-For", "192.0.2.99")
          .param("payerClientIp", "192.0.2.99").param("type", "other")).andExpect(status().isOk());
    }
    ArgumentCaptor<WxPayUnifiedOrderV3Request> requests = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay, times(2)).createOrderV3(eq(TradeTypeEnum.H5), requests.capture());
    for (int i = 0; i < 2; i++) {
      WxPayUnifiedOrderV3Request request = requests.getAllValues().get(i);
      assertEquals(request.getSceneInfo().getPayerClientIp(), "192.0.2." + (i + 1));
      assertEquals(request.getSceneInfo().getH5Info().getType(), "Wap");
    }
  }

  @Test
  public void reconcileTimeoutOrMissingLinkBeforeAnotherAttempt() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayH5Service.Orders orders = mock(PayH5Service.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayH5Service.Order("shop-1", 300, "order")).thenReturn(null);
    when(orders.claim("buyer", "shop-2", "merchant", "app"))
        .thenReturn(new PayH5Service.Order("shop-2", 400, "order"));
    when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenThrow(new WxPayException("timeout")).thenReturn(" ");
    mvc.perform(post(URL).requestAttr("verifiedPayerIp", client()).principal(() -> "buyer")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    mvc.perform(post(URL).requestAttr("verifiedPayerIp", client()).principal(() -> "buyer")).andExpect(status().isConflict());
    mvc.perform(post("/wechat/pay/orders/shop-2/h5").requestAttr("verifiedPayerIp", client()).principal(() -> "buyer"))
        .andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(pay, times(2)).createOrderV3(eq(TradeTypeEnum.H5), any());
    verify(orders, never()).recordIssued(anyString(), anyString());
  }

  @Test
  public void rejectInvalidPaymentLinks() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayH5Service.Orders orders = mock(PayH5Service.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    String[] links = {null, "http://example.org", "https://user@example.org", "https://example.org/#fragment", "bad link"};
    for (int i = 0; i < links.length; i++) {
      String no = "shop-" + i;
      when(orders.claim("buyer", no, "merchant", "app")).thenReturn(new PayH5Service.Order(no, 300, "order"));
      when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenReturn(links[i]);
      mvc.perform(post("/wechat/pay/orders/{orderNo}/h5", no).requestAttr("verifiedPayerIp", client())
          .principal(() -> "buyer")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
    verify(pay, times(links.length)).createOrderV3(eq(TradeTypeEnum.H5), any());
    verify(orders, never()).recordIssued(anyString(), anyString());
  }

  @Test
  public void markProfitSharingFromServerOrderOnly() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayH5Service.Orders orders = mock(PayH5Service.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    when(orders.claim("buyer", "shop-1", "merchant", "app"))
        .thenReturn(new PayH5Service.Order("shop-1", 1259, "order", true));
    when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenReturn(LINK);
    mvc.perform(post(URL).requestAttr("verifiedPayerIp", client()).principal(() -> "buyer").param("profit_sharing", "false"))
        .andExpect(status().isOk());
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.H5), request.capture());
    JsonObject json = new Gson().toJsonTree(request.getValue()).getAsJsonObject();
    assertTrue(json.getAsJsonObject("settle_info").get("profit_sharing").getAsBoolean());
  }
}
