# 普通商户 V3 H5 支付

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

本例用于微信外移动浏览器。同一 H5 页面在微信内打开时，请看[公众号网页授权后支付](../workflows.md#公众号网页授权后支付)，按 JSAPI 下单。

为当前渠道创建独立请求。服务端校验订单归属及待支付状态，填写商品描述、商户订单号、整数分金额和 HTTPS 通知地址。使用对应商户和应用配置。

## 接入现有收银台

1. [导出独立工程](../templates/README.md#微信外-h5-支付)。[Controller](../templates/pay-h5/PayH5Controller.java) 从登录态取得买家，接收 `POST /wechat/pay/orders/{orderNo}/h5`。在业务系统的过滤器或拦截器中，按可信代理配置解析终端地址，调用 `request.setAttribute("verifiedPayerIp", address)`，其中 `address` 是 `java.net.InetAddress`。不要直接信任客户端转发头、表单或查询参数。
2. 实现 [PayH5Service.Orders](../templates/pay-h5/PayH5Service.java)。在一个本地事务内校验商户、应用、买家及待支付状态，原子领取订单。JSAPI、Native 和 H5 共用订单时要跨渠道互斥。提交后再请求微信。模板针对 Wap 页面，按服务端订单填写金额，不传付款人 OpenID。
3. 前端收到禁止缓存的 `{"h5Url":"…"}` 后使用原始链接跳转。链接来自 SDK，不接受客户端指定的目标地址。不要记录完整链接。`recordIssued` 只记录签发，不覆盖先到的支付通知。超时、地址异常或本地写入失败时保留本次尝试，先按原订单号[查单](pay-order-query.md)。

## SDK 调用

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

使用受信代理链解析得到的终端 IP 和实际终端类型。若业务另设回跳地址，按业务白名单校验。浏览器回跳不能触发入账或发货，支付状态通过[支付通知](pay-notify.md)或查单核实。

## 验收

运行 [MockMvc 测试](../templates/pay-h5/PayH5Test.java)，核对 H5、终端 IP、Wap 场景、订单号和金额。未登录返回 401，缺少可信地址返回 400，订单不可用返回 409，SDK 异常或跳转链接无效返回 502。另在部署环境验证代理链、支付域名和移动浏览器跳转，在业务数据库验证并发下单及通知幂等。
