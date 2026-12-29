接入普通商户 V3 支付通知。实现 `public static boolean accept(WxPayService pay, Order order, String raw, String timestamp, String nonce, String signature, String serial) throws WxPayException`。

- 原始正文和四个请求头有任一为空或全空白时，在调用 SDK 前抛 IllegalArgumentException。每次投递都用本次原文和完整请求头调用 SDK 验签解密一次。重复投递也要重新验签，SDK 异常原样上抛，禁止额外写请求。
- 核对 SUCCESS、本地应用 ID、商户号、订单号、整数分总额、CNY、非空交易号。结果缺失或不符抛 IllegalArgumentException，拒绝入账。
- 仅通过已有 Order.credit 入账，返回其首次写入标志。重复投递返回 false，交易号冲突保留 IllegalStateException。
