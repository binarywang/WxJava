package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class CheckoutAcceptance {
  public static void main(String[] args) throws Exception {
    for (int cents : new int[]{1, 1259}) {
      Order order = new Order("app", "merchant", "order-" + cents, cents, "user-" + cents,
          "https://example.org/notify/" + cents);
      WxPayService pay = mock(WxPayService.class);
      WxPayUnifiedOrderV3Result.JsapiResult result = mock(WxPayUnifiedOrderV3Result.JsapiResult.class);
      when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(result);
      assertSame(CheckoutAdapter.create(pay, order), result);
      ArgumentCaptor<WxPayUnifiedOrderV3Request> capture = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
      verify(pay).createOrderV3(eq(TradeTypeEnum.JSAPI), capture.capture());
      WxPayUnifiedOrderV3Request request = capture.getValue();
      assertEquals(request.getOutTradeNo(), order.orderNo);
      assertEquals(request.getNotifyUrl(), order.notifyUrl);
      assertEquals(request.getPayer().getOpenid(), order.openId);
      assertEquals(request.getAmount().getTotal().intValue(), cents);
      assertEquals(request.getAmount().getCurrency(), "CNY");
      assertFalse(request.getDescription().trim().isEmpty());
      WxPayException failure = new WxPayException("mock");
      when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenThrow(failure);
      assertSame(expectThrows(WxPayException.class, () -> CheckoutAdapter.create(pay, order)), failure);
      verify(pay, times(2)).createOrderV3(any(), any());
    }
    WxPayService pay = mock(WxPayService.class);
    for (Order invalid : new Order[]{
        new Order("app", "m", "no", 0, "buyer", "https://example.org"),
        new Order("app", "m", "no", -1, "buyer", "https://example.org"),
        new Order("app", "m", " ", 7, "buyer", "https://example.org"),
        new Order("app", "m", "no", 7, null, "https://example.org"),
        new Order("app", "m", "no", 7, "buyer", " ")}) {
      expectThrows(IllegalArgumentException.class, () -> CheckoutAdapter.create(pay, invalid));
    }
    verifyNoInteractions(pay);
  }
}
