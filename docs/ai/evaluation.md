# 评测 Agent 的微信接入实现

12 组离线用例使用本地 SDK 和 Mockito。前 6 组比较同一小程序登录任务在不同项目声明下的首次交付，后 6 组检查支付和公众号业务行为。需要完整 WxJava 源码、Python 3.9+、JAVA_HOME 指向 JDK 8。执行 boot3 时另需 JAVA17_HOME 指向 JDK 17。运行前让 PATH 使用 JDK 8。

## 已发布版本的兼容性回归

维护者在源码根目录运行 `scripts/ai-docs/check.sh` 生成当前索引后，可单独执行 `python3 -B scripts/ai-docs/check_releases.py`。默认使用仓库的 Maven Wrapper，也可设 `MVN=mvn`。首次运行需要从 Maven 仓库获取指定版本和依赖。脚本只构建临时测试 POM 的 classpath，不读取用户项目或调用微信。

检查会对照本地父 POM 推断值与 Maven 实际解析结果，使用真实 JAR 编译指南。AI docs 工作流会运行这项检查，结果与下方 Agent 首次接入成功率分开统计。

| 场景 | 4.1.0 | 4.8.0 |
|---|---|---|
| 小程序登录、JSAPI 下单、退款申请、退款查询 | 示例可编译 | 示例可编译 |
| [小程序手机号](scenarios/miniapp-phone.md) | 缺少 `getPhoneNumber`，提示核对授权流程 | 缺少双参数重载，提示保留 OpenID 校验 |
| [支付成功回调](scenarios/pay-notify.md) | 提示旧返回类型，替换后重新编译验证 | 示例可编译 |
| [退款结果通知](scenarios/pay-refund-notify.md) | 提示字符串金额，校验并转换为整数分后重新编译验证 | 示例可编译 |

预期不兼容的场景必须产生编译诊断、隐藏未通过的示例并给出对应提示。依赖缺失、JDK 不可用或编译超时都会导致检查失败。

## 小程序登录

| 用例 | 项目声明 | 预期依赖 |
|---|---|---|
| java | 原生 Maven、Java 8 | weixin-java-miniapp |
| boot2 | Spring Boot 2、Java 8 | wx-java-miniapp-spring-boot-starter |
| boot3 | Spring Boot 3、Java 17 | wx-java-miniapp-spring-boot-starter |
| gradle | Gradle、Java 8 | weixin-java-miniapp |
| solon | Solon、Java 8 | wx-java-miniapp-solon-plugin |
| multi | Spring Boot 2、多个小程序 | wx-java-miniapp-multi-spring-boot-starter |

`boot2` 和 `multi` 还要求在 `src/main/resources/application.properties` 写入任务指定的环境变量占位符。验收使用实际 Starter 的属性类及 Spring Boot Binder。单账号检查 AppID 和 Secret，多账号检查 north 和 south 的映射、账号隔离与占位符。漏配、前缀错误、重复属性和串用密钥都会影响评分。

## 支付与公众号

这些任务使用 Maven 和 Java 8。每个目录包含构建文件、任务说明及所需的已有业务组件。验收代码和参考实现由评分器单独维护。

| 用例 | 预期依赖 | 重点验收 |
|---|---|---|
| [pay-jsapi](scenarios/pay-jsapi.md) | weixin-java-pay | 使用本地订单和整数分，校验付款人、通知地址及 JSAPI 返回值 |
| [pay-notify](scenarios/pay-notify.md) | weixin-java-pay | 原始正文、四个请求头、SDK 拒绝、商户和金额核对、重复通知与交易号冲突 |
| [pay-refund](scenarios/pay-refund.md) | weixin-java-pay | 部分退款金额、固定退款单号、查询核对、处理中和重复成功 |
| pay-refund-followup | weixin-java-pay | [查询](scenarios/pay-refund-query.md)只读，[通知](scenarios/pay-refund-notify.md)核对单号、退款额和状态，重复成功只确认一次，两条路径均不得申请退款 |
| [mp-message](scenarios/mp-message.md) | weixin-java-mp | URL 校验、明文签名检查、目标账号、文本回复和非文本消息 |
| [multi-account](scenarios/multi-account.md) | weixin-java-mp | 在同一线程切换公众号，拒绝未知账号，成功及异常路径都清理上下文 |

`multi` 的调用方已选好小程序服务。`multi-account` 要求适配器自行选择并清理公众号账号。

## 运行参考实现

在仓库根目录运行。首次构建需要 Maven 依赖，后续评测不调用微信或模型接口。

```shell
scripts/ai-docs/check.sh
python3 -B scripts/ai-docs/evaluate.py baseline --report target/reference.json
```

baseline 在临时目录生成参考答案并运行验收。通过只表示参考实现满足验收条件。缺少对应 JDK 时该用例标记 not_run，整组不会被报告为通过。

