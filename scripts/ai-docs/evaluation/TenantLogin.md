在 `src/main/java/example/TenantLoginAdapter.java` 新增 `package example` 的 `public final class TenantLoginAdapter`，提供以下方法。

```java
public static String login(WxMaMultiServices tenants, TenantSessions sessions, String tenant, String code)
    throws WxErrorException
```

- 调用方已验证业务租户键 `tenant`，尚未选择服务。租户或登录码为空时抛 `IllegalArgumentException`，不得选择服务。未知租户同样拒绝，不能回退默认应用。
- 在当前线程使用所选服务的实际 AppID。配置或 AppID 缺失时抛 `IllegalStateException`，不得兑换登录码。用原始 code 换一次登录结果。SDK 异常原样传递，空响应或空 OpenID 抛 `WxErrorException`。
- 仅成功时一次调用已有的 `sessions.issue(tenant, appId, openId)`，返回签发的业务会话。空会话抛 `IllegalStateException`，业务异常原样传递。空值包括 null、空串和纯空白字符。
- 同一线程会交替处理不同租户的顶层请求，兼容隔离与共享两种模式。所有出口都必须清理小程序线程选择，包括入参无效和异常路径。不要缓存所选服务。
