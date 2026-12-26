# 普通商户 V3 APP 支付

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

为当前渠道创建独立请求。服务端校验订单归属及待支付状态，填写商品描述、商户订单号、整数分金额和 HTTPS 通知地址。使用对应商户和应用配置。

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

使用移动应用绑定的 AppID。把返回的调起参数交给已注册的移动端，不能套用公众号 JSAPI 的字段。 支付状态通过[回调](pay-notify.md)或查单核实。

## 验收

捕获下单请求核对 APP、订单号及金额。模拟网络超时和客户端提前返回，均不能将订单直接置为已支付。
