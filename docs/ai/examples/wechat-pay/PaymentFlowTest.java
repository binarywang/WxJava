import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.stream.IntStream;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class PaymentFlowTest {
  @Test
  public void lookupDoesNotCreateOrdersOrRefunds() throws Exception {
    WxPayService pay = mock(WxPayService.class);
    expectThrows(IllegalArgumentException.class,
        () -> PayOrderQuery.status(pay, "app", "merchant", "bad/path", 1000, null));
    verifyNoInteractions(pay);

    WxPayOrderQueryV3Result row = mock(WxPayOrderQueryV3Result.class);
    when(pay.queryOrderV3(null, "order-1")).thenReturn(row);
    when(row.getAppid()).thenReturn("app");
    when(row.getMchid()).thenReturn("merchant");
    when(row.getOutTradeNo()).thenReturn("order-1");
    when(row.getTradeState()).thenReturn("NOTPAY");
    assertEquals(PayOrderQuery.status(pay, "app", "merchant", "order-1", 1000, null), "NOTPAY");
    when(row.getTradeState()).thenReturn("SUCCESS");
    when(row.getTransactionId()).thenReturn("tx");
    expectThrows(WxPayException.class, () -> PayOrderQuery.status(pay, "app", "merchant", "order-1", 1000, null));
    WxPayOrderQueryV3Result.Amount amount = mock(WxPayOrderQueryV3Result.Amount.class);
    when(row.getAmount()).thenReturn(amount);
    when(amount.getTotal()).thenReturn(1000);
    when(amount.getCurrency()).thenReturn("CNY");
    assertEquals(PayOrderQuery.status(pay, "app", "merchant", "order-1", 1000, "tx"), "SUCCESS");
    expectThrows(WxPayException.class, () -> PayOrderQuery.status(pay, "app", "merchant", "order-1", 999, "tx"));
    expectThrows(WxPayException.class, () -> PayOrderQuery.status(pay, "app", "merchant", "order-1", 1000, "other"));
    when(row.getTradeState()).thenReturn("UNKNOWN");
    expectThrows(WxPayException.class, () -> PayOrderQuery.status(pay, "app", "merchant", "order-1", 1000, null));
    verify(pay, never()).createOrderV3(any(TradeTypeEnum.class), any(WxPayUnifiedOrderV3Request.class));
    verify(pay, never()).refundV3(any(WxPayRefundV3Request.class));
  }

  @Test
  public void checkoutNotifyQueryAndRefund() throws Exception {
    WxPayService pay = mock(WxPayService.class);
    WxPayUnifiedOrderV3Result.JsapiResult params = mock(WxPayUnifiedOrderV3Result.JsapiResult.class);
    when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(params);
    assertSame(PayJsapi.create(pay, "order-1", 1000, "buyer", "https://example.org/notify"), params);
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.JSAPI), request.capture());
    assertEquals(request.getValue().getAmount().getTotal().intValue(), 1000);
    assertEquals(request.getValue().getPayer().getOpenid(), "buyer");

    WxPayNotifyV3Result notice = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
    when(notice.getResult().getAppid()).thenReturn("app");
    when(notice.getResult().getMchid()).thenReturn("merchant");
    when(notice.getResult().getOutTradeNo()).thenReturn("order-1");
    when(notice.getResult().getTradeState()).thenReturn("SUCCESS");
    when(notice.getResult().getTransactionId()).thenReturn("tx");
    when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
    when(notice.getResult().getAmount().getCurrency()).thenReturn("CNY");
    when(pay.parseOrderNotifyV3Result(eq("raw"), any(SignatureHeader.class))).thenReturn(notice);
    WxPayNotifyV3Result.DecryptNotifyResult n = PayNotify.parse(pay, "raw", "100", "nonce", "sig", "serial");
    PaymentFlow flow = new PaymentFlow();
    assertTrue(flow.credit(n.getAppid(), n.getMchid(), n.getOutTradeNo(), n.getTradeState(),
        n.getTransactionId(), n.getAmount().getTotal(), n.getAmount().getCurrency()));

    WxPayOrderQueryV3Result q = mock(WxPayOrderQueryV3Result.class, RETURNS_DEEP_STUBS);
    when(q.getAppid()).thenReturn("app");
    when(q.getMchid()).thenReturn("merchant");
    when(q.getOutTradeNo()).thenReturn("order-1");
    when(q.getTradeState()).thenReturn("SUCCESS");
    when(q.getTransactionId()).thenReturn("tx");
    when(q.getAmount().getTotal()).thenReturn(1000);
    when(q.getAmount().getCurrency()).thenReturn("CNY");
    when(pay.queryOrderV3(null, "order-1")).thenReturn(q);
    WxPayOrderQueryV3Result result = pay.queryOrderV3(null, "order-1");
    assertFalse(flow.credit(result.getAppid(), result.getMchid(), result.getOutTradeNo(), result.getTradeState(),
        result.getTransactionId(), result.getAmount().getTotal(), result.getAmount().getCurrency()));

    WxPayRefundV3Result accepted = mock(WxPayRefundV3Result.class);
    when(accepted.getStatus()).thenReturn("PROCESSING");
    when(pay.refundV3(any(WxPayRefundV3Request.class))).thenReturn(accepted);
    assertTrue(flow.reserveRefund("refund-1"));
    assertEquals(PayRefund.apply(pay, "order-1", "refund-1", 1000, 1000).getStatus(), "PROCESSING");
    assertFalse(flow.reserveRefund("refund-1"));
    expectThrows(IllegalStateException.class, () -> flow.reserveRefund("refund-2"));
    verify(pay, times(1)).refundV3(any(WxPayRefundV3Request.class));

    WxPayRefundQueryV3Result refund = mock(WxPayRefundQueryV3Result.class, RETURNS_DEEP_STUBS);
    when(refund.getOutRefundNo()).thenReturn("refund-1");
    when(refund.getOutTradeNo()).thenReturn("order-1");
    when(refund.getTransactionId()).thenReturn("tx");
    when(refund.getAmount().getTotal()).thenReturn(1000);
    when(refund.getAmount().getRefund()).thenReturn(1000);
    when(refund.getAmount().getCurrency()).thenReturn("CNY");
    when(refund.getStatus()).thenReturn("PROCESSING", "SUCCESS");
    when(pay.refundQueryV3("refund-1")).thenReturn(refund);
    assertFalse(flow.confirmRefund(pay.refundQueryV3("refund-1")));
    assertTrue(flow.confirmRefund(pay.refundQueryV3("refund-1")));
    assertFalse(flow.confirmRefund(pay.refundQueryV3("refund-1")));
  }

  @Test
  public void duplicateCredits() {
    PaymentFlow flow = new PaymentFlow();
    long credits = IntStream.range(0, 32).parallel()
        .filter(i -> flow.credit("app", "merchant", "order-1", "SUCCESS", "tx", 1000, "CNY"))
        .count();
    assertEquals(credits, 1L);
    expectThrows(IllegalStateException.class,
        () -> flow.credit("app", "merchant", "order-1", "SUCCESS", "other", 1000, "CNY"));
  }

  @Test
  public void rejectIncompleteAndMismatchedResults() throws Exception {
    WxPayService pay = mock(WxPayService.class);
    expectThrows(IllegalArgumentException.class, () -> PayNotify.parse(pay, "raw", "100", "n", "", "serial"));
    verifyNoInteractions(pay);
    PaymentFlow flow = new PaymentFlow();
    expectThrows(IllegalArgumentException.class,
        () -> flow.credit("app", "merchant", "order-1", "SUCCESS", "tx", 1, "CNY"));
    expectThrows(IllegalStateException.class, () -> flow.reserveRefund("refund-1"));
  }
}
