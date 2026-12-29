package example;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

final class NotificationChecks<T> {
  interface Parser<T> {
    T parse(WxPayService pay, String raw, SignatureHeader header) throws WxPayException;
  }

  interface Callback {
    boolean accept(String raw, String timestamp, String nonce, String signature, String serial) throws WxPayException;
  }

  private final WxPayService pay;
  private final Parser<T> parser;
  private final Callback callback;
  private int sequence;

  NotificationChecks(WxPayService pay, Parser<T> parser, Callback callback) {
    this.pay = pay;
    this.parser = parser;
    this.callback = callback;
  }

  void rejectIncomplete() {
    for (int i = 0; i < 5; i++) {
      for (String bad : new String[]{null, "", "  "}) {
        String[] parts = {"{}", String.valueOf(Instant.now().getEpochSecond()), "nonce", "mock-signature", "serial"};
        parts[i] = bad;
        expectThrows(IllegalArgumentException.class,
            () -> callback.accept(parts[0], parts[1], parts[2], parts[3], parts[4]));
      }
    }
    verifyNoInteractions(pay);
  }

  boolean deliver(T result) throws WxPayException {
    return deliver(result, null);
  }

  void rejectSignature() {
    WxPayException failure = new WxPayException("mock");
    assertSame(expectThrows(WxPayException.class, () -> deliver(null, failure)), failure);
  }

  private boolean deliver(T result, WxPayException failure) throws WxPayException {
    int attempt = ++sequence;
    String raw = " { \"example\": \"通知-" + attempt + "\" }\n";
    String time = String.valueOf(Instant.now().getEpochSecond() - attempt);
    String nonce = "nonce-" + attempt;
    String signature = "mock-signature-" + attempt;
    String serial = "serial-" + attempt;
    // Inspect the header at the SDK boundary, before the adapter can change the mutable object.
    parser.parse(doAnswer(call -> {
      assertEquals((String) call.getArgument(0), raw);
      SignatureHeader header = call.getArgument(1);
      assertNotNull(header);
      assertEquals(header.getTimeStamp(), time);
      assertEquals(header.getNonce(), nonce);
      assertEquals(header.getSignature(), signature);
      assertEquals(header.getSerial(), serial);
      if (failure != null) {
        throw failure;
      }
      return result;
    }).when(pay), any(), any());
    try {
      return callback.accept(raw, time, nonce, signature, serial);
    } finally {
      parser.parse(verify(pay), eq(raw), any(SignatureHeader.class));
      verify(pay, atLeast(0)).getConfig();
      verifyNoMoreInteractions(pay);
      clearInvocations(pay);
    }
  }
}
