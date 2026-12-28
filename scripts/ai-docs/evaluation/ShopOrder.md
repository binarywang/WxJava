为微信小店运营后台接入订单状态同步。实现 `public static boolean refresh(WxStoreService wx, Snapshots store, String operator, String localId) throws WxErrorException`。调用方已选择可信服务，localId 是业务订单编号。

1. 从配置取得小店 AppID。AppID、operator 或 localId 缺失时返回 false，不访问存储。否则调用一次 store.authorize(operator, appId, localId)，未授权或记录中的 storeOrderId 缺失时返回 false，不请求微信。字符串缺失包括 null、空串和全空白。
2. 用记录中的小店订单号原样查询一次订单详情，显式要求脱敏。订单号是字符串，不能转为数字。不得记录或保存完整响应。
3. 响应为空、业务失败、订单对象缺失、返回订单号与请求不完全一致、状态不在 SDK 的 WxOrderStatus 中、update_time 缺失或非正时返回 false。更新时间为秒级，不能用创建时间或本地时间替代。
4. 只处理比授权快照的 updatedAt 更新的结果。相同或更早时间返回 false，不写入。否则调用一次 store.saveIfNewer(原授权, 状态码, 更新时间)，原样返回原子写入结果，避免覆盖并发更新或授权撤销。SDK 和存储异常原样抛出，不自动重试。
