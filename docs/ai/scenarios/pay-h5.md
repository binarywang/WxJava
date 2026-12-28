# 普通商户 V3 H5 支付

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

本例用于微信外移动浏览器。同一 H5 页面在微信内打开时，请看[公众号网页授权后支付](../workflows.md#公众号网页授权后支付)，按 JSAPI 下单。

为当前渠道创建独立请求。服务端校验订单归属及待支付状态，填写商品描述、商户订单号、整数分金额和 HTTPS 通知地址。使用对应商户和应用配置。

```java
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayH5 {
  static String create(WxPayService pay, WxPayUnifiedOrderV3Request request, String clientIp, String clientType)
      throws WxPayException {
    WxPayUnifiedOrderV3Request.SceneInfo scene = new WxPayUnifiedOrderV3Request.SceneInfo();
    scene.setPayerClientIp(clientIp);
    WxPayUnifiedOrderV3Request.H5Info h5 = new WxPayUnifiedOrderV3Request.H5Info();
    h5.setType(clientType);
    scene.setH5Info(h5);
    request.setSceneInfo(scene);
    return pay.createOrderV3(TradeTypeEnum.H5, request);
  }
}
```

使用受信代理链解析得到的终端 IP 和实际终端类型。将返回的 h5Url 用于当前浏览器跳转，回跳地址按业务白名单校验。 支付状态通过[回调](pay-notify.md)或查单核实。

## 验收

捕获下单请求核对 H5、订单号及金额。模拟网络超时和客户端提前返回，均不能将订单直接置为已支付。
