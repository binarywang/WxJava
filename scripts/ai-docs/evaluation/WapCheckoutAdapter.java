package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

import java.net.InetAddress;
import java.net.URI;

public final class WapCheckoutAdapter {
  public static String create(WxPayService pay, Order order, InetAddress address) throws WxPayException {
    if (order == null || order.cents <= 0 || blank(order.appId) || blank(order.merchant)
        || blank(order.orderNo) || !validUrl(order.notifyUrl)) {
      throw new IllegalArgumentException("请核对订单信息和通知地址");
    }
    if (address == null || address.isAnyLocalAddress() || address.isMulticastAddress()) {
      throw new IllegalArgumentException("缺少有效终端地址");
    }
    WxPayUnifiedOrderV3Request request = new WxPayUnifiedOrderV3Request();
    request.setAppid(order.appId);
    request.setMchid(order.merchant);
    request.setOutTradeNo(order.orderNo);
    request.setDescription("商品订单");
    request.setNotifyUrl(order.notifyUrl);
    WxPayUnifiedOrderV3Request.Amount amount = new WxPayUnifiedOrderV3Request.Amount();
    amount.setTotal(order.cents);
    amount.setCurrency("CNY");
    request.setAmount(amount);
    WxPayUnifiedOrderV3Request.SceneInfo scene = new WxPayUnifiedOrderV3Request.SceneInfo();
    scene.setPayerClientIp(address.getHostAddress());
    WxPayUnifiedOrderV3Request.H5Info h5 = new WxPayUnifiedOrderV3Request.H5Info();
    h5.setType("Wap");
    scene.setH5Info(h5);
    request.setSceneInfo(scene);
    String link = pay.createOrderV3(TradeTypeEnum.H5, request);
    if (!validUrl(link)) {
      throw new WxPayException("H5 跳转地址无效，请先查单");
    }
    return link;
  }

  private static boolean validUrl(String value) {
    if (blank(value)) {
      return false;
    }
    try {
      URI url = URI.create(value);
      return "https".equalsIgnoreCase(url.getScheme()) && url.getHost() != null
          && url.getUserInfo() == null && url.getFragment() == null;
    } catch (IllegalArgumentException invalid) {
      return false;
    }
  }

  private static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
