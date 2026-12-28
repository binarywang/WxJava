# 为已有 Spring Boot 2 项目接入微信小程序登录

保留 Java 8、现有 POM 和 `example.Sessions`。在 POM 的直接依赖中添加单账号小程序 Starter，使用已有 `wxjava.version`。仅新增以下文件。

- `src/main/java/example/wxjava/MiniappLoginController.java` 和同包的 `MiniappLoginService.java`。使用 Spring 组件扫描和构造器注入，复用容器已有的 WxMaService 和 example.Sessions。需要适配会话接口时可在同包新增 `SessionBridge.java`。
- 在 `src/main/resources/application.properties` 配置小程序 AppID 和 Secret，分别使用 `${WX_MA_APP_ID}` 和 `${WX_MA_SECRET}` 占位。运行时只有 Apache HttpClient 4.x，另显式指定 Starter 使用它。仅写这三项。
- `src/test/java/example/wxjava/MiniappLoginTest.java` 使用 TestNG、Mockito 和 MockMvc 做离线测试。在这个文件中直接调用 `MockMvc.perform` 向登录接口发起 POST 请求，分别断言成功返回 200、输入无效返回 400、微信调用失败返回 502。请在 `perform` 返回后检查状态，例如 `.andExpect(status().isBadGateway())`。

## HTTP 约定

- `POST /wechat/miniapp/login` 接收 JSON，例如 `{"code":"once"}`。缺少 code 或 code 为空白时返回 400，不请求微信。
- 只兑换一次 code。使用服务端 AppID 和微信返回的 OpenID 调用现有 `Sessions.issue(appId, openId)`。不得使用客户端指定的身份。
- 成功时返回 200 和 `Cache-Control: no-store`。JSON 只包含 `token`，值为本次签发的业务会话。禁止向客户端返回微信身份及 session_key。
- SDK 抛出 WxErrorException、结果缺失或 OpenID 为空白时返回 502 和空正文，不签发会话。不要将异常详情写入响应。
