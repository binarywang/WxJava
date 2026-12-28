# 微信支付 V3 JSAPI 下单

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [WxPayService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/WxPayService.java)

适用于小程序和微信内打开的公众号网页，包括微信内的 H5 页面。微信外移动浏览器请看 [H5 支付](pay-h5.md)。

普通商户已绑定支付 AppID。核对支付授权目录，使用该 AppID 下登录用户的 OpenID。校验订单归属及待支付状态，从数据库读取唯一商户订单号和整数分金额，回调地址取服务端 HTTPS 配置。

如果用户已经下单，只需要查询支付状态，请直接使用[只读查单](pay-order-query.md)。

## 服务端调用

```java
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayJsapi {
  static WxPayUnifiedOrderV3Result.JsapiResult create(WxPayService pay, String orderNo,
      int cents, String openid, String notifyUrl) throws WxPayException {
    WxPayUnifiedOrderV3Request req = new WxPayUnifiedOrderV3Request();
    req.setOutTradeNo(orderNo);
    req.setDescription("商品订单");
    req.setNotifyUrl(notifyUrl);
    WxPayUnifiedOrderV3Request.Amount amount = new WxPayUnifiedOrderV3Request.Amount();
    amount.setTotal(cents);
    amount.setCurrency("CNY");
    req.setAmount(amount);
    WxPayUnifiedOrderV3Request.Payer payer = new WxPayUnifiedOrderV3Request.Payer();
    payer.setOpenid(openid);
    req.setPayer(payer);
    return pay.createOrderV3(TradeTypeEnum.JSAPI, req);
  }
}
```

仅返回调起支付所需字段。客户端成功提示不能触发发货。以[验签后的通知](pay-notify.md)或服务端 pay.queryOrderV3(null, orderNo) 核对后的结果更新订单。超时先查单，避免重复创建。

## 验收

捕获 Mock 请求，核对 JSAPI、付款人、金额和通知地址。篡改客户端价格不能影响金额。联调核对前端调起、通知和查单三者对应同一订单。
