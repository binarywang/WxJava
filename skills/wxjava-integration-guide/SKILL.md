---
name: wxjava-integration-guide
description: 为 Java、Spring Boot 或 Solon 项目规划、实施和验证 WxJava 接入，包括模块选择、BOM、配置、最小调用代码以及单/多账号集成。适用于用户要求接入公众号、小程序、支付、企业微信、开放平台、视频号或微信小店时，包括小程序登录与手机号、公众号网页授权与消息回复、JSAPI 下单、支付回调、退款和企业微信应用消息。
---

# WxJava 接入指南

## 先定位业务项目

1. 在用户的业务仓库检查启动模块、Maven 或 Gradle 依赖树、配置和已有微信 Bean，确认产品、框架、单/多账号和部署节点。只追问无法从代码确定且影响实现的选择。不要索取真实凭据。
2. 阅读[接入约束](references/integration.md)。按[场景表](https://github.com/binarywang/WxJava/blob/develop/docs/ai/README.md)选择任务对应的指南，核对[配置](https://github.com/binarywang/WxJava/blob/develop/docs/ai/configuration.md)。有 WxJava 源码时可直接读其 docs/ai/ 目录。离线时用已解析的依赖源码、类签名和配置属性核对。
3. 优先使用业务项目实际版本，其次查该版本标签和 Javadoc。develop 示例可能晚于发布版。按 [compatibility.strategy](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#按实际版本适配) 核对预检结果、实际重载和 unconfirmedKeys。不得为匹配示例擅自升级或移除业务校验。
4. 使用 [plan_integration 或 plan 命令](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#生成接入方案)汇总依赖、候选文件和验收项。按 steps[].reuseEvidence 优先查看调用链、返回类型和变量声明，确认账号、参数及实际业务用途后复用。缺少匹配时继续查找项目封装。已验证的示例无需重复预检。
5. 已导出依赖时用 preflight_scenario 或[预检命令](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#场景编译预检)编译目标示例。blocked 先补齐环境，failed 按行核对依赖、类型和重载。不要为了编译通过删掉身份校验等业务约束。

## 实施和验收

- Spring MVC 单账号项目可用 [业务接入模板](https://github.com/binarywang/WxJava/blob/develop/docs/ai/templates/README.md)。用 steps[].template 核实框架和 Starter，按实际依赖分别预检 main 与含测试的 all。CLI 用 wxjava.py template 列出场景，MCP 用 get_example 分层读取。按 integration 接好已有业务组件并迁移测试，核对生效配置和回调响应，禁止直接覆盖业务项目。
- 用户仅咨询时给出方案。要求接入时在业务项目内修改所需依赖、配置、适配层和测试，复用认证、订单、事务、统一异常和响应结构。兼容项目 Java 版本，SDK 示例保持 Java 8 兼容。
- 选择 Starter 自动配置或手动初始化，避免重复创建服务。多节点共享令牌存储，多账号隔离应用上下文。配置使用环境变量或占位符，禁止记录 code、令牌、个人信息或密钥。
- 登录按应用隔离身份。回调按对应模式校验后再执行业务。支付核对商户、订单、金额及状态，确保幂等。未经授权不发送真实通知、下单或退款。
- 按场景验收项编写 Mock 测试。运行受影响模块的编译和测试前，用 `python3 -c 'import time; print(time.time_ns() // 1000000)'` 记录起点。工具支持时，将该值传给 `plan --review --reports-after-ms` 或 `plan_integration` 的 `review=true`、`reports_after_ms`。核对[本次执行记录](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对测试执行记录)和构建日志。测试被跳过、仅复用缓存或报告过期时，在授权范围内补跑并重新验收。
- 用 [--handoff 或 handoff=true](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#生成交付清单) 汇总版本依据、配置键、待联调项和回退注意事项。再补充修改文件、微信后台操作和实测结果。不能执行时写明具体阻塞。
