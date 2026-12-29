为境内普通商户 V3 接入已受理退款的查询和通知处理。调用方已校验权限、按可信路由选择商户服务，传入该商户已预留的 Refund 和已保存的微信退款单号 refundId。金额均为人民币整数分。两条路径均禁止发起新退款、关单或其他写请求。

- `public static String query(WxPayService pay, Refund refund, String refundId) throws WxPayException` 商户退款单号或微信退款单号为 null、空串或全空白时，在调用 SDK 前拒绝。用商户退款单号查询一次，即使结果不符、为空或 SDK 抛异常也不得再次查询。核对结果及币种 CNY，返回 PROCESSING、SUCCESS、ABNORMAL 或 CLOSED。只读，不调用 confirm。
- `public static boolean accept(WxPayService pay, Refund refund, String refundId, String raw, String timestamp, String nonce, String signature, String serial) throws WxPayException`。上游已校验时间窗口。正文和四个头任一为空或全空白时在调用 SDK 前拒绝。每次投递都用本次正文原文和四个请求头调用一次退款通知解析方法，不另行查询。重复投递也要重新验签，不能直接按本地确认状态返回。商户号必须与服务配置一致。事件类型必须为 REFUND. 加对应的 SUCCESS、ABNORMAL 或 CLOSED。仅 SUCCESS 返回已有 refund.confirm() 的结果，重复成功返回 false。其他两种状态返回 false，交由调用方核查。此返回值表示是否首次确认，与 HTTP 应答分开。

两条路径都必须核对商户订单号、交易号、商户退款单号、微信退款单号、原单总额和本次退款金额 refund。不得用 payer_refund 或手续费代替。结果缺失、字段不符、未知状态和输入无效抛 IllegalArgumentException，SDK 异常原样上抛。失败时不能确认退款。
