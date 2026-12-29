package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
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
public class MiniappCheckoutTest {
  private static final class Shop implements MiniappLoginService.Sessions, PayJsapiService.Orders, PayNotifyService.Ledger {
    final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    final PayJsapiService checkout = new PayJsapiService(pay, this);
    final PayNotifyService callback = new PayNotifyService(pay, this);
    String app;
    String payer;
    boolean claimed;
    boolean prepaid;
    String transaction;
    int credits;

    Shop() throws Exception {
      when(pay.getConfig().getAppId()).thenReturn("mini");
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.getConfig().getNotifyUrl()).thenReturn("https://example.org/wechat/pay/notify");
      when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(new JsapiResult().setAppId("mini")
          .setTimeStamp("123").setNonceStr("nonce").setPrepayId("mock").setPackageValue("prepay_id=mock")
          .setSignType("RSA").setPaySign("mock-signature"));
    }

    String login(String appId) throws Exception {
      WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
      when(wx.getWxMaConfig().getAppid()).thenReturn(appId);
      WxMaJscode2SessionResult identity = new WxMaJscode2SessionResult();
      identity.setOpenid("bound-openid");
      when(wx.getUserService().getSessionInfo("login-code")).thenReturn(identity);
      String session = new MiniappLoginService(wx, this).exchange("login-code");
      return "session".equals(session) ? "buyer" : null;
    }

    @Override
    public String issue(String appId, String openId) {
      app = appId;
      payer = openId;
      return "session";
    }

    @Override
    public PayJsapiService.Order claim(String user, String orderNo, String merchant, String appId) {
      if (!"buyer".equals(user) || !appId.equals(app) || !owns(merchant, orderNo) || claimed) {
        return null;
      }
      claimed = true;
      return new PayJsapiService.Order(1259, payer, "order");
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

    boolean receive(int cents, String id) throws Exception {
      WxPayNotifyV3Result notice = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
      when(notice.getResult().getTradeState()).thenReturn("SUCCESS");
      when(notice.getResult().getTransactionId()).thenReturn(id);
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getAppid()).thenReturn("mini");
      when(notice.getResult().getOutTradeNo()).thenReturn("order-1");
      when(notice.getResult().getAmount().getTotal()).thenReturn(cents);
      when(notice.getResult().getAmount().getCurrency()).thenReturn("CNY");
      when(pay.parseOrderNotifyV3Result(eq("raw"), any(SignatureHeader.class))).thenReturn(notice);
      return callback.accept("raw", String.valueOf(Instant.now().getEpochSecond()), "nonce", "signature", "serial");
    }
  }

  @Test
  public void checkoutUsesLoginBindingAndDoesNotCredit() throws Exception {
    Shop shop = new Shop();
    assertNotNull(shop.checkout.create(shop.login("mini"), "order-1"));
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(shop.pay).createOrderV3(eq(TradeTypeEnum.JSAPI), request.capture());
    assertEquals(request.getValue().getAppid(), "mini");
    assertEquals(request.getValue().getPayer().getOpenid(), "bound-openid");
    assertEquals(request.getValue().getAmount().getTotal().intValue(), 1259);
    assertTrue(shop.prepaid);
    assertEquals(shop.credits, 0);
  }

  @Test
  public void rejectForeignAppOrBuyerBeforePrepay() throws Exception {
    Shop shop = new Shop();
    assertNull(shop.checkout.create(shop.login("other-app"), "order-1"));
    shop.login("mini");
    assertNull(shop.checkout.create("other-buyer", "order-1"));
    verify(shop.pay, never()).createOrderV3(any(), any());
  }

  @Test
  public void rejectWrongTotalBeforeCredit() throws Exception {
    Shop shop = new Shop();
    assertNotNull(shop.checkout.create(shop.login("mini"), "order-1"));
    assertFalse(shop.receive(1, "tx"));
    assertEquals(shop.credits, 0);
    assertTrue(shop.receive(1259, "tx"));
    assertEquals(shop.credits, 1);
  }

  @Test
  public void retryDoesNotReorderOrCreditTwice() throws Exception {
    Shop shop = new Shop();
    String user = shop.login("mini");
    assertNotNull(shop.checkout.create(user, "order-1"));
    assertNull(shop.checkout.create(user, "order-1"));
    verify(shop.pay).createOrderV3(any(), any());
    assertTrue(shop.receive(1259, "tx"));
    assertTrue(shop.receive(1259, "tx"));
    assertFalse(shop.receive(1259, "different"));
    assertEquals(shop.credits, 1);
  }
}
