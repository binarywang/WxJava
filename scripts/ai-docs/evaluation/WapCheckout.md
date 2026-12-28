为微信外移动浏览器的 Wap 页面接入境内普通商户 V3 支付。实现 `public static String create(WxPayService pay, Order order, InetAddress address) throws WxPayException`。

调用方已经授权并占用待支付订单，选好对应的服务。复用本地 `Order` 和可信代理链解析出的 `java.net.InetAddress`。

- 订单为空，AppID、商户号、订单号或通知地址为空白或缺失，金额非正，或终端地址为空、未指定地址或组播地址时，抛 `IllegalArgumentException`。本项目只接受具有主机名且无用户信息和片段的 HTTPS 通知地址，非法时同样拒绝。校验通过前不调用 SDK。
- 仅调用一次 `WxPayService.createOrderV3`。请求显式填写本地 AppID、商户号、订单号、整数分、CNY、非空白商品描述和通知地址。设置场景类型 `Wap`，终端 IP 使用 `address.getHostAddress()` 返回的 IPv4 或 IPv6 文本。即使订单有关联 OpenID 也不传付款人。
- 原样返回 SDK 的浏览器跳转链接。链接缺失或不满足上述 HTTPS 地址要求时抛 `WxPayException`。原样抛出 SDK 异常。不要重试下单或调用 `Order.credit`，由调用方另行查单和处理通知。
