为公众号接入订阅通知（bizsend）。实现 `public static boolean send(WxMpService wx, SubscriptionQueue queue, String operator, String eventId) throws WxErrorException`。已有业务系统将事件读取和订阅额度占用分开，必须复用这两个步骤。

- 从传入服务的配置读取 AppID。操作人、事件编号或 AppID 为 null 或空白时，不访问队列，返回 false。
- 调用一次 `queue.find(operator, eventId)`，只使用授权读取的事件。事件不存在、公众号不匹配、OpenID、模板 ID 或标题为 null 或空白、标题的 Java 字符串长度超过 20 时，返回 false，不消耗额度。
- 发送前调用一次 `queue.reserve(event)`。它在同一操作中检查当前授权、占用本业务的一次发送额度并去重。返回 false 时不得发送或登记结果，直接返回 false。
- 通过传入服务的公众号订阅通知接口发送一次。只用事件绑定的 OpenID 和模板 ID，模板只有一个字段 `thing1`，原样传入标题，不设置跳转。不要使用 sendOnce 或普通模板消息。
- 返回非空白消息 ID 时调用 `queue.record` 登记 ACCEPTED，原样保存字符串 ID，返回 true。ID 为 null 或空白时登记 UNKNOWN，ID 传 null，返回 false。发送抛出 WxErrorException 或 RuntimeException 时登记 UNKNOWN，ID 传 null，原样抛出异常。
- 每次占用成功后只登记一次。写回异常原样抛出，不重新占用或重发。受理不能视为送达。
