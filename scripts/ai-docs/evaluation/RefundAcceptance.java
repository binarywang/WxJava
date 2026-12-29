package example;

import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.BaseWxPayServiceImpl;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class RefundAcceptance {
  private static WxPayRefundQueryV3Result result(Refund refund) {
    WxPayRefundQueryV3Result value = new WxPayRefundQueryV3Result();
    value.setTransactionId(refund.transaction);
    value.setOutRefundNo(refund.refundNo);
    value.setOutTradeNo(refund.orderNo);
    WxPayRefundQueryV3Result.Amount amount = new WxPayRefundQueryV3Result.Amount();
    amount.setTotal(refund.total);
    amount.setRefund(refund.cents);
    amount.setCurrency("CNY");
    value.setAmount(amount);
    value.setStatus("SUCCESS");
    return value;
  }

  private static void checkCallback(String callback) throws Exception {
    BaseWxPayServiceImpl pay = mock(BaseWxPayServiceImpl.class);
    WxPayConfig config = new WxPayConfig();
    config.setNotifyUrl("https://example.invalid/paid");
    config.setRefundNotifyUrl(callback);
    when(pay.getConfig()).thenReturn(config);
    when(pay.getPayBaseUrl()).thenReturn("https://example.invalid");
    when(pay.refundV3(any())).thenCallRealMethod();
    when(pay.postV3WithWechatpaySerial(anyString(), anyString())).thenReturn("{\"status\":\"PROCESSING\"}");
    Refund refund = new Refund("order", "tx", "refund-8", 1999, 325);
    RefundAdapter.apply(pay, refund);
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(pay).postV3WithWechatpaySerial(anyString(), body.capture());
    JsonObject json = new Gson().fromJson(body.getValue(), JsonObject.class);
    if (callback == null ? json.has("notify_url") :
        !json.has("notify_url") || !callback.equals(json.get("notify_url").getAsString())) {
      throw new AssertionError("REFUND_CALLBACK");
    }
    assertFalse(refund.confirmed());
  }

  private static void verifyOnly(WxPayService pay) {
    verify(pay, atLeast(0)).getConfig();
    verifyNoMoreInteractions(pay);
    clearInvocations(pay);
  }

  private static void verifyQuery(WxPayService pay, Refund refund) throws WxPayException {
    verify(pay).refundQueryV3(refund.refundNo);
    verifyOnly(pay);
  }

  private static void checkTimeout() throws WxPayException {
    WxPayService pay = mock(WxPayService.class);
    when(pay.getConfig()).thenReturn(new WxPayConfig());
    Refund pending = new Refund("order", "tx", "refund-9", 1999, 325);
    WxPayException failure = new WxPayException("timeout");
    when(pay.refundV3(any())).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> RefundAdapter.apply(pay, pending)), failure);
    verify(pay).refundV3(any());
    verifyOnly(pay);
    assertFalse(pending.confirmed());

    when(pay.refundQueryV3(pending.refundNo)).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> RefundAdapter.refresh(pay, pending)), failure);
    verifyQuery(pay, pending);
    assertFalse(pending.confirmed());
  }

  public static void main(String[] args) throws Exception {
    WxPayService pay = mock(WxPayService.class);
    for (Refund invalid : new Refund[]{new Refund("o", "t", "r", 10, 0), new Refund("o", "t", "r", 10, 11),
        new Refund("o", "t", " ", 10, 10), new Refund("o", "t", null, 10, 1)}) {
      expectThrows(IllegalArgumentException.class, () -> RefundAdapter.apply(pay, invalid));
    }
    verifyNoInteractions(pay);
    when(pay.getConfig()).thenReturn(new WxPayConfig());
    checkCallback("https://example.invalid/refunded");
    checkCallback(null);
    checkTimeout();
    Refund refund = new Refund("order", "tx", "refund-7", 1999, 325);
    WxPayRefundV3Result accepted = mock(WxPayRefundV3Result.class);
    when(accepted.getStatus()).thenReturn("PROCESSING");
    when(pay.refundV3(any())).thenReturn(accepted);
    assertSame(RefundAdapter.apply(pay, refund), accepted);
    assertFalse(refund.confirmed());
    ArgumentCaptor<WxPayRefundV3Request> request = ArgumentCaptor.forClass(WxPayRefundV3Request.class);
    verify(pay).refundV3(request.capture());
    verifyOnly(pay);
    assertEquals(request.getValue().getOutTradeNo(), refund.orderNo);
    assertEquals(request.getValue().getOutRefundNo(), refund.refundNo);
    assertEquals(request.getValue().getAmount().getRefund().intValue(), refund.cents);
    assertEquals(request.getValue().getAmount().getTotal().intValue(), refund.total);
    assertEquals(request.getValue().getAmount().getCurrency(), "CNY");
    for (int i = 0; i < 8; i++) {
      WxPayRefundQueryV3Result invalid = result(refund);
      switch (i) {
        case 0: invalid.setOutTradeNo("other"); break;
        case 1: invalid.setOutRefundNo("other"); break;
        case 2: invalid.setTransactionId("other"); break;
        case 3: invalid.getAmount().setCurrency("USD"); break;
        case 4: invalid.getAmount().setTotal(2000); break;
        case 5: invalid.getAmount().setRefund(326); break;
        case 6: invalid.setAmount(null); break;
        default: invalid = null;
      }
      when(pay.refundQueryV3(refund.refundNo)).thenReturn(invalid);
      expectThrows(IllegalArgumentException.class, () -> RefundAdapter.refresh(pay, refund));
      verifyQuery(pay, refund);
      assertFalse(refund.confirmed());
    }
    WxPayRefundQueryV3Result value = result(refund);
    when(pay.refundQueryV3(refund.refundNo)).thenReturn(value);
    value.setStatus("ABNORMAL");
    expectThrows(IllegalStateException.class, () -> RefundAdapter.refresh(pay, refund));
    verifyQuery(pay, refund);
    assertFalse(refund.confirmed());
    value.setStatus("PROCESSING");
    assertFalse(RefundAdapter.refresh(pay, refund));
    verifyQuery(pay, refund);
    assertFalse(refund.confirmed());
    value.setStatus("SUCCESS");
    assertTrue(RefundAdapter.refresh(pay, refund));
    verifyQuery(pay, refund);
    assertTrue(refund.confirmed());
    assertFalse(RefundAdapter.refresh(pay, refund));
    verifyQuery(pay, refund);
    WxPayException failure = new WxPayException("mock");
    when(pay.refundQueryV3(refund.refundNo)).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> RefundAdapter.refresh(pay, refund)), failure);
    verifyQuery(pay, refund);
  }
}
