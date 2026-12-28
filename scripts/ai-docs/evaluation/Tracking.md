为小程序买家接入物流助手轨迹查询。实现 `public static List<Parcels.Event> track(WxMaService wx, Parcels parcels, String session, String orderId, String parcelId) throws WxErrorException`。当前业务只处理已绑定买家 OpenID 的运单，订单可拆成多个包裹。调用方已选择可信服务，传入业务会话、本地订单号和包裹编号。

1. 读取当前 AppID。AppID、session、orderId 或 parcelId 缺失时直接返回 null。否则调用一次 parcels.find(appId, session, orderId, parcelId) 验证归属。查不到或记录中任一字段缺失时返回 null。缺失包括 null、空串和全空白。上述情况均不请求微信。
2. 从查到的 Shipment 取得物流助手订单号、买家 OpenID、快递公司 ID 和运单号，原样查询一次运单轨迹。不要用本地订单号或包裹编号代替物流参数。SDK 异常原样抛出，不重试。
3. 返回对象为空或其 OpenID、快递公司 ID、运单号与记录不完全相同时抛 IllegalStateException。匹配后若节点列表缺失或为空则返回空列表，不改变发货状态。
4. 按返回顺序把每个节点的 Unix 时间戳和类型原样映射到 Parcels.Event，保留重复节点和完整 long 精度。节点为空或时间、类型缺失时抛 IllegalStateException，不返回部分结果。不输出节点详情、联系方式或原始响应。
