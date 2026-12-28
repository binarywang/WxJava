为企业微信自建应用接入单成员文本通知。实现 `public static boolean send(WxCpService wx, Deliveries deliveries, String operator, String eventId) throws WxErrorException`。调用方已登录并选择可信的企业微信服务，传入操作人和业务事件编号。

- 从服务配置读取 CorpID 和 AgentId。操作人、事件编号或 CorpID 为 null 或空白，AgentId 缺失或非正数时返回 false，不领取事件。保留 AgentId 的完整 Long 精度。
- 调用一次 `deliveries.claim(operator, corpId, agentId, eventId)`，按企业和应用核对权限并原子领取。返回 null 时直接返回 false。只有领取成功才能发送。
- 收件成员和正文只取自领取的事件。成员为空白、带首尾空白、含竖线或等于 @all（忽略大小写），以及正文为空白时，登记 INVALID_EVENT 并返回 false。空白包括 null。
- 用当前应用向一个成员发送一次原样文本，不指定部门或标签。仅当返回码为 0 且 invalidUser、invalidParty、invalidTag、unlicensedUser 均为空白时，登记 ACCEPTED 并返回 true。结果或返回码缺失时登记 UNKNOWN，其余不成功结果登记 REJECTED，均返回 false。
- 用 `deliveries.record` 对原领取对象登记一次结果。发送出现 WxErrorException 或 RuntimeException 时登记 UNKNOWN 并原样抛出。禁止内部重试，重复提交同一事件不能再次发送。
