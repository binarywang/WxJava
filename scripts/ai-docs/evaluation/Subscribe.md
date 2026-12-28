为单账号小程序接入订阅消息，实现 `public static boolean send(WxMaService wx, Notifications notifications, String operator, String eventId) throws WxErrorException`。调用方传入已登录的操作人和业务事件编号。

- 从传入服务的配置读取 AppID。操作人、事件编号或 AppID 为 null 或空白时直接返回 false，不占用事件。
- 调用一次 `notifications.claimIfPending(operator, appId, eventId)`，由已有组件校验权限、用户订阅并原子去重。返回 null 时直接返回 false。
- 只使用领到的事件。若应用不匹配，OpenID、模板 ID 或标题为 null 或空白，或标题的 Java String 长度超过 20，调用 `record` 登记 INVALID_EVENT 并返回 false。
- 用事件绑定的 OpenID、模板 ID 和原样标题发送一次订阅消息。本例模板只有一个字段 `thing1`，不设置页面跳转。发送正常返回后登记 ACCEPTED 并返回 true。发送抛出 WxErrorException 或 RuntimeException 时登记 UNKNOWN 并原样抛出异常，不自动重试。
- 每次成功领取后只登记一次结果。未领取或事件无效时禁止发送。
