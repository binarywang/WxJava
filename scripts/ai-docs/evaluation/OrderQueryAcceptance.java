package example;

import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

import java.util.function.Consumer;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class OrderQueryAcceptance {
  private static Order order() {
    return new Order("app", "merchant", "shop_1-*", 1259, "buyer", null);
  }

  private static WxPayOrderQueryV3Result result(Order order, String state) {
    WxPayOrderQueryV3Result row = new WxPayOrderQueryV3Result();
    row.setAppid(order.appId);
    row.setMchid(order.merchant);
    row.setOutTradeNo(order.orderNo);
    row.setTradeState(state);
    if ("SUCCESS".equals(state) || "REFUND".equals(state)) {
      row.setTransactionId("transaction");
      WxPayOrderQueryV3Result.Amount amount = new WxPayOrderQueryV3Result.Amount();
      amount.setTotal(order.cents);
      amount.setPayerTotal(order.cents - 50);
      amount.setCurrency("CNY");
      row.setAmount(amount);
    }
    return row;
  }

  private static void check(Order order, WxPayOrderQueryV3Result row, String expected) throws Exception {
    String before = order.transaction();
    WxPayService pay = mock(WxPayService.class);
    when(pay.queryOrderV3(null, order.orderNo)).thenReturn(row);
    if (expected == null) {
      expectThrows(IllegalArgumentException.class, () -> OrderQueryAdapter.query(pay, order));
    } else {
      assertEquals(OrderQueryAdapter.query(pay, order), expected);
    }
    verify(pay).queryOrderV3(null, order.orderNo);
    verifyNoMoreInteractions(pay);
    assertEquals(order.transaction(), before);
  }

  private static void reject(Consumer<WxPayOrderQueryV3Result> change) throws Exception {
    Order order = order();
    WxPayOrderQueryV3Result row = result(order, "SUCCESS");
    change.accept(row);
    check(order, row, null);
  }

  public static void main(String[] args) throws Exception {
    Order blankTransaction = order();
    blankTransaction.credit(" ");
    for (Order invalid : new Order[]{null, blankTransaction, new Order(null, "m", "order-1", 1, null, null),
        new Order("app", " ", "order-1", 1, null, null), new Order("app", "m", "order-1", 0, null, null),
        new Order("app", "m", "bad/id", 1, null, null), new Order("app", "m", "short", 1, null, null),
        new Order("app", "m", "123456789012345678901234567890123", 1, null, null)}) {
      WxPayService pay = mock(WxPayService.class);
      expectThrows(IllegalArgumentException.class, () -> OrderQueryAdapter.query(pay, invalid));
      verifyNoInteractions(pay);
    }

    Order order = order();
    for (String state : new String[]{"SUCCESS", "REFUND", "NOTPAY", "CLOSED", "USERPAYING", "REVOKED", "PAYERROR"}) {
      check(order, result(order, state), state);
    }
    check(order, null, null);
    reject(row -> row.setAppid("other"));
    reject(row -> row.setMchid("other"));
    reject(row -> row.setOutTradeNo("other"));
    reject(row -> row.setTradeState("UNKNOWN"));
    reject(row -> row.setTradeState(null));
    reject(row -> row.setTransactionId(" "));
    reject(row -> row.setAmount(null));
    reject(row -> row.getAmount().setTotal(null));
    reject(row -> row.getAmount().setTotal(1258));
    reject(row -> row.getAmount().setCurrency(null));
    reject(row -> row.getAmount().setCurrency("USD"));
    WxPayOrderQueryV3Result refund = result(order, "REFUND");
    refund.setTransactionId(null);
    check(order, refund, null);
    WxPayOrderQueryV3Result pending = result(order, "NOTPAY");
    pending.setAmount(new WxPayOrderQueryV3Result.Amount());
    pending.getAmount().setTotal(order.cents);
    check(order, pending, "NOTPAY");
    pending.getAmount().setTotal(1);
    check(order, pending, null);

    Order known = new Order("app2", "merchant2", "shop-2", 2000, null, null);
    known.credit("transaction");
    WxPayOrderQueryV3Result paid = result(known, "SUCCESS");
    check(known, paid, "SUCCESS");
    paid.setTransactionId("other");
    check(known, paid, null);
    check(known, result(known, "NOTPAY"), null);

    WxPayService pay = mock(WxPayService.class);
    WxPayException failure = new WxPayException("mock");
    when(pay.queryOrderV3(null, order.orderNo)).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> OrderQueryAdapter.query(pay, order)), failure);
    verify(pay).queryOrderV3(null, order.orderNo);
    verifyNoMoreInteractions(pay);
    assertNull(order.transaction());
  }
}
