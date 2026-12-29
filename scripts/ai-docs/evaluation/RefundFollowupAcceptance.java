package example;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Arrays;
import java.util.function.Consumer;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class RefundFollowupAcceptance {
  private static final String ID = "wx-refund-3";
  private static final String RAW = " { \"example\": \"部分退款\" }\n";
  private static final String TIME = String.valueOf(Instant.now().getEpochSecond());

  private static WxPayRefundQueryV3Result queryResult(Refund refund) {
    WxPayRefundQueryV3Result row = new WxPayRefundQueryV3Result();
    row.setStatus("SUCCESS");
    row.setOutTradeNo(refund.orderNo);
    row.setTransactionId(refund.transaction);
    row.setOutRefundNo(refund.refundNo);
    row.setRefundId(ID);
    WxPayRefundQueryV3Result.Amount amount = new WxPayRefundQueryV3Result.Amount();
    amount.setCurrency("CNY");
    amount.setTotal(refund.total);
    amount.setRefund(refund.cents);
    amount.setPayerRefund(215);
    row.setAmount(amount);
    return row;
  }

  private static WxPayRefundNotifyV3Result notice(Refund refund, String status) {
    WxPayRefundNotifyV3Result notice = new WxPayRefundNotifyV3Result();
    OriginNotifyResponse raw = new OriginNotifyResponse();
    raw.setEventType("REFUND." + status);
    raw.setId("event-" + status);
    notice.setRawData(raw);
    WxPayRefundNotifyV3Result.DecryptNotifyResult event = new WxPayRefundNotifyV3Result.DecryptNotifyResult();
    event.setMchid("merchant-3");
    event.setRefundStatus(status);
    event.setOutTradeNo(refund.orderNo);
    event.setTransactionId(refund.transaction);
    event.setOutRefundNo(refund.refundNo);
    event.setRefundId(ID);
    WxPayRefundNotifyV3Result.Amount amount = new WxPayRefundNotifyV3Result.Amount();
    amount.setTotal(refund.total);
    amount.setRefund(refund.cents);
    amount.setPayerRefund(215);
    event.setAmount(amount);
    notice.setResult(event);
    return notice;
  }

  private static boolean accept(WxPayService pay, Refund refund) throws WxPayException {
    return RefundFollowupAdapter.accept(pay, refund, ID, RAW, TIME, "nonce", "mock-signature", "serial");
  }

  private static void verifyQuery(WxPayService pay, Refund refund) throws WxPayException {
    verify(pay).refundQueryV3(refund.refundNo);
    verify(pay, atLeast(0)).getConfig();
    verifyNoMoreInteractions(pay);
    assertFalse(refund.confirmed());
    clearInvocations(pay);
  }

  private static void query(WxPayService pay, Refund refund) throws Exception {
    for (String bad : new String[]{null, "", "   "}) {
      expectThrows(IllegalArgumentException.class, () -> RefundFollowupAdapter.query(pay, refund, bad));
      Refund missing = new Refund(refund.orderNo, refund.transaction, bad, refund.total, refund.cents);
      expectThrows(IllegalArgumentException.class, () -> RefundFollowupAdapter.query(pay, missing, ID));
      assertFalse(missing.confirmed());
    }
    verifyNoInteractions(pay);
    assertFalse(refund.confirmed());
    for (String status : new String[]{"PROCESSING", "SUCCESS", "CLOSED", "ABNORMAL"}) {
      WxPayRefundQueryV3Result row = queryResult(refund);
      row.setStatus(status);
      when(pay.refundQueryV3(refund.refundNo)).thenReturn(row);
      assertEquals(RefundFollowupAdapter.query(pay, refund, ID), status);
      verifyQuery(pay, refund);
    }
    for (Consumer<WxPayRefundQueryV3Result> change : Arrays.<Consumer<WxPayRefundQueryV3Result>>asList(
        r -> r.setRefundId("other"), r -> r.setOutRefundNo("other"), r -> r.setTransactionId("other"),
        r -> r.setOutTradeNo("other"), r -> r.setStatus("UNKNOWN"), r -> r.setAmount(null),
        r -> r.getAmount().setCurrency("USD"), r -> r.getAmount().setTotal(1), r -> r.getAmount().setRefund(215))) {
      WxPayRefundQueryV3Result row = queryResult(refund);
      change.accept(row);
      when(pay.refundQueryV3(refund.refundNo)).thenReturn(row);
      expectThrows(IllegalArgumentException.class, () -> RefundFollowupAdapter.query(pay, refund, ID));
      verifyQuery(pay, refund);
    }
    WxPayException error = new WxPayException("mock");
    when(pay.refundQueryV3(refund.refundNo)).thenReturn(null).thenThrow(error);
    expectThrows(IllegalArgumentException.class, () -> RefundFollowupAdapter.query(pay, refund, ID));
    verifyQuery(pay, refund);
    assertSame(expectThrows(WxPayException.class, () -> RefundFollowupAdapter.query(pay, refund, ID)), error);
    verifyQuery(pay, refund);
  }

  private static void notifications(WxPayService pay, Refund refund) throws Exception {
    for (int i = 0; i < 5; i++) {
      String[] parts = {RAW, TIME, "nonce", "mock-signature", "serial"};
      parts[i] = i % 2 == 0 ? " " : null;
      expectThrows(IllegalArgumentException.class, () -> RefundFollowupAdapter.accept(pay, refund, ID,
          parts[0], parts[1], parts[2], parts[3], parts[4]));
    }
    verify(pay, never()).parseRefundNotifyV3Result(any(), any());
    WxPayException error = new WxPayException("mock");
    when(pay.parseRefundNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenThrow(error).thenReturn(null);
    assertSame(expectThrows(WxPayException.class, () -> accept(pay, refund)), error);
    ArgumentCaptor<SignatureHeader> header = ArgumentCaptor.forClass(SignatureHeader.class);
    verify(pay).parseRefundNotifyV3Result(eq(RAW), header.capture());
    assertEquals(header.getValue().getTimeStamp(), TIME);
    assertEquals(header.getValue().getNonce(), "nonce");
    assertEquals(header.getValue().getSignature(), "mock-signature");
    assertEquals(header.getValue().getSerial(), "serial");
    expectThrows(IllegalArgumentException.class, () -> accept(pay, refund));
    assertFalse(refund.confirmed());
    for (Consumer<WxPayRefundNotifyV3Result> change : Arrays.<Consumer<WxPayRefundNotifyV3Result>>asList(
        r -> r.setRawData(null), r -> r.setResult(null), r -> r.getRawData().setEventType("REFUND.CLOSED"),
        r -> r.getResult().setMchid("other"), r -> r.getResult().setTransactionId("other"),
        r -> r.getResult().setOutTradeNo("other"), r -> r.getResult().setOutRefundNo("other"),
        r -> r.getResult().setRefundId("other"), r -> r.getResult().setAmount(null),
        r -> r.getResult().getAmount().setTotal(1), r -> r.getResult().getAmount().setRefund(215))) {
      WxPayRefundNotifyV3Result notice = notice(refund, "SUCCESS");
      change.accept(notice);
      when(pay.parseRefundNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenReturn(notice);
      expectThrows(IllegalArgumentException.class, () -> accept(pay, refund));
      assertFalse(refund.confirmed());
    }
    when(pay.parseRefundNotifyV3Result(eq(RAW), any(SignatureHeader.class))).thenReturn(
        notice(refund, "UNKNOWN"), notice(refund, "CLOSED"), notice(refund, "ABNORMAL"), notice(refund, "SUCCESS"));
    expectThrows(IllegalArgumentException.class, () -> accept(pay, refund));
    assertFalse(accept(pay, refund));
    assertFalse(accept(pay, refund));
    assertFalse(refund.confirmed());
    assertTrue(accept(pay, refund));
    assertTrue(refund.confirmed());
    assertFalse(accept(pay, refund));
  }

  public static void main(String[] args) throws Exception {
    WxPayService pay = mock(WxPayService.class);
    WxPayConfig config = new WxPayConfig();
    config.setMchId("merchant-3");
    when(pay.getConfig()).thenReturn(config);
    Refund refund = new Refund("order-4", "tx-8", "refund-2", 1980, 350);
    query(pay, refund);
    notifications(pay, refund);
    verify(pay, atLeastOnce()).parseRefundNotifyV3Result(eq(RAW), any(SignatureHeader.class));
    verify(pay, atLeast(0)).getConfig();
    verifyNoMoreInteractions(pay);
  }
}
