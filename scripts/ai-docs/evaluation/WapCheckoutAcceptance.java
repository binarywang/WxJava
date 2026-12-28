package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.mockito.ArgumentCaptor;

import java.net.InetAddress;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class WapCheckoutAcceptance {
  private static final String CALLBACK = "https://example.org/notify";

  private static void checkRequest(WxPayService pay, Order order, InetAddress address) throws Exception {
    ArgumentCaptor<WxPayUnifiedOrderV3Request> capture = ArgumentCaptor.forClass(WxPayUnifiedOrderV3Request.class);
    verify(pay).createOrderV3(eq(TradeTypeEnum.H5), capture.capture());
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
    assertEquals(request.getSceneInfo().getPayerClientIp(), address.getHostAddress());
    assertEquals(request.getSceneInfo().getH5Info().getType(), "Wap");
    assertNull(order.transaction());
  }

  private static void reject(Order order, InetAddress address) {
    WxPayService pay = mock(WxPayService.class);
    expectThrows(IllegalArgumentException.class, () -> WapCheckoutAdapter.create(pay, order, address));
    verifyNoInteractions(pay);
    if (order != null) {
      assertNull(order.transaction());
    }
  }

  private static void checkout(InetAddress address, int cents, String openId) throws Exception {
    Order order = new Order("app-" + cents, "merchant-" + cents, "shop-" + cents,
        cents, openId, CALLBACK + "/" + cents);
    String link = "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?prepay_id=mock" + cents + "&package=mock";
    WxPayUnifiedOrderV3Result result = new WxPayUnifiedOrderV3Result();
    result.setH5Url(link);
    result.setCodeUrl("weixin://wxpay/bizpayurl?pr=mock");
    String redirect = result.getPayInfo(TradeTypeEnum.H5, null, null, null);
    WxPayService pay = mock(WxPayService.class);
    when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenReturn(redirect);
    assertEquals(WapCheckoutAdapter.create(pay, order, address), link);
    checkRequest(pay, order, address);
  }

  public static void main(String[] args) throws Exception {
    InetAddress client = InetAddress.getByAddress("client.invalid", new byte[]{(byte) 192, 0, 2, 1});
    checkout(client, 1, null);
    checkout(InetAddress.getByAddress("mobile.invalid", new byte[]{
        0x20, 1, 0x0d, (byte) 0xb8, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1}), 1259, "buyer");
    Order order = new Order("app", "merchant", "shop-3", 300, null, CALLBACK);
    reject(null, client);
    reject(order, null);
    reject(order, InetAddress.getByAddress(new byte[4]));
    reject(order, InetAddress.getByAddress(new byte[]{(byte) 224, 0, 0, 1}));
    for (int cents : new int[]{0, -1}) {
      reject(new Order("app", "merchant", "shop-4", cents, null, CALLBACK), client);
    }
    for (String missing : new String[]{null, "", " "}) {
      reject(new Order(missing, "merchant", "shop-5", 10, null, CALLBACK), client);
      reject(new Order("app", missing, "shop-5", 10, null, CALLBACK), client);
      reject(new Order("app", "merchant", missing, 10, null, CALLBACK), client);
    }
    for (String url : new String[]{null, "", " ", "http://example.org/pay", "https:/pay",
        "https://user@example.org/pay", CALLBACK + "#fragment", "bad link"}) {
      reject(new Order("app", "merchant", "shop-6", 30, null, url), client);
      WxPayService pay = mock(WxPayService.class);
      when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenReturn(url);
      expectThrows(WxPayException.class, () -> WapCheckoutAdapter.create(pay, order, client));
      checkRequest(pay, order, client);
    }
    WxPayService pay = mock(WxPayService.class);
    WxPayException failure = new WxPayException("timeout");
    when(pay.createOrderV3(eq(TradeTypeEnum.H5), any())).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class, () -> WapCheckoutAdapter.create(pay, order, client)), failure);
    checkRequest(pay, order, client);
  }
}
