为微信小店运营后台接入售后单状态查询。实现 `public static boolean refresh(WxStoreService wx, Cases cases, String operator, String localId) throws WxErrorException`。业务系统已按店铺选择服务。只查询售后，不操作退款、退货入库或库存。

1. 从服务配置读取 AppID。AppID、操作人或本地售后记录编号缺失时直接返回 false。否则调用一次 cases.find(operator, appId, localId)。记录为空、售后单号或原订单号缺失时返回 false，不请求微信。字符串缺失包括 null、空串和全空白。
2. 用记录中的字符串售后单号原样查询一次售后详情。响应为空、业务失败、详情缺失、返回的售后单号或原订单号不完全匹配时返回 false。仅处理 update_time 为正且严格晚于记录 updatedAt 的结果。时间戳是 long 型秒数。缺失、重复或过期时返回 false。以上情况均不写入。
3. 按当前 SDK 的 AfterSaleType 和 AfterSaleStatus 接口值精确比对。任一未知或缺失，调用一次 cases.review(原记录, 更新时间)，返回 false，不覆盖状态。两者均已知时调用一次 cases.save(原记录, 原类型值, 原状态值, 更新时间)，原样返回原子写入结果。不要合并退款完成和退货退款完成两种状态。
4. 同一订单的多笔售后分别处理。不保存完整响应，不自动重试，所有异常原样抛出。
