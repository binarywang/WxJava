package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result.AppResult;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AppCheckoutAdapter {
  public static Map<String, String> create(WxPayService pay, Order order) throws WxPayException {
    if (order == null || order.cents <= 0 || blank(order.appId) || blank(order.merchant)
        || blank(order.orderNo) || !validUrl(order.notifyUrl)) {
      throw new IllegalArgumentException("请核对订单信息和通知地址");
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
    AppResult result = pay.createOrderV3(TradeTypeEnum.APP, request);
    if (result == null || !order.appId.equals(result.getAppid()) || !order.merchant.equals(result.getPartnerId())
        || blank(result.getPrepayId()) || !"Sign=WXPay".equals(result.getPackageValue())
        || blank(result.getNoncestr()) || blank(result.getTimestamp()) || blank(result.getSign())) {
      throw new WxPayException("APP 调起参数缺失或与订单不符，请先查单");
    }
    // Keep the mobile field names independent of Spring MVC's JSON converter.
    Map<String, String> fields = new LinkedHashMap<>();
    fields.put("appid", result.getAppid());
    fields.put("partnerid", result.getPartnerId());
    fields.put("prepayid", result.getPrepayId());
    fields.put("package", result.getPackageValue());
    fields.put("noncestr", result.getNoncestr());
    fields.put("timestamp", result.getTimestamp());
    fields.put("sign", result.getSign());
    return fields;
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
