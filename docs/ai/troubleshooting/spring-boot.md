# 服务注入失败或配置为空

适用于 Spring Boot Starter。先区分容器没有 Bean、同类型 Bean 过多、Bean 存在但参数为空三种情况。

1. 只查看启动模块依赖和激活的 profile。检查自动配置条件报告，确认选择了对应产品的单账号或 multi Starter。
2. 对照同版本 Properties 类。示例中小程序使用 wx.miniapp.appid，公众号使用 wx.mp.app-id。核对环境变量是否存在，不输出值。
3. 检查是否又手工创建了服务或配置存储。选择一个初始化入口。若自定义 Bean 使自动装配退让，应核实自定义实例是否完成初始化。

若字段已存在但绑定仍失败，在 `plan --review` 返回的 [configurationChecks](../onboarding.md#核对配置来源与绑定) 中查找配置位置。企业微信的 `wx.cp.agent-id` 应能转成 `Long`。支付下单和退款申请的回调变量应各自对应目标入口。先在本地核对生效配置，不向 Agent 发送异常中的配置值或密钥路径。

若 `wxMaService` 或 `wxMpService` 创建失败，沿 `Caused by` 查到 `org/apache/hc/core5/http/HttpEntity` 或 `HttpClientResponseHandler` 缺失，检查**启动模块运行时**的依赖。Maven 可在该模块运行以下命令。

```sh
mvn dependency:tree -Dscope=runtime '-Dincludes=org.apache.httpcomponents:*,org.apache.httpcomponents.client5:*,org.apache.httpcomponents.core5:*'
mvn dependency:build-classpath -DincludeScope=runtime -Dmdep.outputFile=target/wxjava-classpath.txt
```

将清单传给 [接入规划](../onboarding.md#核对单账号-starter-的-http-客户端) 的 `--classpath-file`。例如小程序登录可在 WxJava 目录执行以下命令，替换为启动模块的绝对路径。

```sh
python3 scripts/ai-docs/wxjava.py plan miniapp-login --project /absolute/shop/app \
  --classpath-file /absolute/shop/app/target/wxjava-classpath.txt --review --verify
```

4.8.7.B 小程序、公众号和微信小店单账号 Starter 默认使用 `HttpComponents`。使用 5.x 时核对 `httpclient5`、`httpcore5` 的版本管理及排除项。已包含 4.x 且要沿用时，按产品配置 `wx.miniapp.config-storage.http-client-type=HttpClient`、`wx.mp.config-storage.http-client-type=HttpClient` 或 `wx.store.config-storage.http-client-type=HttpClient`。不要将该配置套到多账号 Starter。详见[客户端配置](../configuration.md#单账号-starter-的-http-客户端)。

验证时以测试配置启动最小上下文，断言预期服务数量、配置对象及存储类型。切换 profile 再验证。参见[配置样例](../configuration.md)、[自动装配测试](https://github.com/binarywang/WxJava/commit/f778a1a83)和[历史问题 #2177](https://github.com/binarywang/WxJava/issues/2177)。
