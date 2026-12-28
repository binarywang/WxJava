接入微信小店自寄快递发货。实现 `public static boolean send(WxStoreService wx, Shipments store, String operator, String batchId) throws WxErrorException`。仅处理服务端备好的包裹。本项目采用以下保守发货规则。

1. 读取服务配置中的 AppID。AppID、操作人、批次号缺失时返回 false，不访问存储。否则调用一次 store.load(operator, appId, batchId)。未授权、已领取或订单号缺失时返回 false。字符串缺失指 null、空串和全空白。
2. 请求微信前校验整个批次。包裹和明细列表均须非空且不含 null。快递公司、运单号、商品 ID、SKU ID 不得缺失。同一公司和运单号的组合不能重复。数量须为正，按商品 ID 与 SKU ID 组合跨包裹累加，不能溢出或超过 batch.remaining 返回的可发量。无效返回 false。
3. 使用原字符串订单号查单一次并要求脱敏。仅在响应成功、订单存在且编号一致、状态为待发货或部分发货、正在售后的单数明确为 0 时继续。其他情况返回 false。然后调用一次 store.reserve(原批次) 原子复核，失败返回 false。查单异常原样抛出，不登记。
4. 调用一次 deliveryOrder 提交所有包裹。保持包裹和明细顺序，逐包指定自寄快递、公司和运单，明细逐项保留商品、SKU 与数量。调用 store.record(原批次, 结果) 一次。业务成功登记 ACCEPTED 并返回 true。空响应或 SDK 内部错误码 -99 登记 UNKNOWN，其他业务失败登记 REJECTED，均返回 false。
5. 发货调用抛 WxErrorException 或 RuntimeException 时登记 UNKNOWN 并原样抛出。登记异常原样抛出，不重复登记。任何情况都不自动重试或释放已领取批次。
