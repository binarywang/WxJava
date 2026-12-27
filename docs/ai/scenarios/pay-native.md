# 普通商户 V3 Native 扫码支付

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

为当前渠道创建独立请求。服务端校验订单归属及待支付状态，填写商品描述、商户订单号、整数分金额和 HTTPS 通知地址。使用对应商户和应用配置。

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

将返回的 codeUrl 编成二维码供本次订单展示。二维码过期后先查单，不能仅靠页面轮询结果发货。 支付状态通过[回调](pay-notify.md)或查单核实。

## 验收

捕获下单请求核对 NATIVE、订单号及金额。模拟网络超时和客户端提前返回，均不能将订单直接置为已支付。
