---
name: wxjava-integration-review
description: 检查已有 Java 业务系统的 WxJava 接入是否正确，适用于微信登录、消息、支付、退款、多账号与 Starter 配置的代码审查。定位单个运行错误用 wxjava-troubleshooter，新增功能用 wxjava-integration-guide。
---

# 审查业务系统中的 WxJava 接入

默认只读。按用户指定的模块、提交范围和运行环境检查。若审查 PR，只报告该变更引入或暴露的问题。没有项目代码时说明无法验证的部分，不把通用检查项当成缺陷。

若业务分层位于不同模块，从诊断结果选择启动模块和相关模块，使用 [--include-build 或 include_builds](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#跨模块检查)。确认实际依赖关系，按源码所属模块核对编译产物和测试报告。

做[增量验收](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#增量验收)时，保留修改前的完整审查快照。重新构建并执行相关测试后，按相同范围比较 baseline。优先核实 regressions 中的变化，再报告仍待验证的 remaining，避免以计数代替业务结论。

有本地工具时使用 [plan --review 或 plan_integration](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#接入完整性检查) 收集目标模块线索。按 steps[].review.pending 验证调用与异常处理的关联、配置来源和测试断言。核实 testCandidates[].execution 的匹配范围和时效。区分未找到报告、执行失败与跳过，不将历史类级结果当作当前场景覆盖率。

按 [testCandidates[].methods](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对测试方法和业务断言) 区分 Mock 预设、调用和交互验证。用 assertions[].checks 对照业务回归项，逐行核对断言与方法级 execution。缺少线索时追踪辅助方法与自定义断言，必要时重跑目标用例。

核对[本次构建](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对测试执行记录)时，用测试开始前记录的 Unix 毫秒时间戳调用 `plan --review --reports-after-ms`，MCP 传 `review=true`、`reports_after_ms`。比较快照时两次都启用，各用当次起点。缺少起点时明确标注历史报告。逐项核实跳过、过期、冲突和未匹配的方法，检查同一测试类中其他失败是否影响当前场景。不得仅凭构建成功、历史计数或零退步断言本次测试通过。

若返回 [review.business](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#微信业务专项审查)，从 sites 进入实际调用，按 checks[].verify 追踪到状态变更和持久化边界，用 regression 核查测试断言。observed 只帮助定位，不能据此认定检查通过或存在缺陷。有[跨方法调用路径](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#跨方法调用路径)时，用 traces.paths[].siteIndex 关联起点，按 calls 顺序核对实参、返回值和事务范围。区分直接与关联方法的证据，遇到截断、动态分派或无匹配时继续追踪封装。

若 sites 或调用路径的 calls 中有 [injection](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#定位-spring-注入点)，从调用处回查字段、构造器或方法参数，逐一核对限定条件和实际账号。不同注入点即使使用同一实现类，也需验证账号隔离。

多场景核对时可在审查和限定值比对均已开启的情况下，加 --injection-summary 或 injection_summary=true 获取[跨场景注入摘要](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#跨场景注入摘要)。先检查 coverage 和顶层 injectionChecks，按候选序号查本项 candidates。空清单不能证明审查通过。

[回查单个注入点](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#回查单个注入点)时保留其他参数，把摘要选项换成 --injection-detail 或 injection_detail，传入该项的 detailRef。同一引用只查一次，结合 injectionDetail.injection.compiled、context 和 checks 核对各组候选。引用失效时重新获取摘要。需要完整路径时去掉摘要和详情选项，从完整方案根节点沿摘要的 at 回查。

完整方案启用限定值比对后先读 [review.injectionChecks](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#注入核对清单)。按顺序处理 reason 和 next，从当前 review 沿 at 回查注入点。分别检查工厂和实现，补查 unknownIndexes、omitted 和 scanIncomplete 指出的证据缺口。singleMatch 仍需联调或隔离测试确认，不能据此自动选择账号。

若 kind 为 [lombokConstructor](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对-lombok-构造器)，结合 configFiles 和 [injection.compiled](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对编译后的参数注解) 核对参数。present 仍需确认限定值和实际账号。missing 时检查注解复制配置和显式构造器。若产物过期、不可读或参数有歧义，先补充证据，不能断言缺少注解。

需要[比较限定值和候选工厂](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#比较限定值和候选工厂)时，配合 review 使用 CLI 的 --compare-qualifiers 或 MCP 的 compare_qualifiers=true。Lombok 注入看 valueComparison 是否为 same，[手写注入点](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对手写注入点)看 valueStatus 是否为 literal。按 factoryIndex 核对各候选的限定注解、名称和注册条件。字段上的 Resource 只按显式名称比对，缺少名称时手动核实。保留所有候选，不把字符串相同视为实际装配证明，不输出原值。

若调用路径包含[接口实现候选](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对接口实现候选)，核对注入点、接口声明、候选实现和实际生效的装配条件。对 traces.unresolved 按 reason 补查，不能将多个候选的校验逻辑合并为同一条已验证路径。

若返回 [implementationComparisons](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#比较接口实现的限定值)，按 candidateIndex 回查当前调用的实现类，分别核对 componentName 和 qualifier。即使只有一个名称相同，也要保留其他候选，核实注册条件及实际注入对象。noMarkers 或编译产物不可用时不能排除该实现。

若出现 [factories](https://github.com/binarywang/WxJava/blob/develop/docs/ai/onboarding.md#核对-spring-工厂方法)，按位置核对 Spring 配置类、工厂方法的注册条件和实际返回对象。工厂方法声明返回接口时，即使本地只有一个实现类，也需检查代理和外部实现。

## 选择检查路径

1. 从启动模块和构建产物确认实际依赖、激活的配置及账号模式，参考[版本核对](https://github.com/binarywang/WxJava/blob/develop/docs/ai/compatibility.md)。按同版本源码核实 API 与默认行为。避免输出完整配置、签名原文、令牌或用户数据。
2. 从业务入口跟踪一次调用到 SDK 及持久化结果。按需选择下表中的路径。用[场景指南](https://github.com/binarywang/WxJava/blob/develop/docs/ai/README.md)对照业务约束，离线时以本地依赖和实际调用为准。
3. 查阅相邻测试，优先运行已有的隔离单测。未确认隔离时不调用真实接口。遇到失败时参考[按现象排查](https://github.com/binarywang/WxJava/blob/develop/docs/ai/troubleshooting/README.md)。

| 路径 | 核实的行为 | 可验证的反例 |
|---|---|---|
| 依赖和初始化 | 对照实际方法签名、废弃说明、属性前缀、Bean 注册与客户端生命周期 | 切换 profile 后使用了未初始化的手动实例 |
| 多账号和令牌 | 核对账号来源、缓存隔离、异步任务和异常后恢复 | A 调用失败后同一线程处理 B 却使用 A 的配置 |
| 用户登录和绑定 | 区分登录与手机号 code，按 AppID 处理 OpenID，确认 UnionID 缺失时的分支 | 两个身份的 UnionID 均为空时错误合并 |
| 消息和回调 | 按协议检查校验顺序、目标应用、重复投递和应答时机 | 重复消息再次触发业务写入 |
| 支付与退款 | 跟踪整数分、商户和订单归属、通知与查单共用的状态转换、退款累计额度 | 通知与查单同时成功导致两次发货，或把 PROCESSING 当作已退款 |
| 异常和恢复 | 检查 WxErrorException、WxPayException 的传播、超时补偿、重试边界和脱敏 | 下单超时后创建新订单，原订单仍可支付 |

## 输出

按影响排序，每条给出文件和行号、触发条件、可观察影响、代码依据、最小修复与回归用例。只有废弃标记且行为正常时可列迁移建议，不作为阻断项。区分已复现问题、静态证据和待确认条件。没有发现时说明检查范围、已运行的测试和未覆盖的联调风险。
