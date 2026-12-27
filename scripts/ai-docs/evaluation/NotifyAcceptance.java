package example;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class NotifyAcceptance {
  private static final String RAW = " { \"event\": \"mock\" }\n";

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

  private static boolean accept(WxPayService pay, Order order) throws WxPayException {
    return NotifyAdapter.accept(pay, order, RAW, "123", "nonce", "mock-signature", "serial");
  }

  public static void main(String[] args) throws Exception {
    WxPayService pay = mock(WxPayService.class);
    Order order = new Order("app-2", "merchant-7", "order-9", 1099, "buyer", "https://example.org");
    for (int i = 0; i < 5; i++) {
      String[] fields = {RAW, "123", "nonce", "mock-signature", "serial"};
      fields[i] = i % 2 == 0 ? " " : null;
      expectThrows(IllegalArgumentException.class,
          () -> NotifyAdapter.accept(pay, order, fields[0], fields[1], fields[2], fields[3], fields[4]));
    }
    verifyNoInteractions(pay);
    WxPayException failure = new WxPayException("mock");
    when(pay.parseOrderNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> accept(pay, order)), failure);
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
      doReturn(invalid).when(pay).parseOrderNotifyV3Result(eq(RAW), any(SignatureHeader.class));
      expectThrows(IllegalArgumentException.class, () -> accept(pay, order));
      assertNull(order.transaction());
    }
    WxPayService verified = mock(WxPayService.class);
    WxPayNotifyV3Result valid = notice();
    when(verified.parseOrderNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenReturn(valid);
    assertTrue(accept(verified, order));
    assertEquals(order.transaction(), "tx-4");
    assertFalse(accept(verified, order));
    valid.getResult().setTransactionId("other");
    expectThrows(IllegalStateException.class, () -> accept(verified, order));
    assertEquals(order.transaction(), "tx-4");
    ArgumentCaptor<SignatureHeader> headers = ArgumentCaptor.forClass(SignatureHeader.class);
    verify(verified, times(3)).parseOrderNotifyV3Result(eq(RAW), headers.capture());
    for (SignatureHeader header : headers.getAllValues()) {
      assertEquals(header.getTimeStamp(), "123");
      assertEquals(header.getNonce(), "nonce");
      assertEquals(header.getSignature(), "mock-signature");
      assertEquals(header.getSerial(), "serial");
    }
  }
}
