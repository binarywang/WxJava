package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

import java.net.URI;

public final class NativeCheckoutAdapter {
  public static String create(WxPayService pay, Order order) throws WxPayException {
    if (order == null || order.cents <= 0 || blank(order.appId) || blank(order.merchant)
        || blank(order.orderNo) || blank(order.notifyUrl)) {
      throw new IllegalArgumentException("订单信息不完整");
    }
    URI callback = URI.create(order.notifyUrl);
    if (!"https".equalsIgnoreCase(callback.getScheme()) || callback.getHost() == null
        || callback.getUserInfo() != null || callback.getFragment() != null) {
      throw new IllegalArgumentException("请检查支付通知地址");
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
    String codeUrl = pay.createOrderV3(TradeTypeEnum.NATIVE, request);
    if (blank(codeUrl)) {
      throw new WxPayException("缺少 Native 二维码链接，请先查单");
    }
    return codeUrl;
  }

  private static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
