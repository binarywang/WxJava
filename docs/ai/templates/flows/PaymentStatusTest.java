package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** One existing order. Use a database transaction for the real conditional credit. */
public class PaymentStatusTest {
  private static final class Shop implements PayOrderQueryService.Orders, PayNotifyService.Ledger {
    final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    final PayOrderQueryService lookup = new PayOrderQueryService(pay, this);
    final PayNotifyService callback = new PayNotifyService(pay, this);
    String transaction;
    int credits;

    Shop() {
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.getConfig().getAppId()).thenReturn("app");
    }

    @Override
    public PayNotifyService.Order find(String merchant, String orderNo) {
      return "merchant".equals(merchant) && "order-1".equals(orderNo) ? new PayNotifyService.Order("app", 1259) : null;
    }

    @Override
    public PayOrderQueryService.Order findAuthorized(String user, String merchant, String appId, String orderNo) {
      PayNotifyService.Order order = find(merchant, orderNo);
      if (order == null || !"buyer".equals(user) || !order.appId.equals(appId)) {
        return null;
      }
      return new PayOrderQueryService.Order(orderNo, order.cents, transaction);
    }

    @Override
    public boolean creditIfPending(String merchant, String orderNo, String appId, int cents, String id) {
      PayNotifyService.Order order = find(merchant, orderNo);
      if (order == null || !order.appId.equals(appId) || order.cents != cents) {
        return false;
      }
      if (transaction == null) {
        transaction = id;
        credits++;
      }
      return transaction.equals(id);
    }

    String query(String state, String id) throws WxPayException {
      WxPayOrderQueryV3Result row = mock(WxPayOrderQueryV3Result.class, RETURNS_DEEP_STUBS);
      when(row.getMchid()).thenReturn("merchant");
      when(row.getAppid()).thenReturn("app");
      when(row.getOutTradeNo()).thenReturn("order-1");
      when(row.getTradeState()).thenReturn(state);
      when(row.getTransactionId()).thenReturn(id);
      when(row.getAmount().getTotal()).thenReturn(1259);
      when(row.getAmount().getCurrency()).thenReturn("CNY");
      when(pay.queryOrderV3(null, "order-1")).thenReturn(row);
      return lookup.query("buyer", "order-1");
    }

    boolean receive(String id, int cents) throws WxPayException {
      WxPayNotifyV3Result notice = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getAppid()).thenReturn("app");
      when(notice.getResult().getOutTradeNo()).thenReturn("order-1");
      when(notice.getResult().getTradeState()).thenReturn("SUCCESS");
      when(notice.getResult().getTransactionId()).thenReturn(id);
      when(notice.getResult().getAmount().getTotal()).thenReturn(cents);
      when(notice.getResult().getAmount().getCurrency()).thenReturn("CNY");
      when(pay.parseOrderNotifyV3Result(eq("raw"), any(SignatureHeader.class))).thenReturn(notice);
      return callback.accept("raw", String.valueOf(Instant.now().getEpochSecond()), "nonce", "signature", "serial");
    }
  }

  @Test
  public void successfulPollDoesNotReplaceNotification() throws Exception {
    Shop shop = new Shop();
    String state = shop.query("SUCCESS", "tx");
    assertEquals(state, "SUCCESS");
    assertNull(shop.transaction);
    assertFalse(shop.receive("tx", 1));
    assertEquals(shop.credits, 0);
    assertTrue(shop.receive("tx", 1259));
    assertEquals(shop.credits, 1);
  }

  @Test
  public void delayedAndDuplicateNoticesCreditOnceAcrossPolls() throws Exception {
    Shop shop = new Shop();
    String initial = shop.query("NOTPAY", null);
    assertEquals(initial, "NOTPAY");
    assertTrue(shop.receive("tx", 1259));
    String current = shop.query("SUCCESS", "tx");
    assertEquals(current, "SUCCESS");
    assertTrue(shop.receive("tx", 1259));
    assertFalse(shop.receive("other", 1259));
    assertEquals(shop.credits, 1);
    verify(shop.pay, times(2)).queryOrderV3(null, "order-1");
  }

  @Test
  public void rejectConflictingQueryAfterCredit() throws Exception {
    Shop shop = new Shop();
    assertTrue(shop.receive("tx", 1259));
    assertThrows(WxPayException.class, () -> shop.query("SUCCESS", "other"));
    assertEquals(shop.transaction, "tx");
    assertEquals(shop.credits, 1);
  }

  @Test
  public void paymentDoesNotGrantAnotherBuyerAccess() throws Exception {
    Shop shop = new Shop();
    assertTrue(shop.receive("tx", 1259));
    assertNull(shop.lookup.query("other", "order-1"));
    verify(shop.pay, never()).queryOrderV3(any(), any());
    assertEquals(shop.credits, 1);
  }
}
