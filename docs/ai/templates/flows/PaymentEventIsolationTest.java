package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.PayNotifyService.Order;
import example.wxjava.PayRefundNotifyService.Receipt;
import example.wxjava.PayRefundNotifyService.Refund;
import org.testng.annotations.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** One shared outbox. Use a database transaction and a composite unique key in production. */
public class PaymentEventIsolationTest {
  private static final class Store implements PayNotifyService.Ledger {
    final Map<String, Refund> refunds = new HashMap<>();
    final Set<List<String>> receipts = new HashSet<>();
    final Set<List<String>> tasks = new HashSet<>();
    final Set<List<String>> claimed = new HashSet<>();
    String transaction;
    int credits;

    @Override
    public Order find(String merchant, String orderNo) {
      return "shop".equals(merchant) && "same".equals(orderNo) ? new Order("app", 1000) : null;
    }

    @Override
    public synchronized boolean creditIfPending(String merchant, String orderNo, String appId, int cents, String tx) {
      Order order = find(merchant, orderNo);
      if (order == null || !order.appId.equals(appId) || order.cents != cents) {
        return false;
      }
      if (transaction != null) {
        return transaction.equals(tx);
      }
      transaction = tx;
      credits++;
      tasks.add(Arrays.asList(merchant, "paid", orderNo));
      return true;
    }

    final PayRefundNotifyService.Inbox inbox = new PayRefundNotifyService.Inbox() {
      @Override
      public Refund find(String merchant, String refundNo) {
        return "shop".equals(merchant) ? refunds.get(refundNo) : null;
      }

      @Override
      public boolean insertIfAbsent(String merchant, Refund refund, String status, String eventId) {
        synchronized (Store.this) {
          if (find(merchant, refund.refundNo) != refund) {
            return false;
          }
          receipts.add(Arrays.asList(merchant, status, refund.refundNo));
          return true;
        }
      }
    };

    // Repeated scans after commit must not make an already claimed event available again.
    synchronized void processReceipts() {
      for (List<String> receipt : receipts) {
        if ("SUCCESS".equals(receipt.get(1))) {
          tasks.add(Arrays.asList(receipt.get(0), "refunded", receipt.get(2)));
        }
      }
    }

    synchronized boolean claim(String merchant, String type, String number) {
      List<String> key = Arrays.asList(merchant, type, number);
      return tasks.contains(key) && claimed.add(key);
    }
  }

  private static final class Flow {
    final Store store = new Store();
    final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    final WxPayNotifyV3Result payment = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
    final WxPayRefundNotifyV3Result refund = mock(WxPayRefundNotifyV3Result.class, RETURNS_DEEP_STUBS);
    final PayNotifyService payments = new PayNotifyService(pay, store);
    final PayRefundNotifyService refundService = new PayRefundNotifyService(pay, store.inbox);

    Flow() throws Exception {
      when(pay.getConfig().getMchId()).thenReturn("shop");
      when(pay.getConfig().getAppId()).thenReturn("app");
      when(pay.parseOrderNotifyV3Result(eq("paid"), any(SignatureHeader.class))).thenReturn(payment);
      when(payment.getResult().getMchid()).thenReturn("shop");
      when(payment.getResult().getAppid()).thenReturn("app");
      when(payment.getResult().getTradeState()).thenReturn("SUCCESS");
      when(payment.getResult().getOutTradeNo()).thenReturn("same");
      when(payment.getResult().getTransactionId()).thenReturn("tx");
      when(payment.getResult().getAmount().getCurrency()).thenReturn("CNY");
      when(payment.getResult().getAmount().getTotal()).thenReturn(1000);
      when(pay.parseRefundNotifyV3Result(eq("refund"), any(SignatureHeader.class))).thenReturn(refund);
      when(refund.getResult().getMchid()).thenReturn("shop");
      when(refund.getResult().getOutTradeNo()).thenReturn("same");
      when(refund.getResult().getTransactionId()).thenReturn("tx");
      when(refund.getResult().getAmount().getTotal()).thenReturn(1000);
      store.refunds.put("same", new Refund("same", "r1", "same", "tx", 1000, 300));
      store.refunds.put("second", new Refund("second", "r2", "same", "tx", 1000, 200));
    }

