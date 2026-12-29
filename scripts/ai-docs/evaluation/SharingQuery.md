为境内普通商户 V3 实现已有分账单查询 `public static String query(WxPayService pay, String sharingNo, String transactionId, String orderId) throws WxPayException`。调用方已鉴权，按商户选好了服务和原始记录。

- 本系统的商户分账单号 sharingNo 限 1 到 64 个 ASCII 字母、数字及 `_@*|-`，微信交易号 transactionId 限 1 到 64 位 ASCII 数字。请求前校验两项。
- 仅通过 `pay.getProfitSharingService()` 调用一次普通商户查询，依次传入商户分账单号和微信交易号。不得下单、发起分账或调用其他接口。
- 核对两个返回标识，拒绝带非空白子商户号的结果。微信分账单号必须非空白，已知 orderId（非 null）时必须一致。只返回单据状态 PROCESSING 或 FINISHED，不把接收方结果当作单据状态。
- 输入不符合编号规则、空响应、标识不符或未知状态时抛出 IllegalArgumentException。原样上抛 WxPayException。
