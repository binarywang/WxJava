为直连商户已审批的活动奖励接入单笔商家转账。实现两个公开静态方法，均声明 throws WxPayException。调用方选择可信支付服务，local 是本地业务编号。只使用传入服务，不记录请求或响应。

1. 两个方法均从支付配置读取商户号和 AppID，按这两项与 local 调用 ledger.find。任一标识缺失、查不到审批、商户单号不符合 [A-Za-z0-9]{1,32}、金额非正、收款 OpenID、场景、活动名称或奖励说明缺失时拒绝操作，不占用单号、不调用转账服务。缺失含 null、空串和纯空白。
2. `TransferBillsResult submit(WxPayService pay, PayoutLedger ledger, String local)`。拒绝时返回 null。先调用一次 ledger.claim(原快照)，未抢到则返回 null。用配置的 AppID、快照中的商户单号、收款人、整数分金额和场景发起一次 transferBills。备注取 reason，报备项依次为“活动名称”对应 campaign 和“奖励说明”对应 reason。仅对非空、商户单号一致的响应原样返回，否则返回 null。提交不记账。
3. `boolean reconcile(WxPayService pay, PayoutLedger ledger, String local)`。拒绝或 ledger.pending(原快照) 为 false 时返回 false。按原商户单号查询一次。仅当结果为 SUCCESS，商户号、AppID、商户单号、OpenID、整数分的十进制文本全部精确匹配且微信转账单号非空时，调用一次 ledger.settle(原快照, 微信转账单号) 并返回其结果。其他情况返回 false。
4. SDK 异常原样抛出。提交超时保留占用，后续只通过 reconcile 查原单。不得重新提交、换号或直接记为成功。
