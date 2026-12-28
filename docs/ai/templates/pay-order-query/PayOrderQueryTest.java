package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class PayOrderQueryTest {
  private static final String PATH = "/wechat/pay/orders/order-1/status";

  private MockMvc endpoint(WxPayService pay, PayOrderQueryService.Orders orders) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.getConfig().getAppId()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(new PayOrderQueryController(new PayOrderQueryService(pay, orders))).build();
  }

  private MockHttpServletRequestBuilder request() {
    return get(PATH).principal(() -> "owner");
  }

  private WxPayOrderQueryV3Result result(PayOrderQueryService.Orders orders, String transactionId) {
    when(orders.findAuthorized("owner", "merchant", "app", "order-1"))
        .thenReturn(new PayOrderQueryService.Order("order-1", 1000, transactionId));
    WxPayOrderQueryV3Result row = mock(WxPayOrderQueryV3Result.class);
    when(row.getAppid()).thenReturn("app");
    when(row.getMchid()).thenReturn("merchant");
    when(row.getOutTradeNo()).thenReturn("order-1");
    return row;
  }

  private void verifyReadOnly(WxPayService pay) throws WxPayException {
    verify(pay, never()).createOrderV3(any(TradeTypeEnum.class), any(WxPayUnifiedOrderV3Request.class));
    verify(pay, never()).refundV3(any(WxPayRefundV3Request.class));
  }

  @Test
  public void requireReadableLocalOrderBeforeLookup() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayOrderQueryService.Orders orders = mock(PayOrderQueryService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    mvc.perform(get(PATH)).andExpect(status().isUnauthorized());
    mvc.perform(get(PATH).principal(() -> "other")).andExpect(status().isNotFound());
    verify(orders).findAuthorized("other", "merchant", "app", "order-1");
    mvc.perform(get("/wechat/pay/orders/bad/status").principal(() -> "owner")).andExpect(status().isNotFound());
    when(orders.findAuthorized("owner", "merchant", "app", "order-1"))
        .thenReturn(new PayOrderQueryService.Order("order-2", 1000, null));
    mvc.perform(request()).andExpect(status().isNotFound());
    verify(pay, never()).queryOrderV3(any(), any());
    verifyReadOnly(pay);
  }

  @Test
  public void exposeOnlyVerifiedStateWithoutCaching() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayOrderQueryService.Orders orders = mock(PayOrderQueryService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    WxPayOrderQueryV3Result row = result(orders, null);
    when(pay.queryOrderV3(null, "order-1")).thenReturn(row);
    for (String state : new String[]{"NOTPAY", "CLOSED", "USERPAYING", "REVOKED", "PAYERROR"}) {
      when(row.getTradeState()).thenReturn(state);
      mvc.perform(request()).andExpect(status().isOk()).andExpect(content().string(state));
    }
    WxPayOrderQueryV3Result.Amount amount = mock(WxPayOrderQueryV3Result.Amount.class);
    when(row.getAmount()).thenReturn(amount);
    when(amount.getTotal()).thenReturn(1000);
    when(amount.getCurrency()).thenReturn("CNY");
    when(row.getTransactionId()).thenReturn("tx");
    for (String state : new String[]{"SUCCESS", "REFUND"}) {
      when(row.getTradeState()).thenReturn(state);
      mvc.perform(request()).andExpect(status().isOk()).andExpect(content().string(state))
          .andExpect(header().string("Cache-Control", "no-store"));
    }
    verify(row, times(7)).getTradeState();
    verify(row, times(7)).getMchid();
    verify(pay, times(7)).queryOrderV3(null, "order-1");
    verifyReadOnly(pay);
  }

  @Test
  public void rejectMismatchesAndUpstreamErrors() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayOrderQueryService.Orders orders = mock(PayOrderQueryService.Orders.class);
    MockMvc mvc = endpoint(pay, orders);
    WxPayOrderQueryV3Result row = result(orders, "tx");
    when(pay.queryOrderV3(null, "order-1")).thenReturn(row);
    when(row.getTradeState()).thenReturn("SUCCESS");
    when(row.getTransactionId()).thenReturn("tx");
    mvc.perform(request()).andExpect(status().isBadGateway());
    WxPayOrderQueryV3Result.Amount amount = mock(WxPayOrderQueryV3Result.Amount.class);
    when(row.getAmount()).thenReturn(amount);
    when(amount.getTotal()).thenReturn(999);
    when(amount.getCurrency()).thenReturn("CNY");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(amount.getTotal()).thenReturn(1000);
    when(amount.getCurrency()).thenReturn("USD");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(amount.getCurrency()).thenReturn("CNY");
    when(row.getAppid()).thenReturn("other");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(row.getAppid()).thenReturn("app");
    when(row.getMchid()).thenReturn("other");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(row.getMchid()).thenReturn("merchant");
    when(row.getOutTradeNo()).thenReturn("other");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(row.getOutTradeNo()).thenReturn("order-1");
    when(row.getTransactionId()).thenReturn("other");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(row.getTransactionId()).thenReturn("tx");
    when(row.getTradeState()).thenReturn("UNKNOWN");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(row.getTradeState()).thenReturn("SUCCESS");
    mvc.perform(request()).andExpect(status().isOk()).andExpect(content().string("SUCCESS"));
    when(pay.queryOrderV3(null, "order-1")).thenReturn(null).thenThrow(new WxPayException("mock"));
    mvc.perform(request()).andExpect(status().isBadGateway());
    mvc.perform(request()).andExpect(status().isBadGateway()).andExpect(content().string(""));
    verifyReadOnly(pay);
  }
}
