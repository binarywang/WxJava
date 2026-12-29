package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.testng.annotations.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** Two partial refunds on one order. Production inbox writes require a transaction and a unique key. */
public class RefundStatusTest {
  private static final class Shop implements PayRefundQueryService.Records, PayRefundNotifyService.Inbox {
    final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    final PayRefundQueryService lookup = new PayRefundQueryService(pay, this);
    final PayRefundNotifyService callback = new PayRefundNotifyService(pay, this);
    final Map<String, PayRefundNotifyService.Refund> refunds = new HashMap<>();
    final Map<String, String> events = new HashMap<>();

    Shop() {
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      refunds.put("R1", new PayRefundNotifyService.Refund("R1", "wx1", "order", "tx", 1000, 300));
      refunds.put("R2", new PayRefundNotifyService.Refund("R2", "wx2", "order", "tx", 1000, 200));
    }

    @Override
    public PayRefundNotifyService.Refund find(String merchant, String refundNo) {
      return "merchant".equals(merchant) ? refunds.get(refundNo) : null;
    }

    @Override
    public PayRefundQueryService.Refund findAuthorized(String user, String merchant, String refundNo) {
      PayRefundNotifyService.Refund row = find(merchant, refundNo);
      if (row == null || !"buyer".equals(user)) {
        return null;
      }
      return new PayRefundQueryService.Refund(row.refundNo, row.orderNo, row.transactionId, row.refundId,
          row.total, row.cents);
    }

    @Override
    public boolean insertIfAbsent(String merchant, PayRefundNotifyService.Refund row, String status, String eventId) {
      if (find(merchant, row.refundNo) != row) {
        return false;
      }
      events.putIfAbsent(merchant + ":" + row.refundNo + ":" + status, eventId);
      return true;
    }

    String query(String no, String id, int cents) throws WxPayException {
      WxPayRefundQueryV3Result row = mock(WxPayRefundQueryV3Result.class, RETURNS_DEEP_STUBS);
      when(row.getOutRefundNo()).thenReturn(no);
      when(row.getRefundId()).thenReturn(id);
      when(row.getOutTradeNo()).thenReturn("order");
      when(row.getTransactionId()).thenReturn("tx");
      when(row.getAmount().getTotal()).thenReturn(1000);
      when(row.getAmount().getRefund()).thenReturn(cents);
      when(row.getAmount().getCurrency()).thenReturn("CNY");
      when(row.getStatus()).thenReturn("SUCCESS");
      when(pay.refundQueryV3(no)).thenReturn(row);
      return lookup.query("buyer", no);
    }

    PayRefundNotifyService.Receipt receive(String no, String id, int cents, String status, String event)
        throws WxPayException {
      WxPayRefundNotifyV3Result notice = mock(WxPayRefundNotifyV3Result.class, RETURNS_DEEP_STUBS);
      when(notice.getRawData().getId()).thenReturn(event);
      when(notice.getRawData().getEventType()).thenReturn("REFUND." + status);
      when(notice.getResult().getRefundStatus()).thenReturn(status);
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getOutRefundNo()).thenReturn(no);
      when(notice.getResult().getRefundId()).thenReturn(id);
      when(notice.getResult().getOutTradeNo()).thenReturn("order");
      when(notice.getResult().getTransactionId()).thenReturn("tx");
      when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
      when(notice.getResult().getAmount().getRefund()).thenReturn(cents);
      when(pay.parseRefundNotifyV3Result(eq("raw"), any(SignatureHeader.class))).thenReturn(notice);
      return callback.accept("raw", String.valueOf(Instant.now().getEpochSecond()), "nonce", "signature", "serial");
    }
  }

  @Test
  public void pollCannotCreateAnInboxEvent() throws Exception {
    Shop shop = new Shop();
    assertNull(shop.lookup.query("other", "R1"));
    verify(shop.pay, never()).refundQueryV3(anyString());
    String state = shop.query("R1", "wx1", 300);
    assertEquals(state, "SUCCESS");
    assertTrue(shop.events.isEmpty());
    assertSame(shop.receive("R1", "wx1", 300, "SUCCESS", "first"), PayRefundNotifyService.Receipt.STORED);
    assertEquals(shop.events.size(), 1);
  }

  @Test
  public void isolatePartialRefundsAndKeepFirstDelivery() throws Exception {
    Shop shop = new Shop();
    assertSame(shop.receive("R2", "wx2", 200, "SUCCESS", "second"), PayRefundNotifyService.Receipt.STORED);
    assertSame(shop.receive("R1", "wx1", 300, "ABNORMAL", "pending"), PayRefundNotifyService.Receipt.STORED);
    String state = shop.query("R1", "wx1", 300);
    assertEquals(state, "SUCCESS");
    assertSame(shop.receive("R1", "wx1", 300, "SUCCESS", "first"), PayRefundNotifyService.Receipt.STORED);
    assertSame(shop.receive("R2", "wx2", 200, "SUCCESS", "retry"), PayRefundNotifyService.Receipt.STORED);
    assertEquals(shop.events.size(), 3);
    assertEquals(shop.events.get("merchant:R2:SUCCESS"), "second");
    assertEquals(shop.events.get("merchant:R1:ABNORMAL"), "pending");
    assertEquals(shop.events.get("merchant:R1:SUCCESS"), "first");
  }

  @Test
  public void rejectSiblingRefundIdOrAmountOnBothPaths() throws Exception {
    Shop shop = new Shop();
    assertThrows(WxPayException.class, () -> shop.query("R1", "wx2", 300));
    assertThrows(WxPayException.class, () -> shop.query("R1", "wx1", 200));
    assertSame(shop.receive("R1", "wx2", 300, "SUCCESS", "other-id"), PayRefundNotifyService.Receipt.INVALID);
    assertSame(shop.receive("R1", "wx1", 200, "SUCCESS", "other-amount"), PayRefundNotifyService.Receipt.INVALID);
    assertTrue(shop.events.isEmpty());
  }

  @Test
  public void retryEarlyNotificationAfterLocalCommit() throws Exception {
    Shop shop = new Shop();
    PayRefundNotifyService.Refund reservation = shop.refunds.remove("R2");
    assertSame(shop.receive("R2", "wx2", 200, "SUCCESS", "early"), PayRefundNotifyService.Receipt.RETRY);
    assertNull(shop.lookup.query("buyer", "R2"));
    verify(shop.pay, never()).refundQueryV3(anyString());
    assertTrue(shop.events.isEmpty());
    shop.refunds.put("R2", reservation);
    assertSame(shop.receive("R2", "wx2", 200, "SUCCESS", "early"), PayRefundNotifyService.Receipt.STORED);
    assertEquals(shop.events.size(), 1);
  }
}
