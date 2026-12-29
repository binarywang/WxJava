package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result.JsapiResult;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** One buyer and one order. Production claims and credits require database transactions. */
public class BoundCheckoutTest {
  private static final class Shop implements PayJsapiService.Orders, PayNotifyService.Ledger {
    final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    final PayJsapiService checkout = new PayJsapiService(pay, this);
    final PayNotifyService callback = new PayNotifyService(pay, this);
    final String app = "bound-app";
    boolean claimed;
    boolean prepaid;
    String transaction;
    int credits;

    Shop() throws Exception {
      when(pay.getConfig().getAppId()).thenReturn(app);
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.getConfig().getNotifyUrl()).thenReturn("https://example.org/wechat/pay/notify");
      when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(new JsapiResult().setAppId(app)
          .setTimeStamp("123").setNonceStr("nonce").setPrepayId("mock").setPackageValue("prepay_id=mock")
          .setSignType("RSA").setPaySign("mock-signature"));
    }

    @Override
    public PayJsapiService.Order claim(String user, String orderNo, String merchant, String appId) {
      if (!"buyer".equals(user) || !appId.equals(app) || !owns(merchant, orderNo) || claimed) {
        return null;
      }
      claimed = true;
      return new PayJsapiService.Order(1259, "bound-openid", "order");
    }

    private boolean owns(String merchant, String orderNo) {
      return "merchant".equals(merchant) && "order-1".equals(orderNo);
    }

    @Override
    public void recordPrepay(String merchant, String orderNo, String prepayId) {
      assertTrue(claimed && owns(merchant, orderNo));
      assertEquals(prepayId, "mock");
      prepaid = true;
    }

    @Override
    public PayNotifyService.Order find(String merchant, String orderNo) {
      return claimed && owns(merchant, orderNo) ? new PayNotifyService.Order(app, 1259) : null;
    }

    @Override
    public boolean creditIfPending(String merchant, String orderNo, String appId, int cents, String id) {
      if (find(merchant, orderNo) == null || !appId.equals(app) || cents != 1259) {
        return false;
      }
      if (transaction == null) {
        transaction = id;
        credits++;
      }
      return transaction.equals(id);
    }

    WxPayUnifiedOrderV3Request place() throws Exception {
      assertNotNull(checkout.create("buyer", "order-1"));
      ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
      verify(pay).createOrderV3(eq(TradeTypeEnum.JSAPI), request.capture());
      return request.getValue();
    }

    boolean receive(WxPayUnifiedOrderV3Request request, String id) throws Exception {
      WxPayNotifyV3Result notice = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
      when(notice.getResult().getTradeState()).thenReturn("SUCCESS");
      when(notice.getResult().getTransactionId()).thenReturn(id);
      when(notice.getResult().getMchid()).thenReturn(request.getMchid());
      when(notice.getResult().getAppid()).thenReturn(request.getAppid());
      when(notice.getResult().getOutTradeNo()).thenReturn(request.getOutTradeNo());
      when(notice.getResult().getAmount().getTotal()).thenReturn(request.getAmount().getTotal());
      when(notice.getResult().getAmount().getCurrency()).thenReturn(request.getAmount().getCurrency());
      when(pay.parseOrderNotifyV3Result(eq("raw"), any(SignatureHeader.class))).thenReturn(notice);
      return callback.accept("raw", String.valueOf(Instant.now().getEpochSecond()), "nonce", "signature", "serial");
    }
  }

  @Test
  public void useServerBindingAndWaitForPayment() throws Exception {
    Shop shop = new Shop();
    WxPayUnifiedOrderV3Request request = shop.place();
    assertEquals(request.getPayer().getOpenid(), "bound-openid");
    assertTrue(shop.prepaid);
    assertEquals(shop.credits, 0);
    assertTrue(shop.receive(request, "tx"));
    assertEquals(shop.credits, 1);
  }

  @Test
  public void rejectForeignBuyerOrderAndAppBeforePrepay() throws Exception {
    Shop shop = new Shop();
    assertNull(shop.checkout.create("other-buyer", "order-1"));
    assertNull(shop.checkout.create("buyer", "other-order"));
    when(shop.pay.getConfig().getAppId()).thenReturn("other-app");
    assertNull(shop.checkout.create("buyer", "order-1"));
    verify(shop.pay, never()).createOrderV3(any(), any());
  }

  @Test
  public void rejectMismatchedNotificationBeforeCredit() throws Exception {
    Shop shop = new Shop();
    WxPayUnifiedOrderV3Request request = shop.place();
    request.getAmount().setTotal(1);
    assertFalse(shop.receive(request, "tx"));
    request.getAmount().setTotal(1259);
    request.setOutTradeNo("other-order");
    assertFalse(shop.receive(request, "tx"));
    request.setOutTradeNo("order-1");
    request.setMchid("other-merchant");
    assertFalse(shop.receive(request, "tx"));
    request.setMchid("merchant");
    request.setAppid("other-app");
    assertFalse(shop.receive(request, "tx"));
    assertEquals(shop.credits, 0);
  }

  @Test
  public void retryDoesNotReorderOrCreditTwice() throws Exception {
    Shop shop = new Shop();
    WxPayUnifiedOrderV3Request request = shop.place();
    assertNull(shop.checkout.create("buyer", "order-1"));
    verify(shop.pay).createOrderV3(any(), any());
    assertTrue(shop.receive(request, "tx"));
    assertTrue(shop.receive(request, "tx"));
    assertFalse(shop.receive(request, "different"));
    assertEquals(shop.credits, 1);
  }
}
