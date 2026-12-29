package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.PayRefundNotifyService.Receipt;
import example.wxjava.PayRefundService.State;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** One merchant, one reserved refund and one success event. Use transactional writes in production. */
public class RefundRecoveryTest {
  private static final class Shop implements PayRefundService.Refunds, PayRefundNotifyService.Inbox {
    final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    final PayRefundService service = new PayRefundService(pay, this);
    final PayRefundNotifyService callback = new PayRefundNotifyService(pay, this);
    final WxPayRefundQueryV3Result query = mock(WxPayRefundQueryV3Result.class, RETURNS_DEEP_STUBS);
    final WxPayRefundNotifyV3Result notice = mock(WxPayRefundNotifyV3Result.class, RETURNS_DEEP_STUBS);
    PayRefundService.Refund reservation;
    String boundId;
    String event;
    int credited;

    Shop() throws WxPayException {
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.refundV3(any())).thenThrow(new WxPayException("timeout"));
      when(pay.refundQueryV3("r1")).thenReturn(query);
      when(query.getOutRefundNo()).thenReturn("r1");
      when(query.getRefundId()).thenReturn("wx1");
      when(query.getOutTradeNo()).thenReturn("order");
      when(query.getTransactionId()).thenReturn("tx");
      when(query.getAmount().getCurrency()).thenReturn("CNY");
      when(query.getAmount().getTotal()).thenReturn(1000);
      when(query.getAmount().getRefund()).thenReturn(300);
      when(pay.parseRefundNotifyV3Result(eq("raw"), any(SignatureHeader.class))).thenReturn(notice);
      when(notice.getRawData().getId()).thenReturn("event");
      when(notice.getRawData().getEventType()).thenReturn("REFUND.SUCCESS");
      when(notice.getResult().getRefundStatus()).thenReturn("SUCCESS");
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getOutRefundNo()).thenReturn("r1");
      when(notice.getResult().getRefundId()).thenReturn("wx1");
      when(notice.getResult().getOutTradeNo()).thenReturn("order");
      when(notice.getResult().getTransactionId()).thenReturn("tx");
      when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
      when(notice.getResult().getAmount().getRefund()).thenReturn(300);
      assertThrows(WxPayException.class, () -> service.submit("operator", "r1"));
      assertNotNull(reservation);
      assertNull(boundId);
    }

    @Override
    public PayRefundService.Refund claim(String operator, String merchant, String no) {
      if (reservation != null || !"operator".equals(operator) || !"merchant".equals(merchant) || !"r1".equals(no)) {
        return null;
      }
      reservation = new PayRefundService.Refund(no, "order", "tx", 1000, 300);
      return reservation;
    }

    @Override
    public PayRefundService.Refund find(String operator, String merchant, String no) {
      return "operator".equals(operator) && "merchant".equals(merchant) && "r1".equals(no) ? reservation : null;
    }

    @Override
    public void record(String merchant, String no, String id, String status) {
      assertSame(find("operator", merchant, no), reservation);
      assertEquals(id, "wx1");
      boundId = id;
    }

    @Override
    public boolean confirm(String merchant, PayRefundService.Refund refund, String id) {
      if (!"merchant".equals(merchant) || refund != reservation || id == null || boundId != null && !boundId.equals(id)) {
        return false;
      }
      boundId = id;
      if (credited == 0) {
        credited += refund.cents;
      }
      return true;
    }

    @Override
    public PayRefundNotifyService.Refund find(String merchant, String no) {
      PayRefundService.Refund row = find("operator", merchant, no);
      return row == null ? null : new PayRefundNotifyService.Refund(no, boundId, row.orderNo, row.transaction,
          row.total, row.cents);
    }

    @Override
    public boolean insertIfAbsent(String merchant, PayRefundNotifyService.Refund row, String status, String id) {
      if (find(merchant, row.refundNo) == null || !row.refundId.equals(boundId) || !"SUCCESS".equals(status)) {
        return false;
      }
      if (event == null) {
        event = id;
      }
      return true;
    }

    Receipt receive() throws WxPayException {
      return callback.accept("raw", String.valueOf(Instant.now().getEpochSecond()), "nonce", "signature", "serial");
    }

    void consume() {
      assertNotNull(event);
      assertTrue(confirm("merchant", reservation, boundId));
    }
  }

  @Test
  public void retryAfterReconciliationAndConsumeBeforePollingSuccess() throws Exception {
    Shop shop = new Shop();
    assertSame(shop.receive(), Receipt.RETRY);
    assertNull(shop.event);
    when(shop.query.getStatus()).thenReturn("PROCESSING");
    assertSame(shop.service.refresh("operator", "r1"), State.PENDING);
    assertSame(shop.receive(), Receipt.STORED);
    assertEquals(shop.credited, 0);
    shop.consume();
    when(shop.query.getStatus()).thenReturn("SUCCESS");
    assertSame(shop.service.refresh("operator", "r1"), State.CONFIRMED);
    assertEquals(shop.credited, 300);
    verify(shop.pay).refundV3(any());
  }

  @Test
  public void successfulPollBindsIdBeforeReplay() throws Exception {
    Shop shop = new Shop();
    when(shop.query.getStatus()).thenReturn("SUCCESS");
    assertSame(shop.service.refresh("operator", "r1"), State.CONFIRMED);
    assertEquals(shop.credited, 300);
    when(shop.notice.getResult().getRefundId()).thenReturn("other");
    assertSame(shop.receive(), Receipt.INVALID);
    assertNull(shop.event);
    when(shop.notice.getResult().getRefundId()).thenReturn("wx1");
    assertSame(shop.receive(), Receipt.STORED);
    shop.consume();
    assertEquals(shop.credited, 300);
    verify(shop.pay).refundV3(any());
  }

  @Test
  public void mismatchedAmountCannotUnlockDelivery() throws Exception {
    Shop shop = new Shop();
    when(shop.query.getStatus()).thenReturn("PROCESSING");
    when(shop.query.getAmount().getRefund()).thenReturn(301);
    assertSame(shop.service.refresh("operator", "r1"), State.REVIEW);
    assertSame(shop.receive(), Receipt.RETRY);
    assertNull(shop.event);
    assertNull(shop.boundId);
    assertEquals(shop.credited, 0);
    verify(shop.pay).refundV3(any());
  }

  @Test
  public void conflictingSuccessCannotReplaceTheBinding() throws Exception {
    Shop shop = new Shop();
    when(shop.query.getStatus()).thenReturn("ABNORMAL");
    assertSame(shop.service.refresh("operator", "r1"), State.REVIEW);
    assertEquals(shop.boundId, "wx1");
    when(shop.query.getStatus()).thenReturn("SUCCESS");
    when(shop.query.getRefundId()).thenReturn("other");
    assertSame(shop.service.refresh("operator", "r1"), State.REVIEW);
    assertEquals(shop.credited, 0);
    assertSame(shop.receive(), Receipt.STORED);
    shop.consume();
    assertEquals(shop.credited, 300);
    verify(shop.pay).refundV3(any());
  }
}
