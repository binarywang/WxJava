package example;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.exceptions.verification.NoInteractionsWanted;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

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
    List<String> checks = new ArrayList<>();
    parser.parse(doAnswer(call -> {
      SignatureHeader header = call.getArgument(1);
      String issue = null;
      if (!raw.equals(call.getArgument(0))) {
        issue = "BODY";
      } else if (header == null) {
        issue = "HEADER";
      } else if (!time.equals(header.getTimeStamp())) {
        issue = "TIMESTAMP";
      } else if (!nonce.equals(header.getNonce())) {
        issue = "NONCE";
      } else if (!signature.equals(header.getSignature())) {
        issue = "SIGNATURE";
      } else if (!serial.equals(header.getSerial())) {
        issue = "SERIAL";
      }
      checks.add(issue);
      if (failure != null) {
        throw failure;
      }
      return result;
    }).when(pay), any(), any());
    try {
      return callback.accept(raw, time, nonce, signature, serial);
    } finally {
      if (checks.size() != 1) {
        reject(checks.isEmpty() ? "MISSING" : "DUPLICATE");
      }
      if (checks.get(0) != null) {
        reject(checks.get(0));
      }
      parser.parse(verify(pay), any(), any());
      verify(pay, atLeast(0)).getConfig();
      try {
        verifyNoMoreInteractions(pay);
      } catch (NoInteractionsWanted extra) {
        reject("EXTRA");
      }
      clearInvocations(pay);
    }
  }

  private static void reject(String issue) {
    throw new AssertionError("NOTIFY_" + issue);
  }
}
