package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.testng.Assert.*;

public class PayNotifyTest {
  private static final String RAW = " { \"test\": \"模拟\" }\n";
  private final String timestamp = String.valueOf(Instant.now().getEpochSecond());

  private MockHttpServletRequestBuilder request(String time) {
    return post("/wechat/pay/notify").content(RAW).contentType("application/json")
        .header("Wechatpay-Timestamp", time).header("Wechatpay-Nonce", "nonce")
        .header("Wechatpay-Signature", "mock-signature").header("Wechatpay-Serial", "serial");
  }

  private MockMvc endpoint(WxPayService pay, PayNotifyService.Ledger ledger) {
    return MockMvcBuilders.standaloneSetup(new PayNotifyController(new PayNotifyService(pay, ledger))).build();
  }

  @Test
  public void rejectBeforeCredit() throws Exception {
    WxPayService pay = mock(WxPayService.class);
    PayNotifyService.Ledger ledger = mock(PayNotifyService.Ledger.class);
    MockMvc mvc = endpoint(pay, ledger);
    mvc.perform(post("/wechat/pay/notify").content(RAW)).andExpect(status().isBadRequest());
    mvc.perform(request("0")).andExpect(status().isBadRequest());
    mvc.perform(request("invalid")).andExpect(status().isBadRequest());
    verifyNoInteractions(pay);
    when(pay.parseOrderNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenThrow(new WxPayException("mock"));
    mvc.perform(request(timestamp)).andExpect(status().isBadRequest());
    verify(pay).parseOrderNotifyV3Result(eq(RAW), any(SignatureHeader.class));
    verifyNoInteractions(ledger);
  }

  private WxPayNotifyV3Result notification(WxPayService pay, int total) {
    when(pay.getConfig().getAppId()).thenReturn("app");
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    WxPayNotifyV3Result notice = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
    when(notice.getResult().getTradeState()).thenReturn("SUCCESS");
    when(notice.getResult().getOutTradeNo()).thenReturn("order");
    when(notice.getResult().getTransactionId()).thenReturn("tx");
    when(notice.getResult().getMchid()).thenReturn("merchant");
    when(notice.getResult().getAppid()).thenReturn("app");
    when(notice.getResult().getAmount().getTotal()).thenReturn(total);
    when(notice.getResult().getAmount().getCurrency()).thenReturn("CNY");
    return notice;
  }

  @Test
  public void rejectForeignOrUnpaidNotificationBeforeLookup() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    WxPayNotifyV3Result notice = notification(pay, 1000);
    when(pay.parseOrderNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenReturn(notice);
    PayNotifyService.Ledger ledger = mock(PayNotifyService.Ledger.class);
    MockMvc mvc = endpoint(pay, ledger);
    when(notice.getResult().getAmount().getCurrency()).thenReturn("USD");
    mvc.perform(request(timestamp)).andExpect(status().isBadRequest());
    when(notice.getResult().getAmount().getCurrency()).thenReturn("CNY");
    when(notice.getResult().getMchid()).thenReturn("other");
    mvc.perform(request(timestamp)).andExpect(status().isBadRequest());
    when(notice.getResult().getMchid()).thenReturn("merchant");
    when(notice.getResult().getAppid()).thenReturn("other");
    mvc.perform(request(timestamp)).andExpect(status().isBadRequest());
    when(notice.getResult().getAppid()).thenReturn("app");
    when(notice.getResult().getTradeState()).thenReturn("NOTPAY");
    mvc.perform(request(timestamp)).andExpect(status().isBadRequest());
    verifyNoInteractions(ledger);
  }

  @Test
  public void acknowledgeOnlyAfterOrderChecksAndCommit() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    WxPayNotifyV3Result notice = notification(pay, 999);
    when(pay.parseOrderNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenReturn(notice);
    PayNotifyService.Ledger ledger = mock(PayNotifyService.Ledger.class);
    when(ledger.find("merchant", "order")).thenReturn(new PayNotifyService.Order("app", 1000));
    MockMvc mvc = endpoint(pay, ledger);
    mvc.perform(request(timestamp)).andExpect(status().isBadRequest());
    verify(ledger, never()).creditIfPending(anyString(), anyString(), anyString(), anyInt(), anyString());
    ArgumentCaptor<SignatureHeader> header = ArgumentCaptor.forClass(SignatureHeader.class);
    verify(pay).parseOrderNotifyV3Result(eq(RAW), header.capture());
    assertEquals(header.getValue().getTimeStamp(), timestamp);
    assertEquals(header.getValue().getNonce(), "nonce");
    assertEquals(header.getValue().getSignature(), "mock-signature");
    assertEquals(header.getValue().getSerial(), "serial");
    when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
    when(ledger.creditIfPending("merchant", "order", "app", 1000, "tx")).thenReturn(false, true, true);
    mvc.perform(request(timestamp)).andExpect(status().isBadRequest());
    mvc.perform(request(timestamp)).andExpect(status().isNoContent());
    mvc.perform(request(timestamp)).andExpect(status().isNoContent());
    verify(ledger, times(3)).creditIfPending("merchant", "order", "app", 1000, "tx");
  }
}
