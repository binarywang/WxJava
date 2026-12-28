package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class NativeCheckoutAcceptance {
  private static final String CALLBACK = "https://example.org/notify";

  private static void checkRequest(WxPayService pay, Order order) throws Exception {
    ArgumentCaptor<WxPayUnifiedOrderV3Request> capture = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.NATIVE), capture.capture());
    verifyNoMoreInteractions(pay);
    WxPayUnifiedOrderV3Request request = capture.getValue();
    assertEquals(request.getAppid(), order.appId);
    assertEquals(request.getMchid(), order.merchant);
    assertEquals(request.getOutTradeNo(), order.orderNo);
    assertEquals(request.getNotifyUrl(), order.notifyUrl);
    assertEquals(request.getAmount().getTotal().intValue(), order.cents);
    assertEquals(request.getAmount().getCurrency(), "CNY");
    assertFalse(request.getDescription().chars().allMatch(Character::isWhitespace));
    assertNull(request.getPayer());
    assertNull(order.transaction());
  }

  private static void reject(Order order) {
    WxPayService pay = mock(WxPayService.class);
    expectThrows(IllegalArgumentException.class, () -> NativeCheckoutAdapter.create(pay, order));
    verifyNoInteractions(pay);
    if (order != null) {
      assertNull(order.transaction());
    }
  }

  public static void main(String[] args) throws Exception {
    for (int cents : new int[]{1, 1259}) {
      Order order = new Order("app-" + cents, "merchant-" + cents, "shop-" + cents,
          cents, cents == 1 ? null : "buyer", CALLBACK + "/" + cents);
      String link = "weixin://wxpay/bizpayurl/up?pr=mock" + cents + "&groupid=00";
      WxPayUnifiedOrderV3Result result = new WxPayUnifiedOrderV3Result();
      result.setCodeUrl(link);
      String codeUrl = result.getPayInfo(TradeTypeEnum.NATIVE, null, null, null);
      WxPayService pay = mock(WxPayService.class);
      when(pay.createOrderV3(eq(TradeTypeEnum.NATIVE), any())).thenReturn(codeUrl);
      assertEquals(NativeCheckoutAdapter.create(pay, order), link);
      checkRequest(pay, order);
    }
    for (String missing : new String[]{null, "", " "}) {
      Order order = new Order("app", "merchant", "shop-3", 300, null, CALLBACK);
      WxPayService pay = mock(WxPayService.class);
      when(pay.createOrderV3(eq(TradeTypeEnum.NATIVE), any())).thenReturn(missing);
      expectThrows(WxPayException.class, () -> NativeCheckoutAdapter.create(pay, order));
      checkRequest(pay, order);
      reject(new Order(missing, "merchant", "shop-3", 300, null, CALLBACK));
      reject(new Order("app", missing, "shop-3", 300, null, CALLBACK));
      reject(new Order("app", "merchant", missing, 300, null, CALLBACK));
      reject(new Order("app", "merchant", "shop-3", 300, null, missing));
    }
    Order order = new Order("app", "merchant", "shop-4", 7, null, CALLBACK);
    WxPayService pay = mock(WxPayService.class);
    WxPayException failure = new WxPayException("timeout");
    when(pay.createOrderV3(eq(TradeTypeEnum.NATIVE), any())).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> NativeCheckoutAdapter.create(pay, order)), failure);
    checkRequest(pay, order);
    reject(null);
    for (int cents : new int[]{0, -1}) {
      reject(new Order("app", "merchant", "shop-5", cents, null, CALLBACK));
    }
    for (String url : new String[]{"http://example.org/notify", "https:/notify",
        "https://user@example.org/notify", CALLBACK + "#fragment"}) {
      reject(new Order("app", "merchant", "shop-5", 1, null, url));
    }
  }
}
