为公众号已有标签批量添加粉丝。实现 `public static boolean assign(WxMpService wx, TagJobs jobs, String operator, String jobId) throws WxErrorException`。调用方已选择可信服务并串行调度任务，异常后的再次调用由业务系统核对实际标签后决定。

1. 从服务配置读取 AppID。AppID、operator 或 jobId 缺失时返回 false，不访问任务。否则调用一次 jobs.load(operator, appId, jobId) 取得已授权的标签任务。返回 null、标签 ID 缺失或非正数、批量大小非正数时返回 false。
2. 发送前检查整个待处理列表。列表、成员或 OpenID 缺失，或任一成员的 AppID 与当前公众号不一致时返回 false，不发送任何批次。字符串缺失包括 null、空串和全空白。
3. 保持首次出现顺序，按完整、区分大小写的 OpenID 去重。按任务的 batchSize 顺序分批，除最后一批外每批装满。逐批调用 SDK 给这些用户添加该标签。不得修改任务快照。
4. 每批仅在 SDK 返回 true 后立即调用一次 jobs.confirm(原任务, 本批 OpenID 列表)。返回 false 时停止并返回 false。SDK 或确认操作抛异常时原样抛出。失败不确认、不继续、不自动重试。全部成功或待处理列表为空时返回 true。
