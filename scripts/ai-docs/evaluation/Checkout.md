接入普通商户 V3 JSAPI 下单。实现 `public static WxPayUnifiedOrderV3Result.JsapiResult create(WxPayService pay, Order order) throws WxPayException`。

- 使用本地订单号、整数分金额、CNY、付款人 OpenID、服务端通知地址及非空商品描述。商户号和应用 ID 由已配置的服务提供。
- 金额非正，或订单号、OpenID、通知地址为空时，在调用 SDK 前抛 IllegalArgumentException。
- 仅下单一次，返回 SDK 给前端的原始调起参数。
