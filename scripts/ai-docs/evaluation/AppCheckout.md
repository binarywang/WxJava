为境内普通商户 V3 的原生移动应用接入微信支付。实现 `public static Map<String, String> create(WxPayService pay, Order order) throws WxPayException`。

调用方已经授权并占用待支付订单，选好移动应用对应的支付服务。复用本地 `Order`。

- 订单为空，AppID、商户号或订单号缺失或空白，金额非正，或通知地址无效时抛 `IllegalArgumentException`，不调用 SDK。本项目只接受有主机且无用户信息和片段的 HTTPS 通知地址。
- 只调用一次 `WxPayService.createOrderV3`，使用 APP 渠道，明确传入订单的 AppID、商户号、订单号、整数分、CNY、非空白商品描述和通知地址。即使已有 OpenID 也不传付款人。
- 校验返回的应用和商户与本单一致，package 为 `Sign=WXPay`。只返回七个原样的非空白字符串，键名为 `appid`、`partnerid`、`prepayid`、`package`、`noncestr`、`timestamp`、`sign`。结果缺失或不符合以上条件时抛 `WxPayException`。
- 原样抛出 SDK 异常，不重试下单，不调用 `Order.credit`。调用方另行处理查单与支付通知。
