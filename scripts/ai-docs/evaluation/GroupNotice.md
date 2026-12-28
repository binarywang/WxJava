为企业微信业务群接入纯文本机器人通知。实现 `public static boolean send(WxCpService wx, GroupOutbox outbox, String operator, String groupId, String eventId) throws WxErrorException`。服务已按企业配置选择。groupId 是业务群编号，不能用作 Webhook。项目已在服务端审核并保存各群的目标地址。

1. 读取当前企业 ID。企业 ID、operator、groupId 或 eventId 缺失时返回 false，不领取事件。否则调用一次 outbox.claim(operator, corpId, groupId, eventId)，由已有组件校验权限、限流并原子去重。返回 null 时直接返回 false。
2. 只使用领取记录中的完整 webhook 和原始 text。地址或正文缺失、正文的 UTF-8 字节数超过该群的 maxBytes 时登记 INVALID 并返回 false。不得截断或修改正文。缺失指 null、空串和全空白字符串。
3. 通过群机器人服务向该地址发送一次纯文本，不提醒任何成员或手机号，不能回退到默认机器人。发送正常返回后登记 ACCEPTED 并返回 true。发送抛出 WxErrorException 或 RuntimeException 时登记 UNKNOWN 并原样抛出。
4. 登记使用 outbox.record(原领取记录, 结果)。登记异常原样抛出，不得再次登记。禁止内部重试、释放领取或记录地址和正文到日志。
