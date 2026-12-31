# 按现象排查 WxJava 接入问题

先记录产品、部署节点、框架、实际依赖版本、调用阶段和脱敏错误码。保留首个异常类型与业务栈位置。不要粘贴原始请求、配置值、令牌、身份标识、签名或密钥。每次只改变一个条件，复跑同一用例。

| 现象 | 第一个检查点 |
|---|---|
| [多节点偶发令牌失效](access-token.md) | 两节点是否读写同一账号的存储 |
| [服务注入失败或配置为空](spring-boot.md) | 激活的配置与属性类是否匹配 |
| [小程序登录失败](miniapp-login.md) | code 来源与应用选择 |
| [支付 V3 初始化失败](pay-v3.md) | 公钥模式与文件用途 |
| [通知失败或重复入账](callback.md) | 通知类型、验签与事务提交顺序 |
| [多账号切换异常](multi-account.md) | 线程复用和账号选择 |
| [NoSuchMethodError 等依赖冲突](dependency-conflict.md) | 编译和启动实际加载的 JAR |

[核对版本](../compatibility.md) · [离线复现业务分支](../examples/README.md) · [排障 Skill](../../../skills/wxjava-troubleshooter/SKILL.md)

历史修复和 Issue 用于定位相关代码。核对用户实际版本是否包含该实现后，再决定是否调整配置或升级。

## 按产品查询错误码

在源码或文档包根目录运行 `python3 -B scripts/ai-docs/wxjava.py troubleshoot miniapp 40029`。连接 MCP 后调用 `troubleshoot_error`，参数为 `{"product":"miniapp","code":"40029"}`。只传产品和五位错误码，勿传原始异常或请求。

支持小程序 `miniapp`、公众号 `mp`、企业微信 `cp` 和视频号 `channel` 的部分常见错误码，依据公共模块对应产品的错误枚举。按 `action` 先核对调用阶段，再阅读 `guide`。返回 `unknown` 时请核对具体接口的错误定义，不要借用其他产品的解释。