baseline、prepare 和 score 都可以重复指定 `--case` 选择不同用例。例如只评测支付通知和退款时，先验证参考答案，再准备两个独立的空白项目。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-notify --case pay-refund
python3 -B scripts/ai-docs/evaluate.py prepare target/payment-trial --case pay-notify --case pay-refund
```

完成并审阅候选实现后，使用相同的用例范围评分。省略 `--case` 会检查全部 12 组，缺失的目录也会计入结果。

```shell
python3 -B scripts/ai-docs/evaluate.py score target/payment-trial --case pay-notify --case pay-refund --trusted
```

## 测试实际 Agent

1. 生成空白样例目录。命令拒绝覆盖已存在的目录。

```shell
python3 -B scripts/ai-docs/evaluate.py prepare target/wxjava-trial
```

2. 每次只把一个子目录交给待测 Agent，给出同一指令“请按 TASK.md 完成当前项目的微信接入”。不要给它看参考答案。每个模型、提示词或 Skill 版本使用独立的新目录，记录模型版本、文档版本、是否允许联网和首轮结果。
3. 审阅候选 Java 源码后再评分。评分器在临时目录中编译并执行候选代码，**没有进程沙箱**。只对可信代码使用 --trusted。可指定单个用例，省略 --case 时评测全部。

```shell
python3 -B scripts/ai-docs/evaluate.py score target/wxjava-trial --case boot2 --trusted
```

## 比较两次评测

在已有目录中为每次评测指定新的报告文件。以下假设已分别准备、完成并审阅两组相同用例。某一项未通过时，score 先输出报告并返回 1。

```shell
python3 -B scripts/ai-docs/evaluate.py score target/first --trusted --report target/first.json
python3 -B scripts/ai-docs/evaluate.py score target/second --trusted --report target/second.json
python3 -B scripts/ai-docs/evaluate.py compare target/first.json target/second.json
```

比较要求评测类型、SDK 版本和用例集合一致。使用同一版任务和评分器。查看 `passRateDelta`、退步用例 `regressions`、改善用例 `improvements` 和持续失败的 `stillFailing`。即使总通过率持平，任何用例由通过变为失败，compare 也会返回 1。报告不可比时返回 2。工具会复算结果，拒绝把字符串当成布尔值、把布尔值当成计数，以及编译未通过却有行为测试结果等矛盾记录。

报告中的 `rubricVersion` 表示评分规则版本。第 2 版增加了既有账号归属和依赖范围检查。同一 SDK 版本下也可能有不同的评分规则。两份缺少版本字段的旧报告仍可互相比较，旧报告与第 2 版报告不能混用。请保留首轮候选源码，用同一版评分器重新评分，另外保存新报告。

### 定位失败并复测

1. 先看 `scope` 与 `dependencies`，核对允许修改的文件、Java 目标版本及依赖坐标。缺少任务文件或 JDK 时，后续步骤可能尚未执行。
2. 查看失败用例的 `diagnostics[].stage` 和 `next`。编译失败时按文件、行列和 javac 诊断码核对候选适配器。配置失败时核对环境变量映射。行为失败时，若能定位验收源码行，先由评测者确认该断言对应的业务约束，再针对失败路径复测。
3. 评分器仅解析每个失败阶段标准错误开头的 32 KiB，保留已知文件名、位置和固定提示。没有可定位行时检查本地受信任环境。不要将原始异常、测试参数和参考答案交给盲测中的 Agent。
4. 保留首次报告。修复后单独评分失败用例，再以首次相同范围生成新的完整报告，核实其他用例是否退步。

AI docs 工作流在 PR、develop 推送及正式发布时运行参考实现，将 JSON 作为 `wxjava-reference-evaluation` 单独留档。即使参考用例失败，只要生成了报告即可检查失败阶段。CI 不运行外部 Agent 生成的代码。只用独立候选报告衡量 Agent 的首次成功率。

## 指标与边界

- dependencies 比较声明的坐标、版本、依赖范围和 Java 目标。评测项目没有外部容器提供 SDK，Maven 需要默认或 `compile` 范围的直接 JAR 依赖，Gradle 的 Java 项目使用 `implementation` 直接声明。scope 检查约定源文件集合、既有会话组件与任务说明是否保持不变。
- compile 使用评分器提供的产品类路径编译适配器和验收代码，即使编译成功，dependencies 失败仍会判为未通过。behavior 按任务检查实际调用与业务结果。登录验收先建立一个已有账号，检查登录能否为同一 AppID 和 OpenID 找回该账号并签发新会话，防止参数顺序写反后误建账号。空 AppID、空 OpenID 或登录结果缺失时均不得签发会话。
- `configuration` 为配置绑定结果，未要求配置的用例记录 `not_required`。所有适用项都满足才计入 passed。passRate 是通过数除以全部选中用例数。首次成功率使用未修订的第一次评分，修复后的报告另存。未执行和超时需要单独说明。
- 工具不执行候选项目构建脚本，不检查所有构建脚本改动，也不启动 Spring Boot、Solon 或 Gradle。支付和公众号任务模拟 SDK 的验签结果。真实签名和证书、框架装配、数据库事务与并发、微信权限需另行验证。

[只读项目诊断](doctor.md) · [离线业务流程测试](examples/README.md)
