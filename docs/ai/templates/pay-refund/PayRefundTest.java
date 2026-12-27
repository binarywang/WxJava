package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class PayRefundTest {
  private static final String SUBMIT = "/wechat/pay/refunds/r1/submit";
  private static final String REFRESH = "/wechat/pay/refunds/r1/refresh";
  private static final PayRefundService.Refund REFUND = new PayRefundService.Refund("r1", "order", "tx", 1000, 300);

  private static MockMvc endpoint(WxPayService pay, PayRefundService.Refunds refunds) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    return MockMvcBuilders.standaloneSetup(new PayRefundController(new PayRefundService(pay, refunds))).build();
  }

  @Test
  public void submitApprovedAmountOnce() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayRefundService.Refunds refunds = mock(PayRefundService.Refunds.class);
    MockMvc mvc = endpoint(pay, refunds);
    mvc.perform(post(SUBMIT)).andExpect(status().isUnauthorized());
    mvc.perform(post(SUBMIT).principal(() -> "other")).andExpect(status().isConflict());
    when(refunds.claim("operator", "merchant", "r1")).thenReturn(REFUND).thenReturn(null);
    WxPayRefundV3Result result = mock(WxPayRefundV3Result.class, RETURNS_DEEP_STUBS);
    when(result.getOutRefundNo()).thenReturn("r1");
    when(result.getRefundId()).thenReturn("wx1");
    when(result.getOutTradeNo()).thenReturn("order");
    when(result.getTransactionId()).thenReturn("tx");
    when(result.getStatus()).thenReturn("PROCESSING");
    when(result.getAmount().getTotal()).thenReturn(1000);
    when(result.getAmount().getRefund()).thenReturn(300);
    when(result.getAmount().getCurrency()).thenReturn("CNY");
    when(pay.refundV3(any())).thenReturn(result);
    mvc.perform(post(SUBMIT).principal(() -> "operator").param("refund", "999")).andExpect(status().isAccepted());
    mvc.perform(post(SUBMIT).principal(() -> "operator")).andExpect(status().isConflict());
    ArgumentCaptor<WxPayRefundV3Request> request = ArgumentCaptor.forClass(WxPayRefundV3Request.class);
    verify(pay).refundV3(request.capture());
    assertEquals(request.getValue().getOutTradeNo(), "order");
    assertEquals(request.getValue().getOutRefundNo(), "r1");
    assertEquals(request.getValue().getAmount().getTotal().intValue(), 1000);
    assertEquals(request.getValue().getAmount().getRefund().intValue(), 300);
    assertEquals(request.getValue().getAmount().getCurrency(), "CNY");
    verify(refunds).record("merchant", "r1", "wx1", "PROCESSING");
    verify(refunds, never()).confirm(anyString(), any(), anyString());
  }

  @Test
  public void queryOriginalRefundAfterTimeout() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayRefundService.Refunds refunds = mock(PayRefundService.Refunds.class);
    MockMvc mvc = endpoint(pay, refunds);
    when(refunds.claim("operator", "merchant", "r1")).thenReturn(
        new PayRefundService.Refund("r1", "order", "tx", 1000, 1001), REFUND);
    when(pay.refundV3(any())).thenThrow(new WxPayException("mock"));
    mvc.perform(post(SUBMIT).principal(() -> "operator")).andExpect(status().isConflict());
    mvc.perform(post(SUBMIT).principal(() -> "operator")).andExpect(status().isBadGateway());
    when(refunds.find("operator", "merchant", "r1")).thenReturn(REFUND);
    WxPayRefundQueryV3Result result = mock(WxPayRefundQueryV3Result.class, RETURNS_DEEP_STUBS);
    when(result.getOutRefundNo()).thenReturn("r1");
    when(result.getRefundId()).thenReturn("wx1");
    when(result.getOutTradeNo()).thenReturn("order");
    when(result.getTransactionId()).thenReturn("tx");
    when(result.getAmount().getTotal()).thenReturn(1000);
    when(result.getAmount().getRefund()).thenReturn(301);
    when(result.getAmount().getCurrency()).thenReturn("CNY");
    when(result.getStatus()).thenReturn("SUCCESS");
    when(pay.refundQueryV3("r1")).thenReturn(result);
    mvc.perform(post(REFRESH).principal(() -> "operator")).andExpect(status().isConflict());
    when(result.getAmount().getRefund()).thenReturn(300);
    when(result.getStatus()).thenReturn("PROCESSING");
    mvc.perform(post(REFRESH).principal(() -> "operator")).andExpect(status().isAccepted());
    when(result.getStatus()).thenReturn("CLOSED");
    mvc.perform(post(REFRESH).principal(() -> "operator")).andExpect(status().isConflict());
    verify(refunds, never()).confirm(anyString(), any(), anyString());
    when(result.getStatus()).thenReturn("SUCCESS");
    when(refunds.confirm("merchant", REFUND, "wx1")).thenReturn(true);
    mvc.perform(post(REFRESH).principal(() -> "operator")).andExpect(status().isNoContent());
    mvc.perform(post(REFRESH).principal(() -> "operator")).andExpect(status().isNoContent());
    verify(refunds, times(2)).confirm("merchant", REFUND, "wx1");
    verify(pay, times(5)).refundQueryV3("r1");
    verify(pay).refundV3(any());
  }
}
