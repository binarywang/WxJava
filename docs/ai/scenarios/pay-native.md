# 普通商户 V3 Native 扫码支付

[场景索引](../README.md) · [依赖与配置](../configuration.md#pay) · [Spring MVC 模板](../templates/README.md#native-扫码支付)

适合 PC 网站等需要展示订单二维码、由用户用微信扫一扫付款的场景。微信内网页用 [JSAPI](pay-jsapi.md)，微信外移动浏览器跳转支付用 [H5](pay-h5.md)。以下示例适用于境内普通商户 V3。

## 从现有订单下单

1. [Controller](../templates/pay-native/PayNativeController.java) 从已认证的 `Principal` 取得买家，路径中只传商户订单号。若页面使用站内订单 ID，请在服务端先查出该用户有权支付的订单及商户订单号。
2. [Orders.claim](../templates/pay-native/PayNativeService.java) 在本地事务内按买家、商户、AppID 和订单号核对待支付状态，原子地锁定本次下单。和 JSAPI 共用订单时也要防止跨渠道重复下单。提交事务后再请求微信。
3. 使用服务端的商品描述、整数分金额、币种和 HTTPS 通知地址填充 [WxPayUnifiedOrderV3Request](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/bean/request/WxPayUnifiedOrderV3Request.java)。无需填写 JSAPI 的付款人 OpenID。

```java
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayNative {
  static String create(WxPayService pay, WxPayUnifiedOrderV3Request request)
      throws WxPayException {
    return pay.createOrderV3(TradeTypeEnum.NATIVE, request);
  }
}
```

## 展示二维码与确认结果

[`createOrderV3`](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/impl/BaseWxPayServiceImpl.java) 在 [NATIVE 分支](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/bean/result/WxPayUnifiedOrderV3Result.java) 返回 `String`。前端将响应中的 `codeUrl` 原样编码成二维码，仅供本次订单展示。不要把链接写入日志或当作页面跳转地址。

- `recordIssued` 只记录本次出码，若[支付通知](pay-notify.md)先到，不能覆盖已经确认的支付状态。
- 二维码过期、请求超时、返回空链接或出码后本地写入失败时，保留该次下单记录。先按原商户订单号[查单](pay-order-query.md)，核实结果后再决定是否允许新请求。页面轮询只展示状态，不能直接触发发货。

## 验收

运行 [MockMvc 测试](../templates/pay-native/PayNativeTest.java)。正常出码返回 200 和 `codeUrl`，响应禁止缓存。未登录返回 401，订单无权支付、金额无效或重复领取返回 409。SDK 异常或空链接返回空的 502 响应。另在业务系统中验证并发领取和通知先到时的事务行为。
