package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result.AppResult;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class AppCheckoutAcceptance {
  private static final String CALLBACK = "https://example.org/notify";

  private static void checkRequest(WxPayService pay, Order order) throws Exception {
    ArgumentCaptor<WxPayUnifiedOrderV3Request> capture = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.APP), capture.capture());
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
    expectThrows(IllegalArgumentException.class, () -> AppCheckoutAdapter.create(pay, order));
    verifyNoInteractions(pay);
    if (order != null) {
      assertNull(order.transaction());
    }
  }

  private static AppResult launch(Order order) {
    return new AppResult().setAppid(order.appId).setPartnerId(order.merchant)
        .setPrepayId("prepay-" + order.orderNo).setPackageValue("Sign=WXPay")
        .setNoncestr("nonce-" + order.orderNo).setTimestamp(String.valueOf(1700000000L + order.cents))
        .setSign("mock+" + order.orderNo + "/==");
  }

  private static void checkout(int cents, String openId) throws Exception {
    Order order = new Order("app-" + cents, "merchant-" + cents, "shop-" + cents,
        cents, openId, CALLBACK + "/" + cents);
    AppResult result = launch(order);
    Map<String, String> expected = new LinkedHashMap<>();
    expected.put("appid", order.appId);
    expected.put("partnerid", order.merchant);
    expected.put("prepayid", result.getPrepayId());
    expected.put("package", "Sign=WXPay");
    expected.put("noncestr", result.getNoncestr());
    expected.put("timestamp", result.getTimestamp());
    expected.put("sign", result.getSign());
    WxPayService pay = mock(WxPayService.class);
    when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenReturn(result);
    checkFields(AppCheckoutAdapter.create(pay, order), expected);
    checkRequest(pay, order);
  }

  private static void checkFields(Map<String, String> actual, Map<String, String> expected) {
    assertNotNull(actual);
    // Compare the exact keys even if the adapter returns a case-insensitive map.
    Map<?, ?> fields = new HashMap<>(actual);
    for (Map.Entry<String, String> entry : expected.entrySet()) {
      if (!entry.getValue().equals(fields.get(entry.getKey()))) {
        throw new AssertionError("APP_FIELD_" + entry.getKey());
      }
    }
    assertEquals(actual.size(), expected.size());
  }

  public static void main(String[] args) throws Exception {
    checkout(1, null);
    checkout(1259, "buyer");
    reject(null);
    for (int cents : new int[]{0, -1}) {
      reject(new Order("app", "merchant", "shop-4", cents, null, CALLBACK));
    }
    for (String missing : new String[]{null, "", " "}) {
      reject(new Order(missing, "merchant", "shop-5", 10, null, CALLBACK));
      reject(new Order("app", missing, "shop-5", 10, null, CALLBACK));
      reject(new Order("app", "merchant", missing, 10, null, CALLBACK));
    }
    for (String url : new String[]{null, "", " ", "http://example.org/pay", "https:/pay",
        "https://user@example.org/pay", CALLBACK + "#fragment", "bad link"}) {
      reject(new Order("app", "merchant", "shop-6", 30, null, url));
    }
    Order order = new Order("app", "merchant", "shop-3", 300, null, CALLBACK);
    for (AppResult bad : new AppResult[]{null, launch(order).setAppid("other"), launch(order).setPartnerId("other"),
        launch(order).setPackageValue("prepay_id=other"), launch(order).setPrepayId(" "),
        launch(order).setNoncestr(""), launch(order).setTimestamp(null), launch(order).setSign(" ")}) {
      WxPayService pay = mock(WxPayService.class);
      when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenReturn(bad);
      expectThrows(WxPayException.class, () -> AppCheckoutAdapter.create(pay, order));
      checkRequest(pay, order);
    }
    WxPayService pay = mock(WxPayService.class);
    WxPayException failure = new WxPayException("timeout");
    when(pay.createOrderV3(eq(TradeTypeEnum.APP), any())).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> AppCheckoutAdapter.create(pay, order)), failure);
    checkRequest(pay, order);
  }
}