    boolean paid() throws Exception {
      return payments.accept("paid", String.valueOf(Instant.now().getEpochSecond()), "nonce", "mock", "serial");
    }

    Receipt refund(String number, String status, String id) throws Exception {
      Refund local = store.refunds.get(number);
      when(refund.getRawData().getId()).thenReturn(id);
      when(refund.getRawData().getEventType()).thenReturn("REFUND." + status);
      when(refund.getResult().getRefundStatus()).thenReturn(status);
      when(refund.getResult().getOutRefundNo()).thenReturn(number);
      when(refund.getResult().getRefundId()).thenReturn(local.refundId);
      when(refund.getResult().getAmount().getRefund()).thenReturn(local.cents);
      return refundService.accept("refund", String.valueOf(Instant.now().getEpochSecond()), "nonce", "mock", "serial");
    }
  }

  @Test
  public void sameNumberAndTwoPartialRefundsProduceThreeTasks() throws Exception {
    Flow flow = new Flow();
    assertTrue(flow.paid());
    assertTrue(flow.refund("same", "SUCCESS", "a") == Receipt.STORED);
    assertTrue(flow.refund("second", "SUCCESS", "b") == Receipt.STORED);
    flow.store.processReceipts();
    assertEquals(flow.store.tasks.size(), 3);
    assertFalse(flow.store.claim("other", "paid", "same"));
    assertTrue(flow.store.claim("shop", "paid", "same"));
    assertTrue(flow.store.claim("shop", "refunded", "same"));
    assertTrue(flow.store.claim("shop", "refunded", "second"));
    assertTrue(flow.paid());
    assertTrue(flow.refund("same", "SUCCESS", "retry") == Receipt.STORED);
    flow.store.processReceipts();
    assertFalse(flow.store.claim("shop", "paid", "same"));
    assertFalse(flow.store.claim("shop", "refunded", "same"));
    assertEquals(flow.store.credits, 1);
    assertEquals(flow.store.receipts.size(), 2);
    assertEquals(flow.store.tasks.size(), 3);
  }

  @Test
  public void refundBeforePaymentNotificationDoesNotCreditOrder() throws Exception {
    Flow flow = new Flow();
    assertTrue(flow.refund("same", "SUCCESS", "a") == Receipt.STORED);
    flow.store.processReceipts();
    assertEquals(flow.store.credits, 0);
    assertFalse(flow.store.claim("shop", "paid", "same"));
    assertTrue(flow.paid());
    assertTrue(flow.store.claim("shop", "paid", "same"));
    assertTrue(flow.store.claim("shop", "refunded", "same"));
  }

  @Test
  public void unsuccessfulRefundsCannotConsumePaymentTask() throws Exception {
    Flow flow = new Flow();
    assertTrue(flow.paid());
    assertTrue(flow.refund("same", "ABNORMAL", "a") == Receipt.STORED);
    assertTrue(flow.refund("second", "CLOSED", "b") == Receipt.STORED);
    flow.store.processReceipts();
    assertEquals(flow.store.tasks.size(), 1);
    assertTrue(flow.store.claim("shop", "paid", "same"));
    assertTrue(flow.refund("same", "SUCCESS", "c") == Receipt.STORED);
    flow.store.processReceipts();
    assertTrue(flow.store.claim("shop", "refunded", "same"));
  }

  @Test
  public void conflictingTransactionsCannotCreateTasks() throws Exception {
    Flow flow = new Flow();
    assertTrue(flow.paid());
    when(flow.payment.getResult().getTransactionId()).thenReturn("different");
    when(flow.refund.getResult().getTransactionId()).thenReturn("different");
    assertFalse(flow.paid());
    assertTrue(flow.refund("same", "SUCCESS", "a") == Receipt.INVALID);
    assertTrue(flow.store.receipts.isEmpty());
    assertEquals(flow.store.tasks.size(), 1);
    assertEquals(flow.store.credits, 1);
  }
}
