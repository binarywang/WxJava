为境内普通商户 V3 接入只读支付查单。实现 `public static String query(WxPayService pay, Order order) throws WxPayException`。调用方已按当前用户、商户和应用授权并选好对应的服务，传入已有的人民币订单。

- 在请求前拒绝空订单、空白应用或商户、非正整数分、无效商户订单号（只允许 6 到 32 位字母、数字、下划线、星号和短横线）。`order.transaction()` 未记录时为 null，已记录时不能全为空白。
- 只调用一次 `pay.queryOrderV3(null, order.orderNo)`。不得调用其他 SDK 方法或写入订单，尤其不要调用 `credit`。
- 核对返回的应用、商户、商户订单号和本地已记录的微信支付订单号。若返回总额或币种，须分别与原单整数分及 CNY 一致。用户实付金额可能因优惠不同。
- 原样返回支付状态。SUCCESS 和 REFUND 必须同时有非空白交易号、总额和币种。NOTPAY、CLOSED、USERPAYING、REVOKED 和 PAYERROR 允许缺少金额信息，未记录交易号时也允许缺少交易号。
- 输入无效、结果为空或不匹配、未知状态时抛出 IllegalArgumentException。SDK 抛出的 WxPayException 原样上抛。
