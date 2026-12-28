# 普通商户 V3 APP 支付

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

为当前渠道创建独立请求。服务端校验订单归属及待支付状态，填写商品描述、商户订单号、整数分金额和 HTTPS 通知地址。使用对应商户和应用配置。

## 接入已有移动应用

1. [导出 APP 下单、查单和支付通知](../templates/README.md#原生-app-支付)。[Controller](../templates/pay-app/PayAppController.java) 从已认证的 `Principal` 取得买家，只接收商户订单号。原生应用使用移动应用绑定的 AppID。微信内网页和小程序请看 [JSAPI 下单](pay-jsapi.md)。
2. 实现 [PayAppService.Orders](../templates/pay-app/PayAppService.java)。在本地事务内按买家、商户号、AppID 和订单号原子领取待支付订单，防止跨渠道重复下单。提交后再调用 SDK。金额取本地订单整数分，无需付款人 OpenID。
3. 核对返回的 AppID、商户号和调起参数。只用 `recordPrepay` 记录预支付标识，不得覆盖并发到达的[支付通知](pay-notify.md)。超时、返回参数异常或本地记录失败时保留原订单，先按原商户订单号[查单](pay-order-query.md)。

## SDK 调用

```java
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayApp {
  static WxPayUnifiedOrderV3Result.AppResult create(WxPayService pay, WxPayUnifiedOrderV3Request request)
      throws WxPayException {
    return pay.createOrderV3(TradeTypeEnum.APP, request);
  }
}
```

## 移动端响应

[SDK 的 AppResult](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/bean/result/WxPayUnifiedOrderV3Result.java) 提供已签名的调起参数。模板显式输出以下七个字符串，移动端按实际 SDK 字段接收，保留原始值。不要记录响应正文。

| 响应键 | Java 取值 |
|---|---|
| `appid` | `getAppid()` |
| `partnerid` | `getPartnerId()` |
| `prepayid` | `getPrepayId()` |
| `package` | `getPackageValue()`，当前值为 `Sign=WXPay` |
| `noncestr` | `getNoncestr()` |
| `timestamp` | `getTimestamp()` |
| `sign` | `getSign()` |

直接用 Gson 序列化 `AppResult` 时，4.8.0 的三个键为 `partnerId`、`prepayId`、`packageValue`，4.8.7.B 使用 `partnerid`、`prepayid`、`package`。Spring MVC 项目还可能使用其他 JSON 转换器。已有客户端约定不同键名时，保留双方约定并验证端到端映射。

## 验收

运行 [MockMvc 测试](../templates/pay-app/PayAppTest.java)。成功时响应禁止缓存。未登录返回 401，订单不可用或重复领取返回 409，SDK 异常或调起参数不完整返回 502。另在已注册的移动应用中验证调起、取消和回到应用的流程，不能凭客户端回调入账或发货。
