package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.testng.Assert.assertEquals;

public class PayRefundNotifyTest {
  private static final String PATH = "/wechat/pay/refunds/notify";
  private static final String RAW = " { \"test\": \"部分退款\" }\n";
  private final String timestamp = String.valueOf(Instant.now().getEpochSecond());
  private final PayRefundNotifyService.Refund local =
      new PayRefundNotifyService.Refund("R-1", "wx-refund", "order", "tx", 1000, 300);

  private MockHttpServletRequestBuilder request(String time, String omit) {
    MockHttpServletRequestBuilder request = post(PATH).contentType("application/json").content(RAW);
    String[] names = {"Timestamp", "Nonce", "Signature", "Serial"};
    String[] values = {time, "nonce", "mock-signature", "serial"};
    for (int i = 0; i < names.length; i++) {
      if (!names[i].equals(omit)) {
        request.header("Wechatpay-" + names[i], values[i]);
      }
    }
    return request;
  }

  private MockMvc endpoint(WxPayService pay, PayRefundNotifyService.Inbox inbox) {
    return MockMvcBuilders.standaloneSetup(new PayRefundNotifyController(new PayRefundNotifyService(pay, inbox))).build();
  }

  private WxPayRefundNotifyV3Result notification(WxPayService pay) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    WxPayRefundNotifyV3Result notice = mock(WxPayRefundNotifyV3Result.class, RETURNS_DEEP_STUBS);
    when(notice.getRawData().getId()).thenReturn("event");
    when(notice.getRawData().getEventType()).thenReturn("REFUND.SUCCESS");
    when(notice.getResult().getRefundStatus()).thenReturn("SUCCESS");
    when(notice.getResult().getMchid()).thenReturn("merchant");
    when(notice.getResult().getOutRefundNo()).thenReturn("R-1");
    when(notice.getResult().getRefundId()).thenReturn("wx-refund");
    when(notice.getResult().getOutTradeNo()).thenReturn("order");
    when(notice.getResult().getTransactionId()).thenReturn("tx");
    when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
    when(notice.getResult().getAmount().getRefund()).thenReturn(300);
    when(notice.getResult().getAmount().getPayerRefund()).thenReturn(250);
    return notice;
  }

  @Test
  public void requireOriginalBodyAndAllHeaders() throws Exception {
    WxPayService pay = mock(WxPayService.class);
    PayRefundNotifyService.Inbox inbox = mock(PayRefundNotifyService.Inbox.class);
    MockMvc mvc = endpoint(pay, inbox);
    for (String omit : new String[]{"Timestamp", "Nonce", "Signature", "Serial"}) {
      mvc.perform(request(timestamp, omit)).andExpect(status().isBadRequest());
    }
    mvc.perform(request("0", "")).andExpect(status().isBadRequest());
    verifyNoInteractions(pay);
    when(pay.parseRefundNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenThrow(new WxPayException("mock"));
    mvc.perform(request(timestamp, "")).andExpect(status().isBadRequest());
    ArgumentCaptor<SignatureHeader> header = ArgumentCaptor.forClass(SignatureHeader.class);
    verify(pay).parseRefundNotifyV3Result(eq(RAW), header.capture());
    assertEquals(header.getValue().getTimeStamp(), timestamp);
    assertEquals(header.getValue().getNonce(), "nonce");
    assertEquals(header.getValue().getSignature(), "mock-signature");
    assertEquals(header.getValue().getSerial(), "serial");
    verifyNoInteractions(inbox);
  }

  @Test
  public void rejectOtherMerchantOrMismatchedRefund() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayRefundNotifyService.Inbox inbox = mock(PayRefundNotifyService.Inbox.class);
    MockMvc mvc = endpoint(pay, inbox);
    WxPayRefundNotifyV3Result notice = notification(pay);
    when(pay.parseRefundNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenReturn(notice);
    when(notice.getResult().getMchid()).thenReturn("other");
    mvc.perform(request(timestamp, "")).andExpect(status().isBadRequest());
    when(notice.getResult().getMchid()).thenReturn("merchant");
    when(notice.getResult().getRefundStatus()).thenReturn("CLOSED");
    mvc.perform(request(timestamp, "")).andExpect(status().isBadRequest());
    verifyNoInteractions(inbox);
    when(notice.getResult().getRefundStatus()).thenReturn("SUCCESS");
    when(inbox.find("merchant", "R-1")).thenReturn(local);
    when(notice.getResult().getRefundId()).thenReturn("other-refund");
    mvc.perform(request(timestamp, "")).andExpect(status().isBadRequest());
    when(notice.getResult().getRefundId()).thenReturn("wx-refund");
    when(notice.getResult().getAmount().getRefund()).thenReturn(299);
    mvc.perform(request(timestamp, "")).andExpect(status().isBadRequest());
    verify(inbox, never()).insertIfAbsent(anyString(), any(), anyString(), anyString());
  }

  @Test
  public void acknowledgeAfterDurableReceiptAndKeepDistinctStates() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PayRefundNotifyService.Inbox inbox = mock(PayRefundNotifyService.Inbox.class);
    MockMvc mvc = endpoint(pay, inbox);
    WxPayRefundNotifyV3Result notice = notification(pay);
    when(pay.parseRefundNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenReturn(notice);
    mvc.perform(request(timestamp, "")).andExpect(status().isServiceUnavailable());
    when(inbox.find("merchant", "R-1")).thenReturn(local);
    mvc.perform(request(timestamp, "")).andExpect(status().isServiceUnavailable());
    Set<String> saved = new HashSet<>();
    when(inbox.insertIfAbsent(eq("merchant"), same(local), anyString(), anyString())).thenAnswer(call -> {
      saved.add(call.getArgument(2));
      return true;
    });
    for (String state : new String[]{"ABNORMAL", "SUCCESS", "SUCCESS"}) {
      when(notice.getResult().getRefundStatus()).thenReturn(state);
      when(notice.getRawData().getEventType()).thenReturn("REFUND." + state);
      when(notice.getRawData().getId()).thenReturn("event-" + state);
      mvc.perform(request(timestamp, "")).andExpect(status().isNoContent());
    }
    assertEquals(saved.size(), 2);
    verify(inbox).insertIfAbsent("merchant", local, "ABNORMAL", "event-ABNORMAL");
    verify(inbox, times(2)).insertIfAbsent("merchant", local, "SUCCESS", "event-SUCCESS");
  }
}
