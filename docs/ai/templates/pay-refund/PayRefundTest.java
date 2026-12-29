package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.BaseWxPayServiceImpl;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.IntSupplier;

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
  public void refundUsesOnlyTheRefundCallback() throws Exception {
    String callback = "https://example.org/wechat/pay/refunds/notify";
    for (String configured : new String[]{callback, null}) {
      // Run the SDK's fallback and serialization, but never send an HTTP request.
      BaseWxPayServiceImpl pay = mock(BaseWxPayServiceImpl.class);
      WxPayConfig config = new WxPayConfig();
      config.setMchId("merchant");
      config.setNotifyUrl("https://example.org/wechat/pay/notify");
      config.setRefundNotifyUrl(configured);
      when(pay.getConfig()).thenReturn(config);
      when(pay.getPayBaseUrl()).thenReturn("https://example.org");
      when(pay.refundV3(any())).thenCallRealMethod();
      when(pay.postV3WithWechatpaySerial(anyString(), anyString())).thenReturn(
          "{\"out_refund_no\":\"r1\",\"refund_id\":\"wx1\",\"out_trade_no\":\"order\",\"transaction_id\":\"tx\","
          + "\"status\":\"PROCESSING\",\"amount\":{\"total\":1000,\"refund\":300,\"currency\":\"CNY\"}}");
      PayRefundService.Refunds refunds = mock(PayRefundService.Refunds.class);
      when(refunds.claim("operator", "merchant", "r1")).thenReturn(REFUND);
      PayRefundService.State state = new PayRefundService(pay, refunds).submit("operator", "r1");
      assertSame(state, PayRefundService.State.PENDING);
      ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
      verify(pay).postV3WithWechatpaySerial(eq("https://example.org/v3/refund/domestic/refunds"), body.capture());
      JsonObject json = new Gson().fromJson(body.getValue(), JsonObject.class);
      if (configured == null) {
        assertFalse(json.has("notify_url"));
      } else {
        assertEquals(json.get("notify_url").getAsString(), configured);
      }
    }
  }

  private static void verifyOnly(WxPayService pay) {
    verify(pay, atLeast(0)).getConfig();
    verifyNoMoreInteractions(pay);
    clearInvocations(pay);
  }

  private static void refreshOnce(MockMvc mvc, WxPayService pay, int expectedStatus) throws Exception {
    mvc.perform(post(REFRESH).principal(() -> "operator")).andExpect(status().is(expectedStatus));
    verify(pay).refundQueryV3("r1");
    verifyOnly(pay);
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
    verify(pay).refundV3(any());
    verifyOnly(pay);
    verify(refunds, never()).record(any(), any(), any(), any());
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
    when(pay.refundQueryV3("r1")).thenThrow(new WxPayException("timeout")).thenReturn(result);
    refreshOnce(mvc, pay, 502);
    verify(refunds, never()).confirm(any(), any(), any());
    refreshOnce(mvc, pay, 409);
    when(result.getAmount().getRefund()).thenReturn(300);
    when(result.getStatus()).thenReturn("UNKNOWN");
    refreshOnce(mvc, pay, 409);
    verify(refunds, never()).record(any(), any(), any(), any());
    when(result.getStatus()).thenReturn("PROCESSING");
    refreshOnce(mvc, pay, 202);
    verify(refunds).record("merchant", "r1", "wx1", "PROCESSING");
    when(result.getStatus()).thenReturn("ABNORMAL");
    refreshOnce(mvc, pay, 409);
    verify(refunds).record("merchant", "r1", "wx1", "ABNORMAL");
    when(result.getStatus()).thenReturn("CLOSED");
    refreshOnce(mvc, pay, 409);
    verify(refunds).record("merchant", "r1", "wx1", "CLOSED");
    verify(refunds, never()).confirm(anyString(), any(), anyString());
    when(result.getStatus()).thenReturn("SUCCESS");
    when(refunds.confirm("merchant", REFUND, "wx1")).thenReturn(true);
    refreshOnce(mvc, pay, 204);
    refreshOnce(mvc, pay, 204);
    verify(refunds, times(2)).confirm("merchant", REFUND, "wx1");
  }

  // Single-order test fixture. Replace the monitor with a database transaction in production.
  private static final class Ledger implements PayRefundService.Refunds {
    private final Map<String, PayRefundService.Refund> reservations = new HashMap<>();
    private final Map<String, String> confirmations = new HashMap<>();
    private int available = 1000;
    private int credited;

    @Override
    public synchronized PayRefundService.Refund claim(String operator, String merchant, String no) {
      int cents = "r3".equals(no) ? 400 : ("r1".equals(no) || "r2".equals(no)) ? 600 : 0;
      if (!"operator".equals(operator) || !"merchant".equals(merchant)
          || cents == 0 || cents > available || reservations.containsKey(no)) {
        return null;
      }
      PayRefundService.Refund reserved = new PayRefundService.Refund(no, "order", "tx", 1000, cents);
      available -= cents;
      reservations.put(no, reserved);
      return reserved;
    }

    @Override
    public synchronized PayRefundService.Refund find(String operator, String merchant, String no) {
      return "operator".equals(operator) && "merchant".equals(merchant) ? reservations.get(no) : null;
    }

    @Override
    public void record(String merchant, String no, String id, String status) {
      fail("A timeout has no acceptance result");
    }

    @Override
    public synchronized boolean confirm(String merchant, PayRefundService.Refund refund, String id) {
      if (!"merchant".equals(merchant) || refund != reservations.get(refund.refundNo) || id == null) {
        return false;
      }
      if (confirmations.putIfAbsent(refund.refundNo, id) == null) {
        credited += refund.cents;
      }
      return id.equals(confirmations.get(refund.refundNo));
    }
  }

  private static void race(Callable<Void> first, Callable<Void> second) throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CyclicBarrier start = new CyclicBarrier(2);
    try {
      Future<Void> left = pool.submit(() -> {
        start.await(5, TimeUnit.SECONDS);
        return first.call();
      });
      Future<Void> right = pool.submit(() -> {
        start.await(5, TimeUnit.SECONDS);
        return second.call();
      });
      left.get(10, TimeUnit.SECONDS);
      right.get(10, TimeUnit.SECONDS);
    } finally {
      pool.shutdownNow();
    }
  }

  @Test
  public void concurrentRefundsShareTheOrderBalance() throws Exception {
    Ledger ledger = new Ledger();
    checkBalance(ledger, () -> ledger.credited);
  }

  // Seed r1/r2 (600 each) and r3 (400) against one 1000-cent payment before running this contract.
  static void checkBalance(PayRefundService.Refunds refunds, IntSupplier credited) throws Exception {
    WxPayService pay = mock(WxPayService.class);
    WxPayConfig config = new WxPayConfig();
    config.setMchId("merchant");
    when(pay.getConfig()).thenReturn(config);
    when(pay.refundV3(any())).thenThrow(new WxPayException("timeout"));
    PayRefundService service = new PayRefundService(pay, refunds);
    race(() -> submitOrConflict(service, "r1"), () -> submitOrConflict(service, "r2"));
    ArgumentCaptor<WxPayRefundV3Request> request = ArgumentCaptor.forClass(WxPayRefundV3Request.class);
    verify(pay).refundV3(request.capture());
    String winner = request.getValue().getOutRefundNo();
    assertTrue("r1".equals(winner) || "r2".equals(winner));
    assertEquals(request.getValue().getAmount().getRefund().intValue(), 600);
    verifyOnly(pay);
    String other = "r1".equals(winner) ? "r2" : "r1";
    assertNotNull(refunds.find("operator", "merchant", winner));
    assertSame(service.submit("operator", other), PayRefundService.State.REVIEW);
    assertEquals(credited.getAsInt(), 0);

    WxPayRefundQueryV3Result result = mock(WxPayRefundQueryV3Result.class, RETURNS_DEEP_STUBS);
    when(result.getOutRefundNo()).thenReturn(winner);
    when(result.getRefundId()).thenReturn("wx1");
    when(result.getOutTradeNo()).thenReturn("order");
    when(result.getTransactionId()).thenReturn("tx");
    when(result.getAmount().getTotal()).thenReturn(1000);
    when(result.getAmount().getRefund()).thenReturn(600);
    when(result.getAmount().getCurrency()).thenReturn("CNY");
    when(result.getStatus()).thenReturn("SUCCESS");
    when(pay.refundQueryV3(winner)).thenReturn(result);
    Callable<Void> reconcile = () -> {
      assertSame(service.refresh("operator", winner), PayRefundService.State.CONFIRMED);
      return null;
    };
    race(reconcile, reconcile);
    assertEquals(credited.getAsInt(), 600);
    assertSame(service.submit("operator", other), PayRefundService.State.REVIEW);
    PayRefundService.Refund remaining = refunds.claim("operator", "merchant", "r3");
    assertNotNull(remaining);
    assertEquals(remaining.cents, 400);
    assertNull(refunds.claim("operator", "merchant", "r3"));
    assertEquals(credited.getAsInt(), 600);
    verify(pay, times(2)).refundQueryV3(winner);
    verifyOnly(pay);
  }

  private static Void submitOrConflict(PayRefundService service, String no) {
    try {
      assertSame(service.submit("operator", no), PayRefundService.State.REVIEW);
    } catch (WxPayException timeout) {
      assertEquals(timeout.getMessage(), "timeout");
    }
    return null;
  }
}
