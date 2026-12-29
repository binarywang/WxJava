package example;

import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class NotifyAcceptance {
  private static WxPayNotifyV3Result notice() {
    WxPayNotifyV3Result notice = new WxPayNotifyV3Result();
    WxPayNotifyV3Result.DecryptNotifyResult result = new WxPayNotifyV3Result.DecryptNotifyResult();
    result.setAppid("app-2");
    result.setMchid("merchant-7");
    result.setOutTradeNo("order-9");
    result.setTradeState("SUCCESS");
    result.setTransactionId("tx-4");
    WxPayNotifyV3Result.Amount amount = new WxPayNotifyV3Result.Amount();
    amount.setTotal(1099);
    amount.setCurrency("CNY");
    result.setAmount(amount);
    notice.setResult(result);
    return notice;
  }

  public static void main(String[] args) throws Exception {
    WxPayService pay = mock(WxPayService.class);
    Order order = new Order("app-2", "merchant-7", "order-9", 1099, "buyer", "https://example.org");
    NotificationChecks<WxPayNotifyV3Result> checks = new NotificationChecks<>(pay,
        WxPayService::parseOrderNotifyV3Result, (raw, time, nonce, signature, serial) ->
            NotifyAdapter.accept(pay, order, raw, time, nonce, signature, serial));
    checks.rejectIncomplete();
    checks.rejectSignature();
    assertNull(order.transaction());
    for (int i = 0; i < 10; i++) {
      WxPayNotifyV3Result invalid = notice();
      WxPayNotifyV3Result.DecryptNotifyResult value = invalid.getResult();
      switch (i) {
        case 0: value.setAppid("other"); break;
        case 1: value.setMchid("other"); break;
        case 2: value.setOutTradeNo("other"); break;
        case 3: value.setTradeState("NOTPAY"); break;
        case 4: value.setTransactionId(" "); break;
        case 5: value.getAmount().setTotal(1098); break;
        case 6: value.getAmount().setCurrency("USD"); break;
        case 7: value.setAmount(null); break;
        case 8: invalid.setResult(null); break;
        default: invalid = null;
      }
      WxPayNotifyV3Result row = invalid;
      expectThrows(IllegalArgumentException.class, () -> checks.deliver(row));
      assertNull(order.transaction());
    }
    WxPayNotifyV3Result valid = notice();
    assertTrue(checks.deliver(valid));
    assertEquals(order.transaction(), "tx-4");
    assertFalse(checks.deliver(valid));
    checks.rejectSignature();
    valid.getResult().setTransactionId("other");
    expectThrows(IllegalStateException.class, () -> checks.deliver(valid));
    assertEquals(order.transaction(), "tx-4");
  }
}
