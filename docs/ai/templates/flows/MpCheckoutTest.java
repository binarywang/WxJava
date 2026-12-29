package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result.JsapiResult;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.service.WxPayService;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.mp.api.WxMpService;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** One browser login and one server-owned order. Use shared, atomic session storage in production. */
public class MpCheckoutTest {
  private static final class Shop implements MpOauthService.Sessions {
    final WxMpService mp = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    final PayJsapiService.Orders orders = mock(PayJsapiService.Orders.class);
    final PayNotifyService.Ledger ledger = mock(PayNotifyService.Ledger.class);
    final MpOauthService oauth = new MpOauthService(mp, this);
    final PayJsapiService checkout = new PayJsapiService(pay, orders);
    String state;
    String pendingBrowser;
    String pendingApp;
    String signedSession;

    Shop() throws Exception {
      when(mp.getWxMpConfigStorage().getAppId()).thenReturn("mp");
      when(mp.getOAuth2Service().buildAuthorizationUrl(eq(callback("mp").toASCIIString()), eq("snsapi_base"), anyString()))
          .thenReturn("https://example.org/authorize");
      WxOAuth2AccessToken token = new WxOAuth2AccessToken();
      token.setOpenId("buyer-open");
      when(mp.getOAuth2Service().getAccessToken("ticket")).thenReturn(token);
      when(pay.getConfig().getAppId()).thenReturn("mp");
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.getConfig().getNotifyUrl()).thenReturn("https://example.org/wechat/pay/notify");
      when(pay.createOrderV3(eq(TradeTypeEnum.JSAPI), any())).thenReturn(new JsapiResult().setAppId("mp")
          .setTimeStamp("123").setNonceStr("nonce").setPrepayId("mock").setPackageValue("prepay_id=mock")
          .setSignType("RSA").setPaySign("mock-signature"));
      oauth.start("browser");
    }

    @Override
    public URI callback(String appId) {
      return URI.create("https://example.org/wechat/mp/callback");
    }

    @Override
    public void save(String appId, String browser, String value, int seconds) {
      assertEquals(seconds, 300);
      pendingApp = appId;
      pendingBrowser = browser;
      state = value;
    }

    @Override
    public boolean consumeState(String appId, String browser, String value) {
      if (!value.equals(state) || !browser.equals(pendingBrowser) || !appId.equals(pendingApp)) {
        return false;
      }
      state = null;
      return true;
    }

    @Override
    public boolean signIn(String browser, String appId, String openId) {
      if (state != null || !browser.equals(pendingBrowser) || !appId.equals(pendingApp) || !"buyer-open".equals(openId)) {
        return false;
      }
      signedSession = "rotated";
      when(orders.claim("buyer", "order", "merchant", appId))
          .thenReturn(new PayJsapiService.Order(1259, openId, "order")).thenReturn(null);
      return true;
    }

    Map<String, String> order(String session) throws Exception {
      return checkout.create(session.equals(signedSession) ? "buyer" : null, "order");
    }

    boolean receive(String appId) throws Exception {
      WxPayNotifyV3Result notice = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
      when(notice.getResult().getTradeState()).thenReturn("SUCCESS");
      when(notice.getResult().getTransactionId()).thenReturn("tx");
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getAppid()).thenReturn(appId);
      when(notice.getResult().getOutTradeNo()).thenReturn("order");
      when(notice.getResult().getAmount().getTotal()).thenReturn(1259);
      when(notice.getResult().getAmount().getCurrency()).thenReturn("CNY");
      when(pay.parseOrderNotifyV3Result(eq("raw"), any(SignatureHeader.class))).thenReturn(notice);
      return new PayNotifyService(pay, ledger).accept("raw", String.valueOf(Instant.now().getEpochSecond()),
          "nonce", "signature", "serial");
    }
  }

  @Test
  public void bindPayerOnlyAfterBrowserSessionRotation() throws Exception {
    Shop shop = new Shop();
    assertTrue(shop.oauth.complete("browser", shop.state, "ticket"));
    assertNull(shop.order("browser"));
    assertNotNull(shop.order("rotated"));
    ArgumentCaptor<WxPayUnifiedOrderV3Request> request = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(shop.pay).createOrderV3(eq(TradeTypeEnum.JSAPI), request.capture());
    assertEquals(request.getValue().getPayer().getOpenid(), "buyer-open");
    assertEquals(request.getValue().getAppid(), "mp");
    verify(shop.orders).recordPrepay("merchant", "order", "mock");
    verifyNoInteractions(shop.ledger);
  }

  @Test
  public void wrongBrowserAndReplayCannotExchangeCode() throws Exception {
    Shop shop = new Shop();
    String state = shop.state;
    assertFalse(shop.oauth.complete("other", state, "ticket"));
    assertNull(shop.order("rotated"));
    verify(shop.mp.getOAuth2Service(), never()).getAccessToken(anyString());
    assertTrue(shop.oauth.complete("browser", state, "ticket"));
    assertFalse(shop.oauth.complete("browser", state, "ticket"));
    verify(shop.mp.getOAuth2Service()).getAccessToken("ticket");
    verify(shop.pay, never()).createOrderV3(any(), any());
  }

  @Test
  public void accountSwitchCannotReuseStateOrPayer() throws Exception {
    Shop shop = new Shop();
    when(shop.mp.getWxMpConfigStorage().getAppId()).thenReturn("other");
    assertFalse(shop.oauth.complete("browser", shop.state, "ticket"));
    verify(shop.mp.getOAuth2Service(), never()).getAccessToken(anyString());
    when(shop.mp.getWxMpConfigStorage().getAppId()).thenReturn("mp");
    assertTrue(shop.oauth.complete("browser", shop.state, "ticket"));
    when(shop.pay.getConfig().getAppId()).thenReturn("other");
    assertNull(shop.order("rotated"));
    verify(shop.pay, never()).createOrderV3(any(), any());
  }

  @Test
  public void creditOnlyAfterMatchingNotification() throws Exception {
    Shop shop = new Shop();
    assertTrue(shop.oauth.complete("browser", shop.state, "ticket"));
    assertNotNull(shop.order("rotated"));
    assertFalse(shop.receive("other"));
    verifyNoInteractions(shop.ledger);
    when(shop.ledger.find("merchant", "order")).thenReturn(new PayNotifyService.Order("mp", 1259));
    when(shop.ledger.creditIfPending("merchant", "order", "mp", 1259, "tx")).thenReturn(true);
    assertTrue(shop.receive("mp"));
    verify(shop.ledger).creditIfPending("merchant", "order", "mp", 1259, "tx");
  }
}
