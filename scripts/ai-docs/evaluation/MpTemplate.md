为单账号公众号接入模板消息。在适配器中实现 `public static boolean send(WxMpService wx, TemplateOutbox outbox, String operator, String eventId) throws WxErrorException`。

- 从传入服务的配置读取 AppID。操作人、事件编号或 AppID 为 null 或空白时返回 false，不领取事件。
- 调用一次 `outbox.claim(operator, appId, eventId)` 复用已有授权和去重逻辑。返回 null 时直接返回 false。
- 只使用领到的事件。公众号不匹配，OpenID、模板 ID 或标题为 null 或空白，或标题的 Java String 长度超过 20 时，登记 INVALID_EVENT，返回 false。未领取或事件无效时禁止发送。
- 通过传入服务的模板消息接口发送一次，使用绑定的 OpenID 和模板 ID。模板只含一个字段 `thing1`，原样传入标题，不设置跳转。
- 微信返回非空白消息 ID 时，登记 ACCEPTED，原样保存字符串 ID 并返回 true。这只表示受理。ID 为 null 或空白时登记 UNKNOWN 并返回 false。发送抛出 WxErrorException 或 RuntimeException 时登记 UNKNOWN 并原样抛出。
- 每次领取成功后只调用一次 `outbox.record`，除 ACCEPTED 外消息 ID 一律传 null。写回异常原样抛出。不得重新领取或自动重发。
