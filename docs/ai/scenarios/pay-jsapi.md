# 微信支付 V3 JSAPI 下单

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [WxPayService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/WxPayService.java)

适用于小程序和微信内打开的公众号网页，包括微信内的 H5 页面。微信外移动浏览器请看 [H5 支付](pay-h5.md)。

普通商户已绑定支付 AppID。核对支付授权目录，使用该 AppID 下登录用户的 OpenID。校验订单归属及待支付状态，从数据库读取唯一商户订单号和整数分金额，回调地址取服务端 HTTPS 配置。

如果用户已经下单，只需要查询支付状态，请直接使用[只读查单](pay-order-query.md)。

## 服务端调用

下方示例用于普通订单。需要分账时使用[分账订单模板](../templates/README.md#分账订单)，由服务端决定下单标记，后续分账另行处理。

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

## 调起支付的 HTTP 响应

上面的服务端方法返回 SDK 对象。[接入模板](../templates/pay-jsapi/PayJsapiService.java)在锁单和下单时使用同一组 AppID 和商户号，检查结果后显式映射六个字符串字段。不要直接将 `JsapiResult` 交给默认 JSON 转换器，避免输出 `packageValue` 或多余的 `prepayId`。

| 响应键 | SDK 取值 | 检查 |
|---|---|---|
| `appId` | `getAppId()` | 与支付应用一致 |
| `timeStamp` | `getTimeStamp()` | 保留秒级时间戳字符串 |
| `nonceStr` | `getNonceStr()` | 保留原始随机串 |
| `package` | `getPackageValue()` | 等于 `"prepay_id=" + result.getPrepayId()`，预支付 ID 非空 |
| `signType` | `getSignType()` | V3 使用 `RSA` |
| `paySign` | `getPaySign()` | 原样返回签名 |

[Controller](../templates/pay-jsapi/PayJsapiController.java) 成功时设置 `Cache-Control: no-store`。SDK 抛出 `WxPayException` 或调起结果不完整、不匹配时返回空正文的 HTTP 502。保留下单占用状态，先按原商户订单号[查单](pay-order-query.md)，客户端和网关均不要自动重试下单。客户端成功提示不能触发发货，按[支付通知](pay-notify.md)核实并幂等入账。

## 验收

捕获 Mock 请求，核对 JSAPI、付款人、金额和通知地址。篡改客户端价格不能影响金额。联调核对前端调起、通知和查单三者对应同一订单。
