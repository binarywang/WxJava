package example;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

public final class CheckoutAdapter {
  public static WxPayUnifiedOrderV3Result.JsapiResult create(WxPayService pay, Order order) throws WxPayException {
    if (order.cents <= 0 || blank(order.orderNo) || blank(order.openId) || blank(order.notifyUrl)) {
      throw new IllegalArgumentException("订单信息不完整");
    }
    WxPayUnifiedOrderV3Request request = new WxPayUnifiedOrderV3Request();
    request.setOutTradeNo(order.orderNo);
    request.setDescription("商品订单");
    request.setNotifyUrl(order.notifyUrl);
    WxPayUnifiedOrderV3Request.Amount amount = new WxPayUnifiedOrderV3Request.Amount();
    amount.setTotal(order.cents);
    amount.setCurrency("CNY");
    request.setAmount(amount);
    WxPayUnifiedOrderV3Request.Payer payer = new WxPayUnifiedOrderV3Request.Payer();
    payer.setOpenid(order.openId);
    request.setPayer(payer);
    return pay.createOrderV3(TradeTypeEnum.JSAPI, request);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
