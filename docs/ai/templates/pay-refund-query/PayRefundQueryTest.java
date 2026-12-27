package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class PayRefundQueryTest {
  private static final String PATH = "/wechat/pay/refunds/R-1/status";

  private MockMvc endpoint(WxPayService pay, PayRefundQueryService.Records records) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    return MockMvcBuilders.standaloneSetup(new PayRefundQueryController(new PayRefundQueryService(pay, records))).build();
  }

  private MockHttpServletRequestBuilder request() {
    return get(PATH).principal(() -> "owner");
  }

  private WxPayRefundQueryV3Result result(PayRefundQueryService.Records records) {
    when(records.findAuthorized("owner", "merchant", "R-1"))
        .thenReturn(new PayRefundQueryService.Refund("R-1", "order", "tx", "wx-refund", 1000, 300));
    WxPayRefundQueryV3Result row = mock(WxPayRefundQueryV3Result.class, RETURNS_DEEP_STUBS);
    when(row.getRefundId()).thenReturn("wx-refund");
    when(row.getOutRefundNo()).thenReturn("R-1");
    when(row.getTransactionId()).thenReturn("tx");
    when(row.getOutTradeNo()).thenReturn("order");
    when(row.getAmount().getTotal()).thenReturn(1000);
    when(row.getAmount().getRefund()).thenReturn(300);
    when(row.getAmount().getCurrency()).thenReturn("CNY");
    return row;
  }

  @Test
  public void requireOwnershipBeforeCallingWechat() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayRefundQueryService.Records records = mock(PayRefundQueryService.Records.class);
    MockMvc mvc = endpoint(pay, records);
    mvc.perform(get(PATH)).andExpect(status().isUnauthorized());
    mvc.perform(get(PATH).principal(() -> "other")).andExpect(status().isNotFound());
    verify(records).findAuthorized("other", "merchant", "R-1");
    verify(pay, never()).refundQueryV3(anyString());
    verify(pay, never()).refundV3(any(WxPayRefundV3Request.class));
  }

  @Test
  public void exposeOnlyTheVerifiedStatus() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayRefundQueryService.Records records = mock(PayRefundQueryService.Records.class);
    MockMvc mvc = endpoint(pay, records);
    WxPayRefundQueryV3Result row = result(records);
    when(pay.refundQueryV3("R-1")).thenReturn(row);
    for (String state : new String[]{"PROCESSING", "SUCCESS", "CLOSED", "ABNORMAL"}) {
      when(row.getStatus()).thenReturn(state);
      mvc.perform(request()).andExpect(status().isOk()).andExpect(content().string(state))
          .andExpect(header().string("Cache-Control", "no-store"));
    }
    verify(row, times(4)).getStatus();
    verify(pay, times(4)).refundQueryV3("R-1");
    verify(pay, never()).refundV3(any(WxPayRefundV3Request.class));
  }

  @Test
  public void rejectInconsistentOrUnknownResults() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayRefundQueryService.Records records = mock(PayRefundQueryService.Records.class);
    MockMvc mvc = endpoint(pay, records);
    WxPayRefundQueryV3Result row = result(records);
    when(pay.refundQueryV3("R-1")).thenReturn(row);
    when(row.getStatus()).thenReturn("SUCCESS");
    when(row.getTransactionId()).thenReturn("other");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(row.getTransactionId()).thenReturn("tx");
    when(row.getAmount().getRefund()).thenReturn(299);
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(row.getAmount().getRefund()).thenReturn(300);
    when(row.getStatus()).thenReturn("UNKNOWN");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(pay.refundQueryV3("R-1")).thenThrow(new WxPayException("mock"));
    mvc.perform(request()).andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(pay, never()).refundV3(any(WxPayRefundV3Request.class));
  }
}
