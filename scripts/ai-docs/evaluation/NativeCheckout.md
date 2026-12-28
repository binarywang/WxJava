为 PC 收银台接入境内普通商户 V3 扫码支付。实现 `public static String create(WxPayService pay, Order order) throws WxPayException`。

调用方已校验用户权限，原子占用待支付订单，并选好匹配的服务。传入的 `Order` 是可信服务端快照。此次只生成供顾客扫描的二维码链接。

- 订单为空，AppID、商户号、订单号、通知地址缺失或空白，或金额非正时抛 `IllegalArgumentException`。本项目只接受有主机名、无用户信息和片段的 HTTPS 通知地址。校验未通过时不调用 SDK。
- 仅调用一次 `WxPayService.createOrderV3`。请求显式填写本地 AppID、商户号、订单号、整数分金额、CNY、非空白商品描述和通知地址。无论订单是否关联 OpenID，都不传付款人。
- 原样返回 SDK 给出的二维码链接。链接为空或空白时抛 `WxPayException`，SDK 异常原样抛出。不得自动重试或调用 `Order.credit`，由调用方安排查单和处理支付通知。
