# 评测 Agent 的微信接入实现

默认 12 组离线用例使用本地 SDK 和 Mockito。前 6 组比较同一小程序登录任务在不同项目声明下的首次交付，后 6 组检查支付和公众号业务行为。需要完整 WxJava 源码、Python 3.9+、JAVA_HOME 指向 JDK 8。执行 boot3 时另需 JAVA17_HOME 指向 JDK 17。运行前让 PATH 使用 JDK 8。

## 按需求选择用例

解压离线包后，使用 Python 3.9+ 在包根目录执行以下任一命令。源码根目录也支持相同命令。

```shell
python3 -B scripts/ai-docs/wxjava.py exercises --query '查退款和退款通知'
python3 -B scripts/ai-docs/wxjava.py exercises --scenario mp-oauth --scenario mp-js-sdk
```

第一条命令将两个场景匹配到同一个 `pay-refund-followup` 项目。离线包的每条用例额外返回 `task`，指向包内的任务文件。若返回 `clarify`，先向用户确认 `question`，再用明确的需求重新查询。

在 `--query` 中直接写明项目条件，例如 `Spring Boot 3 Java 17 小程序登录` 会选中 `boot3`。返回的 `constraints` 列出识别出的 Java 目标版本、Maven 或 Gradle、Spring Boot 或 Solon 及其主版本、单账号或多账号。筛选按练习项目声明精确匹配，不推断跨版本兼容性。请核对识别结果，每次描述一组目标环境。

若 `Gradle Spring Boot 3 小程序登录` 返回 `no_exercise`，表示当前没有满足全部条件的练习。SDK 能力请按场景指南核对。可用 `--scenario miniapp-login` 查看全部相关项目，再单独验证目标环境。

已有业务项目时，可让工具读取本地构建声明。以下示例在解压目录中使用随包提供的项目，也可以将 `--project` 换成业务项目目录。

```shell
python3 -B scripts/ai-docs/wxjava.py exercises --project exercises/gradle --query '小程序登录'
python3 -B scripts/ai-docs/wxjava.py exercises --project exercises --build boot3/pom.xml --scenario miniapp-login
```

第一条将 Gradle 的 `1.8` 识别为 Java 8。第二条从多个项目中指定启动模块，选中 `boot3`。省略 `--build` 时如有多个模块，先从返回的 `builds` 中选择。源码的 `evaluate.py catalog` 也支持这两个参数。

工具沿用 `doctor` 的静态分析，不运行构建脚本。请检查 `constraints` 是否完整。小程序登录还会核对已有 Starter 的账号模式。声明与需求冲突时返回 `clarify`。

只为公众号消息回调选题时，若所选模块声明了 `wx.mp.aes-key` 且有匹配的练习，工具会先确认消息模式。配置可能来自未启用的环境，需核对部署配置和公众号后台。确认后用 `--query 'Java 8 Maven 公众号安全模式接收文本消息'` 选择加密任务，或用 `--query '公众号明文回调'` 选择明文任务。若明确选明文但项目声明了密钥，先查看 `notes`，保留其他环境所需的配置。未限定场景时仍列出全部匹配的练习。

`sdkVersion` 是练习源码版本。使用 `--project` 时，`projectSdk` 单独记录项目的版本和依据。未发现声明（`not_declared`）时仍可为新项目选题。构建声明（`declared`）不等于最终解析结果，有依赖清单时优先读取原始 JAR 的 Maven 坐标（`classpath`）。

```shell
python3 -B scripts/ai-docs/wxjava.py exercises --project /absolute/app \
  --classpath-file /absolute/app/target/wxjava-classpath.txt --query '小程序登录'
```

若目标产品已有依赖，`projectArtifacts` 列出筛选依据。例如已有 `weixin-java-miniapp` 的项目只匹配使用该原生 SDK 的小程序练习，仍可独立选择公众号练习。Starter 或 Solon 插件与其传递引入的原生 SDK 同时存在时，以 Starter 或插件为准。检测到同一产品的多种自动装配组件时，先确认实际使用哪一种。若 `no_exercise`，请保留原有依赖，按接入指南单独验证。

请提供所选模块的完整依赖清单。版本无法确定、与练习不一致（包括 `.B` 差异），或清单缺少已声明的 SDK、包含重复 SDK 类时，工具返回 `clarify` 和空用例列表。不要为运行练习修改业务项目版本。可改用同版练习，或按[接入方案](onboarding.md#生成接入方案)用实际 JAR 编译示例。选题本身不验证接口兼容性。

使用离线 ZIP 时，打开 `exercises/README.md` 按场景选择任务，或读取 `exercises/catalog.json` 的 `cases`。复制整个用例目录（例如 `exercises/boot2-web`）到空的 `target/web-trial/` 下，让 Agent 从 `boot2-web/TASK.md` 开始。选择和复制任务无需 Python、JDK 或联网。盲测时只交付选中的项目，另行约定允许查阅的资料。

评分时使用与包内 `manifest.json` 对应的完整源码，向 `score` 传入用例目录的父目录。练习与该源码的 `prepare --all` 输出一致，使用 `sourcePom` 版本，即使正式标签省略了 `.B` 也请保留任务指定版本。ZIP 不包含评分器、参考答案或构建依赖。

在 WxJava 源码根目录运行 `catalog`。它只读取场景和评测定义，无需 JDK。省略筛选条件可列出全部用例和指南。已有接入计划时，直接传入计划中的场景 ID。

```shell
python3 -B scripts/ai-docs/evaluate.py catalog --query '查退款和退款通知'
python3 -B scripts/ai-docs/evaluate.py catalog --scenario mp-oauth --scenario mp-js-sdk
```

- 第一条返回一个 `pay-refund-followup`，同时验收退款查询和通知。将选中的 `cases[].case` 作为 `--case` 传给 `baseline`、`prepare` 和 `score`。多个用例分别传参，同一用例只传一次。
- 第二条返回 `matched`，可分别验收公众号网页授权和 JS-SDK 签名。若其他组合返回 `partial`，对 `hasExercise` 为 false 的场景按对应指南单独验收。
- `matched` 表示每个识别出的场景都有关联练习。按用例的 `scenarios` 核对实际任务范围，再按 Java 版本、构建工具和依赖选择。多个独立练习通过也不能证明跨场景流程已联通。`default` 标识默认集，`configuration` 和 `candidateTests` 分别表示评分器是否检查配置、运行交付的测试。
- `clarify` 时先询问返回的 `question`。`no_match` 表示未识别需求，`no_exercise` 表示已识别场景但没有对应练习。三种情况下都不要自动调用不带 `--case` 的评测命令，否则会执行默认集。

## 已发布版本的兼容性回归

维护者在源码根目录运行 `scripts/ai-docs/check.sh` 生成当前索引后，可单独执行 `python3 -B scripts/ai-docs/check_releases.py`。默认使用仓库的 Maven Wrapper，也可设 `MVN=mvn`。首次运行需要从 Maven 仓库获取指定版本和依赖。脚本只构建临时测试 POM 的 classpath，不读取用户项目或调用微信。

检查会对照本地父 POM 推断值与 Maven 实际解析结果，使用真实 JAR 编译指南。4.1.0 用例的父项目使用固定版本，4.8.0 用例使用 `${revision}${sha1}${changelist}`。两组都由父项目管理依赖，小程序、公众号和企业微信 SDK 取 `${wx.version}`，支付 SDK 取子模块的 `${project.version}`。AI docs 工作流会运行这项检查，结果与下方 Agent 首次接入成功率分开统计。

脚本按[能力索引](capabilities.json)验证全部 42 个场景，共 80 组场景与版本组合。每组都要选对场景、复用预期依赖并识别实际版本。新增模块未指定验证版本时，覆盖检查会失败。

下表列出小程序、公众号、企业微信和支付四个 SDK 模块下的 34 个场景。

| 场景 | 4.1.0 | 4.8.0 |
|---|---|---|
| 小程序登录、JSAPI 下单、支付查单、退款申请、退款查询 | 示例可编译 | 示例可编译 |
| [公众号网页授权](scenarios/mp-oauth.md)、[网站扫码登录](scenarios/website-login.md)、[企业微信网页授权](scenarios/cp-oauth.md) | 示例可编译 | 示例可编译 |
| [企业微信应用消息](scenarios/cp-message.md) | 发送示例可编译，缺少未许可成员的读取方法 | 发送示例可编译 |
| [小程序订阅消息](scenarios/miniapp-subscribe.md)、[公众号模板消息](scenarios/mp-template.md) | 示例可编译 | 示例可编译 |
| [公众号订阅通知](scenarios/mp-subscribe.md) | `send` 返回 `void`，调整后重新编译验证 | `send` 返回消息 ID，示例可编译 |
| [小程序手机号](scenarios/miniapp-phone.md) | 缺少 `getPhoneNumber`，提示核对授权流程 | 缺少双参数重载，提示保留 OpenID 校验 |
| [小程序码](scenarios/miniapp-code.md) | 缺少指定页面校验和环境的八参数重载 | 示例可编译 |
| [小程序文本审核](scenarios/miniapp-content.md) | 缺少请求对象和审核建议 | 示例可编译 |
| [新版商家转账](scenarios/pay-transfer.md)、[V3 交易账单](scenarios/pay-bill.md) | 缺少对应调用链 | 示例可编译 |
| [只读分账查询](scenarios/pay-profit-sharing-query.md) | 缺少普通商户双参数 `profitSharingQueryV3` | 示例可编译 |
| [支付成功回调](scenarios/pay-notify.md) | 提示旧返回类型，替换后重新编译验证 | 示例可编译 |
| [退款结果通知](scenarios/pay-refund-notify.md) | 提示字符串金额，校验并转换为整数分后重新编译验证 | 示例可编译 |
| 其余 14 项，包括小程序物流、公众号消息和菜单、企业微信通讯录和其他支付渠道 | 示例可编译 | 示例可编译 |

其余 8 个场景分别用只声明一个直接依赖的临时工程验证，避免已有 SDK 掩盖传递依赖缺失。

| 直接依赖 | 验证版本 | 预期结果 |
|---|---|---|
| `weixin-java-open` | 4.1.0、4.8.0 | [平台授权](scenarios/open-authorize.md)和[代公众号读取菜单](scenarios/open-mp.md)均可编译。[代小程序生成码](scenarios/open-miniapp.md)在 4.1.0 缺少八参数重载，在 4.8.0 可编译 |
| `wx-java-miniapp-multi-spring-boot-starter` | 4.8.0、4.8.7.B | [多租户登录](scenarios/multi-tenant.md)均可编译。组合绑定手机号时，4.8.0 缺少带 OpenID 的重载，只保留登录示例。4.8.7.B 两步均可编译，组合导出使用多账号手机号模板 |
| `weixin-java-store` | 4.8.7.B | 商品、订单、发货和售后四个示例均可编译 |

预期不兼容的场景必须产生编译诊断、隐藏未通过的示例并给出对应提示。依赖缺失、JDK 不可用或编译超时都会导致检查失败。

手机号场景还会验证独立工程导出。4.1.0、4.8.0 的小程序 SDK 及 4.8.0 的多账号 Starter 必须拦下不兼容的手机号组合，并保留登录工程的导出能力。4.8.7.B 的多账号组合和仅含手机号的多账号工程必须能按实际 JAR 自动选择版本。

另用同一份 JAR 对[登录和手机号绑定组合方案](onboarding.md#小程序登录与旧版手机号接口)分别执行签名检查和编译预检。两步应共用一份小程序依赖，保留登录示例并只隐藏不兼容的手机号示例。仅查签名时两个步骤均标记为未编译，启用预检后应分别得到编译成功和失败结果。

4.1.0 的三个通知用例还会取出[公众号订阅通知](onboarding.md#旧版公众号订阅通知)和[支付及退款通知](onboarding.md#旧版支付和退款通知)的适配代码，与仓库内的[模拟通知测试](../../scripts/ai-docs/evaluation/LegacyNotifyAcceptance.java)一起编译并运行。公众号用例验证收件人、模板字段和异常传递。支付用例验证正文和四个请求头原样传递，拒绝空值、非整数、非正数和超出整数范围的退款额。用户项目的 `plan --verify` 只编译示例。

## 场景配置与环境变量回归

运行 `scripts/ai-docs/check.sh` 时，集成测试会遍历[能力索引](capabilities.json)，将各场景的 Starter 示例 YAML 与[交付清单](onboarding.md#生成交付清单)中的配置键、示例变量和可选标记逐项比对。提供业务模板的场景还要核对导出的占位符。可以单独离线重跑。

```shell
PYTHONPATH=scripts/ai-docs python3 -B -m unittest test_integration.IntegrationTests.test_catalog_starter_placeholders
```

测试在临时 Spring Boot 项目中先检查原始配置，再将同一产品的必填占位符依次错移一位，要求 `configurationChecks` 标出对应的每个键。原生初始化场景检查清单不会列出 Starter 变量，多租户场景核对账号占位符。实际配置绑定由 Spring Boot 测试另行验证。

## 独立 Maven 工程回归

索引生成后执行 `python3 -B scripts/ai-docs/check_standalone.py`。设置 `JAVA_HOME` 和 `JAVA17_HOME`，默认使用 Maven Wrapper，也可设 `MVN=mvn`。脚本用 WxJava 4.8.7.B 分别验证 Spring Boot 2 和 3，每个版本各用 TestNG 和 JUnit 5 验证。每组分别导出单账号和多租户工程，检查实际 JAR、Java 字节码目标和接入检查结果。

- 单账号工程运行各场景的 MockMvc 测试，并验证[企业微信登录到应用消息发送](templates/flows/CpOauthMessageTest.java)和[小程序登录到手机号绑定](templates/flows/MiniappLoginPhoneTest.java)。
- 同时导出两个回调时，另跑 [PaymentEventIsolationTest](templates/flows/PaymentEventIsolationTest.java) 的 4 项共享事件表测试。组合检查在支付步骤核对 `review.eventIsolationTest`。两种回调服务任一更新都会使该报告过期。该测试不调用发送服务，也不计入单条回调与发送渠道的独立工程。
- 支付、退款回调分别与[小程序订阅消息](workflows.md#商户回调后向用户发送消息)、[公众号模板消息和订阅通知](workflows.md#支付或退款回调后发送公众号消息)、[企业微信应用消息](workflows.md#支付成功后发送企业微信通知)和[群机器人提醒](workflows.md#商户回调后的企业微信群提醒)组合。共 10 种组合，每种 4 个测试，分别核对 Surefire 报告与 `review.flowTest`。
- 多租户登录与手机号绑定包含 6 个独立接口测试和 4 个[跨租户流程测试](templates/flows/MultiTenantLoginPhoneTest.java)。

第三个工程用 `--miniapp-mode multi` 单独导出手机号接口，运行 3 个 MockMvc 测试。脚本再用 Maven 导出的测试 classpath 自动选择 SDK 版本、账号模式和测试框架，逐文件对比两次导出的内容，并分别[预检三个工程](templates/README.md#用业务项目的依赖预检)。已有缓存时加 `--offline`，只验证一种框架时加 `--test-framework junit5` 或 `--test-framework testng`。应用项目的依赖、构建及运行时行为需要独立验证。

三个工程还会各执行一次[真实 Starter 装配测试](templates/README.md#验证真实-starter-装配)。脚本按测试类读取 Surefire XML，确认每组的单场景 MockMvc 用例、跨场景用例与启动用例均已通过，并核对接入审查能定位启动结果。每组还会使用 `--java-package com.shop.wechat` 导出支付回调、退款回调和小程序订阅消息，运行 22 个测试，核对编译预检、装配、两条发送流程和共享事件表的报告。另导出仅含单个产品的工程，四组分别验证小程序、公众号、支付和企业微信，避免依赖其他产品间接引入的类。

另用 4.8.7.B、Spring Boot 2 和 TestNG 分别验证 Native、H5 和 APP 下单与查单、通知的组合，检查未导出 JSAPI 时也能绑定支付通知地址。

另用 4.8.0、Spring Boot 2 和 TestNG 分别验证 [JSAPI 调起字段与异常响应](scenarios/pay-jsapi.md#调起支付的-http-响应)、[APP 支付响应键名](scenarios/pay-app.md#移动端响应)、小程序多租户模板、[公众号订阅通知](scenarios/mp-subscribe.md)与[公众号模板消息](scenarios/mp-template.md)、企业微信网页登录与应用消息模板，覆盖旧版 `Integer` 应用 ID、缺失应用 ID 和 Starter 配置绑定。4.1.0 在兼容性回归中只验证 SDK 指南，不要求解析同版企业微信 Starter。

默认和 TestNG 模式还会分别用 Boot 2、Boot 3 加载小程序登录与公众号消息的组合模板，接入评测项目的会话组件。除验证实际 HTTP 客户端、AppID 和两个 Controller 的装配外，还从 Maven 单独导出运行时清单，检查接入规划对两个客户端的判断。测试不监听端口或请求微信。

### 逐个运行独立工程

需要确认一个场景在没有其他模块补充依赖的情况下也能运行时，使用 `--isolated`。在已生成方法索引的仓库根目录运行。每个场景导出到新的临时目录，使用独立 POM、`com.shop.wechat` 包名和固定的 WxJava 4.8.7.B。脚本只运行仓库模板，不运行用户项目或 Agent 提交的代码。

```shell
python3 -B scripts/ai-docs/check_standalone.py --isolated --java-target 8 --test-framework testng --report target/isolated-8-testng.jsonl
python3 -B scripts/ai-docs/check_standalone.py --isolated --java-target 17 --test-framework junit5 --case mp-menu --case http-proxy
```

- `--case` 可多次指定，每次只选一个场景。同时省略 `--case` 和 `--flow` 时逐个运行全部单场景。
- `--java-target 8` 使用 `JAVA_HOME`，`--java-target 17` 使用 `JAVA17_HOME`。省略目标或测试框架时分别遍历两个选项。全部省略时，每个场景会运行四次。已有 Maven 缓存时可加 `--offline`。
- 每轮检查实际依赖、自动选择版本后的导出内容、编译预检、字节码目标、Surefire 测试数量和接入审查结果。Spring MVC 模板还要求 Starter 装配测试执行一次。原生配置模板不引入 Spring Boot。
- `--report` 指向已有目录下的新文件，每完成一项写入一行 JSON。用 `scenario`、`javaTarget`、`testFramework` 定位组合。成功行含测试数量，失败行含异常类别，详细原因查对应的控制台输出。单项失败后继续其他场景，最终以非零状态退出。中断时未写入的组合仍待验证。复跑时换用新文件名，保留原始记录。

#### 在 CI 中定位独立工程失败

[AI docs 工作流](../../.github/workflows/ai-docs-check.yml)在合并工程检查通过后，额外构建下列 5 个独立工程。这样可以发现单独导出时缺少依赖、配置或测试文件的问题。该抽查不代表全部场景的回归结果。

| 报告文件名前缀 | 环境 | 独立工程 |
| --- | --- | --- |
| `flows-8-testng` | Java 8、TestNG | 多租户登录后绑定手机号、退款回调后发送公众号订阅通知、支付和退款回调后发送企业微信群机器人消息 |
| `cases-17-junit5` | Java 17、JUnit 5 | 小程序登录、原生 Java 用 Redis 共享公众号令牌 |

下载构件 `wxjava-isolated-evaluation`，查看同名前缀的 `.jsonl` 构建记录和 `.json` 严格核对结果。第一组失败后仍会尝试第二组，任一组构建或核对失败都会使该步骤失败。按 [核对独立工程报告](#核对独立工程报告) 中的 `issues[].retry` 单独复测。若步骤在写出记录前中断，请查看工作流日志。

### 逐条验证组合流程

用 `--isolated --flow all` 检查每条流程是否能只靠所需的两个或三个场景完成接入。脚本从[组合清单](../../scripts/ai-docs/templates.py)读取自然语言需求，先检查规划返回的步骤顺序和每一步的 `template.scenarios`，再用规划结果导出新工程。测试后按实际 classpath 再次规划，核对每个触发步骤的 `review.flowTest`。同时接入两个回调时，还要核对支付步骤的 `review.eventIsolationTest`。只接两个回调时仅核对后者。每个组合测试类都须匹配参考源码并通过 4 个方法。规划只返回澄清问题或导出建议不完整时，该流程失败，跳过这次 Maven 构建并继续下一条。

```shell
python3 -B scripts/ai-docs/check_standalone.py --isolated --flow all \
  --java-target 8 --test-framework testng --report target/flows-8-testng.jsonl
python3 -B scripts/ai-docs/check_standalone.py --isolated \
  --flow miniapp-login+miniapp-phone --flow pay-notify+pay-refund-notify+cp-robot \
  --java-target 17 --test-framework junit5 --report target/flows-selected.jsonl
```

- `--flow` 用 `+` 连接两个或三个场景 ID，按 `--help` 列出的顺序传入。可重复指定不同流程，不能与 `--case` 混用。`all` 只能单独使用。
- 目前包含退款申请超时后的对账与通知恢复、已有退款的查询与通知存储、已有订单只读查单与通知入账、复用已有 OpenID 下单支付、公众号网页授权后下单支付、小程序登录后下单支付、单账号和多租户小程序登录后绑定手机号、企业微信登录后发送应用消息、支付和退款回调共用事件表，以及 10 种单回调与消息组合、5 种双回调与消息组合。指定一个 Java 目标和一种测试框架跑全部流程应得到 25 行，两个选项都省略时应得到 100 行。
- 组合报告用 `flow` 和有序的 `scenarios` 标识流程。两步流程保留单个类名 `flowTest`，例如 `pay-jsapi+pay-notify` 记录 `BoundCheckoutTest`，`pay-order-query+pay-notify` 记录 `PaymentStatusTest`，`pay-refund+pay-refund-notify` 记录 `RefundRecoveryTest`，`pay-refund-query+pay-refund-notify` 记录 `RefundStatusTest`。三步流程使用 `flowTests` 数组。公众号收款记录 `MpCheckoutTest`，小程序收款记录 `MiniappCheckoutTest`，双回调消息流程依次记录事件隔离、支付后发送、退款后发送三个测试类名。用 `flow`、`javaTarget` 和 `testFramework` 核对每一项。成功行的 `tests` 包括各入口的单独测试、组合测试和 Starter 装配测试。重跑时可把失败行的 `flow` 原样传给 `--flow`，另选报告文件。

### 核对独立工程报告

在仓库根目录用 `--audit` 读取一份或多份 JSON Lines 报告。核对过程不执行 Maven，不需要配置 JDK，也不写入报告。沿用生成报告时的 `--case` 或 `--flow`、`--java-target` 和 `--test-framework` 来指定预期范围，不能同时使用 `--report`。

```shell
python3 -B scripts/ai-docs/check_standalone.py --isolated --java-target 8 --test-framework testng \
  --audit target/isolated-8-testng.jsonl
python3 -B scripts/ai-docs/check_standalone.py --isolated --flow all --java-target 8 --test-framework testng \
  --require-current --audit target/flows-8-testng.jsonl
```

省略 Java 目标和框架会要求两种目标与两种框架的全部组合。可在 `--audit` 后依次列出分批生成的文件。只合并同一代码版本、范围互不重叠的原始报告。

新报告为每条通过记录写入 `exportSha256`。运行器在 Maven 启动前读取独立工程中的文件，按相对路径排序，将路径、UTF-8 文本、SDK 版本、Java 目标及测试框架一起计算摘要。核对时从当前仓库重新生成相同选择的导出内容。即使测试数量没变，源码、测试、配置、POM 或文件路径变化也会触发 `stale`，需重新构建。

核对组合报告时，工具还会用当前仓库登记的自然语言需求重新规划一次。小程序和公众号收款流程直接从中文需求识别商户协议、退款和分账选择，评测不预填向导答案。同一流程的不同 Java 目标和测试框架共用这次结果。即使导出文件未变，如果规划变为追问、步骤缺失或顺序错误、某一步的 `template.scenarios` 不完整，相关通过记录也会标为 `routing`，不计入通过数。先执行 `issues[].replay` 中的命令复现[流程需求](../../scripts/ai-docs/check_standalone.py)，修正后按 `retry` 重新构建。此检查不读取业务项目，也不重跑 Maven。

建议在 CI 中使用 `--require-current`。旧报告缺少摘要，默认仍按原规则核对，`legacy` 统计其中唯一且通过其他检查的记录数。严格模式将这些记录列为 `unverified`，不计入通过数。两种模式都会拒绝格式错误或不匹配的摘要。

- 退出码 0 表示预期项各有一条通过记录，SDK 版本、组合顺序、测试类和测试数量与当前模板一致。查看 JSON 的 `expected`、`passed` 和 `tests`。测试总数仅统计唯一通过的项。
- 退出码 1 时，`issues` 标记 `missing`、`duplicate`、`failed`、`stale`、`routing` 或 `unverified`。先排除输入文件重复，再按 `retry` 复测。可在复测命令后追加 `--report` 和新文件名。重复项不会按最后一行覆盖，已有失败记录时请分别保留首次结果和复测结果。
- `invalidRows` 用从 1 开始的输入文件序号和行号定位残缺 JSON、范围外记录、SDK 版本不符等问题。无效行不计入通过数，即使其他行覆盖全部预期项也会返回 1。退出码 2 表示参数或文件读取错误。

摘要只覆盖导出工程和指定构建参数，无法证明报告来源、实际 JDK、依赖包内容或执行时间。请保留构建日志和对应提交号。评估实际 Agent 的交付质量请使用[实测流程](#测试实际-agent)。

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

编译和运行时，`boot2`、`boot2-web` 只加载单账号 Starter，`multi`、`multi-tenant` 只加载多账号 Starter。即便构建文件里的坐标正确，导入另一种 Starter 独有的类仍会导致 `compile` 失败。请根据诊断中的文件和行号修正导入及调用，保留任务要求的账号模式。评分器使用预先构建的类路径，实际项目仍需单独运行构建和测试。

## 小程序多租户登录

默认用例 `multi` 已由调用方选好服务。要评测 Agent 能否根据可信租户选择服务、隔离业务会话并清理线程上下文，单独运行 `multi-tenant`。这是 [Java 8 适配器任务](../../scripts/ai-docs/evaluation/TenantLogin.md)，项目已包含 [TenantSessions](../../scripts/ai-docs/evaluation/TenantSessions.java) 和 Spring Boot 2 依赖。

```sh
python3 -B scripts/ai-docs/evaluate.py baseline --case multi-tenant
python3 -B scripts/ai-docs/evaluate.py prepare target/tenant-trial --case multi-tenant
```

将生成的 `target/tenant-trial/multi-tenant` 目录交给 Agent。按[实测流程](#测试实际-agent)审阅源码，再用相同用例评分。配置检查通过 Spring Boot Binder 核对两个租户的环境变量映射。[行为验收](../../scripts/ai-docs/evaluation/TenantLoginAcceptance.java)分别运行隔离和共享两种服务实现，模拟两个应用返回相同 OpenID，验证兑换时所选账号、兑换次数、会话归属，以及无效输入、SDK 和业务异常后的线程清理。需要验证 HTTP 入口和 Starter 启动时，另运行[多租户模板测试](templates/README.md#小程序多租户登录)。

## 小程序登录后绑定手机号

`miniapp-login-phone` 要求 Agent 在 Java 8 Maven 项目中复用已有的 [Bindings](../../scripts/ai-docs/evaluation/Bindings.java) 组件，按[任务说明](../../scripts/ai-docs/evaluation/Identity.md)完成登录和手机号绑定。将生成的 `target/identity-trial/miniapp-login-phone` 交给 Agent。交付后先审阅代码，再按[实测流程](#测试实际-agent)使用相同的用例名评分。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case miniapp-login-phone
python3 -B scripts/ai-docs/evaluate.py prepare target/identity-trial --case miniapp-login-phone
```

验收在本地使用 `WxMaUserServiceImpl`，模拟登录兑换和手机号请求，核对发送给 SDK 的两种授权码以及手机号请求中的 `openid`。检查跨应用会话和失效会话不会发起请求，授权期间会话失效时写入失败。另测号码冲突、重复确认、前导零、区号区分和错误传播。真实项目仍需按[组合流程](workflows.md#小程序登录后绑定手机号)验证登录态、用户授权和持久化事务。

## 小程序物流助手查轨迹

`miniapp-logistics` 使用 Java 8 和 Maven。把生成的 `target/parcel-trial/miniapp-logistics` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/Tracking.md)复用 [Parcels](../../scripts/ai-docs/evaluation/Parcels.java) 查询已绑定 OpenID 的包裹。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case miniapp-logistics
python3 -B scripts/ai-docs/evaluate.py prepare target/parcel-trial --case miniapp-logistics
```

验收用真实 `WxMaExpressServiceImpl` 生成请求并解析模拟响应，检查买家与包裹归属、物流助手订单号、运单匹配、节点顺序及时间精度。审阅交付后按[实测流程](#测试实际-agent)用相同用例名评分。CI 保存参考报告 `target/wxjava-reference-miniapp-logistics.json`。未绑定 OpenID 的运单需按[物流指南](scenarios/miniapp-logistics.md)另行验收。

## 小程序文本内容安全

用 `miniapp-content` 验证 Java 8 Maven 项目中的发布前审核。仅把生成的 `target/content-trial/miniapp-content` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/Moderation.md)复用 [Drafts](../../scripts/ai-docs/evaluation/Drafts.java)。练习只允许业务场景 1 和 2，实际项目按内容类型选择。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case miniapp-content
python3 -B scripts/ai-docs/evaluate.py prepare target/content-trial --case miniapp-content
```

验收用真实 `WxMaSecurityServiceImpl` 处理模拟响应，核对请求对象、会话归属、审核总评和草稿版本。另用模拟服务覆盖空响应及缺失错误码。审阅源码后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-miniapp-content.json`。上线前按[审核指南](scenarios/miniapp-content.md)验证持久化和审核流程。

## 生成小程序码

`miniapp-code` 使用 Java 8 和 Maven。只把生成的 `target/code-trial/miniapp-code` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/MiniCode.md)复用 [CodeStore](../../scripts/ai-docs/evaluation/CodeStore.java)。练习中的业务链接只使用英文字母、数字、下划线和短横线作为标识，实际应用可按[接入指南](scenarios/miniapp-code.md)核对支持的字符。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case miniapp-code
python3 -B scripts/ai-docs/evaluate.py prepare target/code-trial --case miniapp-code
```

验收用真实 `WxMaQrcodeServiceImpl` 生成请求，在 `WxMaService.execute` 处模拟响应。检查链接授权、页面和 scene、正式版参数、缓存隔离、空结果及异常后的重新请求。审阅源码后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-miniapp-code.json`。离线返回的是模拟字节，实际扫码和页面访问权限仍需联调。

## 公众号菜单管理

`mp-menu` 使用 Java 8 和 Maven。把生成的 `target/menu-trial/mp-menu` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/MenuRelease.md)复用 [MenuChanges](../../scripts/ai-docs/evaluation/MenuChanges.java) 实现普通菜单预览和发布。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case mp-menu
python3 -B scripts/ai-docs/evaluate.py prepare target/menu-trial --case mp-menu
```

验收使用真实 `WxMpMenuServiceImpl` 和模拟响应，检查管理员确认、旧菜单备份、首次发布、普通菜单创建返回空值及回读结果。审阅交付后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-mp-menu.json`。上线前按[菜单指南](scenarios/mp-menu.md)核对真实路由、持久化和变更恢复。

## 公众号用户标签

将生成的 `target/tag-trial/mp-tags` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/Tagging.md)复用 [TagJobs](../../scripts/ai-docs/evaluation/TagJobs.java)。该 Java 8 Maven 项目只处理已有标签。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case mp-tags
python3 -B scripts/ai-docs/evaluate.py prepare target/tag-trial --case mp-tags
```

验收用真实 `WxMpUserTagServiceImpl` 组装请求并解析模拟错误码，核对账号归属、去重顺序、分批确认和重新调度。另用模拟服务验证返回 false、超时及本地写入失败。审阅交付后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-mp-tags.json`。上线前按[标签指南](scenarios/mp-tags.md)验证任务串行执行、持久化和失败补偿。

## 新版商家转账

将生成的 Java 8 Maven 项目 `target/transfer-trial/pay-transfer` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/MerchantTransfer.md)复用 [PayoutLedger](../../scripts/ai-docs/evaluation/PayoutLedger.java) 提交和查询已审批转账。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-transfer
python3 -B scripts/ai-docs/evaluate.py prepare target/transfer-trial --case pay-transfer
```

验收使用真实 `TransferServiceImpl` 和模拟支付服务，检查序列化请求、超时后的原单查询、收款方及金额匹配和并发去重。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-pay-transfer.json`。实际账本的事务要求见[接入指南](scenarios/pay-transfer.md)。

## V3 交易账单下载

将生成的 Java 8 Maven 项目 `target/bill-trial/pay-bill` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/TradeBill.md)接入已有的 [BillImports](../../scripts/ai-docs/evaluation/BillImports.java)。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-bill
python3 -B scripts/ai-docs/evaluate.py prepare target/bill-trial --case pay-bill
```

验收模拟支付服务和分段下载流，以临时目录检查摘要校验、文件清理及按商户去重。测试组件仅用小样本比对字节。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-pay-bill.json`。业务事务与客户端限制见[接入指南](scenarios/pay-bill.md)。

## 共享 Redis 公众号令牌

将生成的 Java 8 Maven 项目 `target/redis-trial/shared-redis` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/SharedTokens.md)复用 [MpAccount](../../scripts/ai-docs/evaluation/MpAccount.java) 和应用提供的 Redis 适配器。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case shared-redis
python3 -B scripts/ai-docs/evaluate.py prepare target/redis-trial --case shared-redis
```

验收使用真实 `WxMpRedisConfigImpl` 和内存模拟存储，检查令牌、票据、手动失效及刷新锁的共享与隔离。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-shared-redis.json`。Starter 设置和部署验证见[接入指南](scenarios/shared-redis.md)。

## 公众号 HTTP 正向代理

将生成的 Java 8 Maven 项目 `target/proxy-trial/http-proxy` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/MpProxy.md)复用 [ProxySettings](../../scripts/ai-docs/evaluation/ProxySettings.java) 和已有公众号配置。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case http-proxy
python3 -B scripts/ai-docs/evaluate.py prepare target/proxy-trial --case http-proxy
```

验收使用真实 `WxMpServiceImpl` 和 GET 执行器，通过模拟 HTTP 客户端捕获请求，检查代理、初始化顺序和原配置保留情况。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-http-proxy.json`。Starter 配置见[接入指南](scenarios/http-proxy.md)。

## 第三方平台授权

将生成的 Java 8 Maven 项目 `target/auth-trial/open-authorize` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/PlatformAuth.md)复用 [TenantApprovals](../../scripts/ai-docs/evaluation/TenantApprovals.java) 管理租户授权关联。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case open-authorize
python3 -B scripts/ai-docs/evaluate.py prepare target/auth-trial --case open-authorize
```

验收使用真实 `WxOpenComponentServiceImpl` 和模拟网络响应，检查回调编码、一次性关联、权限集合及绑定冲突。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-open-authorize.json`。生产环境的事件处理和凭据存储见[接入指南](scenarios/open-authorize.md)。

## 代小程序生成小程序码

将 Java 8 Maven 项目 `target/code-trial/open-miniapp` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/DelegatedCode.md)复用 [CodeGrants](../../scripts/ai-docs/evaluation/CodeGrants.java) 中的业务链接和缓存。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case open-miniapp
python3 -B scripts/ai-docs/evaluate.py prepare target/code-trial --case open-miniapp
```

验收使用真实 `WxMaQrcodeServiceImpl` 和模拟网络响应，检查授权方选择、正式版参数、命中缓存前的授权及写入时的版本复核。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-open-miniapp.json`。业务存储约定及旧版本限制见[接入指南](scenarios/open-miniapp.md)。

## 代公众号读取菜单

将生成的 Java 8 Maven 项目 `target/menu-trial/open-mp` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/DelegatedMenu.md)复用 [MenuAccess](../../scripts/ai-docs/evaluation/MenuAccess.java) 核验租户绑定及菜单权限。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case open-mp
python3 -B scripts/ai-docs/evaluate.py prepare target/menu-trial --case open-mp
```

验收使用真实 `WxMpMenuServiceImpl` 和模拟响应，检查授权方切换、查询期间撤权或重新授权、个性化菜单、空菜单和异常传播。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-open-mp.json`。实际授权记录的版本管理见[接入指南](scenarios/open-mp.md)。

## 公众号 JS-SDK 签名

把生成的 Java 8 Maven 项目 `target/page-trial/mp-js-sdk` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/PageSign.md)复用 [PageConfig](../../scripts/ai-docs/evaluation/PageConfig.java) 中的账号域名映射和返回字段。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case mp-js-sdk
python3 -B scripts/ai-docs/evaluate.py prepare target/page-trial --case mp-js-sdk
```

验收通过模拟 `WxMpService` 检查账号、地址校验、原始查询串、签名结果和异常传播。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-mp-js-sdk.json`。实际页面接入见[签名指南](scenarios/mp-js-sdk.md)。

## 公众号网页授权登录

`mp-oauth` 是独立的 Java 8 Maven 评测，不改变默认 12 组任务。先运行参考实现，再将生成的 `target/mp-trial/mp-oauth` 目录交给 Agent。按[任务说明](../../scripts/ai-docs/evaluation/MpLogin.md)复用现有的 [BrowserSessions](../../scripts/ai-docs/evaluation/BrowserSessions.java)，审阅交付源码后按[实测流程](#测试实际-agent)使用同一用例名评分。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case mp-oauth
python3 -B scripts/ai-docs/evaluate.py prepare target/mp-trial --case mp-oauth
```

验收用真实 `WxMpOAuth2ServiceImpl` 生成带查询参数的回调授权地址，模拟令牌兑换。检查静默授权范围、同一浏览器多标签页、跨公众号和跨浏览器回调、过期与重放、兑换前消费 state、OpenID 绑定及业务拒绝登录。CI 保存参考报告 `target/wxjava-reference-mp-oauth.json`。练习用内存模拟状态存储，真实项目仍需按[登录指南](scenarios/mp-oauth.md)验证授权域名、共享存储和会话轮换。

## 网站扫码登录

电脑网站使用 `website-login`。微信内的公众号网页使用 `mp-oauth`。两者都依赖 `weixin-java-mp`，入口和应用身份不同。可以一起运行参考实现，确保评测能区分两种登录方式。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case website-login --case mp-oauth
python3 -B scripts/ai-docs/evaluate.py prepare target/website-trial --case website-login
```

把 `target/website-trial/website-login` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/WebsiteLogin.md)复用 `BrowserSessions`。审阅交付源码后按[实测流程](#测试实际-agent)用 `--case website-login` 评分。

验收调用 SDK 的 `buildQrConnectUrl` 生成扫码地址，核对网站应用、`snsapi_login` 和带查询参数的回调地址。模拟令牌兑换，检查跨应用、跨浏览器、过期与重复回调，以及空身份和业务拒绝登录。CI 保存参考报告 `target/wxjava-reference-website-login.json`。真实项目还需按[网站登录指南](scenarios/website-login.md)核对网站应用配置和实际扫码回跳。

## 微信小店商品比价

把生成的 Java 8 Maven 项目 `target/product-trial/store-product` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/ShopProduct.md)复用 [CatalogItems](../../scripts/ai-docs/evaluation/CatalogItems.java) 查询已授权的商品映射。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case store-product
python3 -B scripts/ai-docs/evaluate.py prepare target/product-trial --case store-product
```

验收使用真实 `WxStoreProductServiceImpl` 和模拟响应，检查大编号传递、线上与草稿快照归属、SKU 乱序与重复、分单位价差及缺失数据。按[实测流程](#测试实际-agent)评分。CI 保存参考报告 `target/wxjava-reference-store-product.json`。业务示例见[商品管理指南](scenarios/store-product.md)。

## 微信小店售后查询

`store-after-sale` 使用 Java 8 和 Maven。把生成的 `target/after-trial/store-after-sale` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/SaleReview.md)复用 [Cases](../../scripts/ai-docs/evaluation/Cases.java) 更新售后快照。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case store-after-sale
python3 -B scripts/ai-docs/evaluate.py prepare target/after-trial --case store-after-sale
```

验收使用真实 `WxStoreAfterSaleServiceImpl` 和模拟响应，检查原订单与售后单归属、类型和状态接口值、未知值转人工核查及并发更新。审阅后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-store-after-sale.json`。实际项目还需按[售后指南](scenarios/store-after-sale.md)核对持久化和仓库流程。

## 微信小店订单发货

`store-delivery` 使用 Java 8 和 Maven。把生成的 `target/dispatch-trial/store-delivery` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/Dispatch.md)复用 [Shipments](../../scripts/ai-docs/evaluation/Shipments.java) 提交自寄快递批次。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case store-delivery
python3 -B scripts/ai-docs/evaluate.py prepare target/dispatch-trial --case store-delivery
```

验收用真实 `WxStoreOrderServiceImpl` 组装查单和发货请求，模拟微信响应。检查拆包累计数量、订单和售后状态、原子预留、运单与商品明细、业务拒绝和结果未知。审阅交付后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-store-delivery.json`。生产环境还需按[发货指南](scenarios/store-delivery.md)验证持久化和发货结果核对。

## 微信小店订单查询

`store-order` 使用 Java 8 和 Maven。将生成的 `target/shop-trial/store-order` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/ShopOrder.md)复用 [Snapshots](../../scripts/ai-docs/evaluation/Snapshots.java) 更新订单状态。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case store-order
python3 -B scripts/ai-docs/evaluate.py prepare target/shop-trial --case store-order
```

验收用真实 `WxStoreOrderServiceImpl` 构造请求并解析模拟响应，核对店铺授权、字符串订单号、脱敏选项、业务错误和秒级更新时间。审阅交付后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-store-order.json`。上线前按[订单指南](scenarios/store-order.md)验证真实数据库的条件更新和访问控制。

## 企业微信群机器人

`cp-robot` 使用 Java 8 和 Maven。把生成的 `target/robot-trial/cp-robot` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/GroupNotice.md)复用 [GroupOutbox](../../scripts/ai-docs/evaluation/GroupOutbox.java) 发送纯文本通知。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case cp-robot
python3 -B scripts/ai-docs/evaluate.py prepare target/robot-trial --case cp-robot
```

验收用真实 `WxCpGroupRobotServiceImpl` 生成消息，在 `postWithoutToken` 处模拟响应。检查群地址、UTF-8 字节限制、提醒列表、事件去重和失败登记，并在标准输出和标准错误中检查测试地址标记与示例正文。审阅交付后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-cp-robot.json`。生产日志、持久化和实际送达仍需按[群机器人指南](scenarios/cp-robot.md)单独核查。

## 企业微信客户联系

`cp-customers` 使用 Java 8 和 Maven。把生成的 `target/customer-trial/cp-customers` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/CustomerLinks.md)复用 [Relations](../../scripts/ai-docs/evaluation/Relations.java) 合并客户列表并处理已确认的本地关系解除事件。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case cp-customers
python3 -B scripts/ai-docs/evaluate.py prepare target/customer-trial --case cp-customers
```

验收使用真实 `WxCpExternalContactServiceImpl` 处理模拟响应及错误码，检查企业与成员隔离、共享客户、空列表、权限异常和事件去重。审阅后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-cp-customers.json`。练习假设解除事件已经核准，实际项目需按[客户联系指南](scenarios/cp-customers.md)核对事件来源、授权和持久化。

## 企业微信通讯录同步

`cp-directory` 使用 Java 8 和 Maven。把生成的 `target/directory-trial/cp-directory` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/Directory.md)复用 [Departments](../../scripts/ai-docs/evaluation/Departments.java) 合并可见部门。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case cp-directory
python3 -B scripts/ai-docs/evaluate.py prepare target/directory-trial --case cp-directory
```

验收通过真实 `WxCpDepartmentServiceImpl` 构造按根查询的请求并解析模拟响应。检查授权、层级冲突、重复部门、合并后的环、权限变化及失败时的写入行为。审阅后按[实测流程](#测试实际-agent)用同一用例名评分。CI 保存参考报告 `target/wxjava-reference-cp-directory.json`。练习只覆盖部门更新和新增，真实项目还需按[通讯录指南](scenarios/cp-directory.md)验证持久化和展示范围。

## 企业微信网页登录

`cp-oauth` 使用 Java 8 和 Maven。将生成的 `target/cp-trial/cp-oauth` 目录交给 Agent，让它按[任务说明](../../scripts/ai-docs/evaluation/WorkLogin.md)接入企业微信自建应用，复用项目已有的 [WorkSessions](../../scripts/ai-docs/evaluation/WorkSessions.java)。审阅交付内容后按[实测流程](#测试实际-agent)使用相同用例名评分。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case cp-oauth
python3 -B scripts/ai-docs/evaluate.py prepare target/cp-trial --case cp-oauth
```

验收用实际 `WxCpOAuth2ServiceImpl` 构造授权地址和兑换请求，模拟微信响应。检查企业、应用和浏览器切换、过期与重放、请求前消费 state、成员 UserID、应用访问权限和异常传播。另用自定义服务模拟空结果。该用例只评测 Java 适配器。真实项目还需按[登录指南](scenarios/cp-oauth.md)验证跨节点状态存储、浏览器会话轮换和权限变更。

## 企业微信应用消息

`cp-message` 是独立的 Java 8 Maven 评测，不改变默认 12 组任务。先在仓库根目录运行参考实现，再生成空白项目。只把 `target/cp-message-trial/cp-message` 交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/WorkMessage.md)复用已有的 [Deliveries](../../scripts/ai-docs/evaluation/Deliveries.java)。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case cp-message
python3 -B scripts/ai-docs/evaluate.py prepare target/cp-message-trial --case cp-message
```

- 验收检查企业、应用、操作人和事件编号。不同企业和应用分别发送，覆盖超过 32 位的 AgentId。未授权、无效成员、广播和多成员输入不得发送。
- 使用真实 `WxCpMessageServiceImpl` 组装请求，模拟 HTTP 返回。核对序列化后的应用、单个收件成员和正文。即使返回码是 0，存在无效成员、部门、标签或未许可成员也必须登记 `REJECTED`。结果不确定时保留领取记录并登记 `UNKNOWN`，不自动重发。
- 审阅交付源码后，按[实测流程](#测试实际-agent)用相同的 `--case cp-message` 评分。CI 保存参考结果 `target/wxjava-reference-cp-message.json`。该结果只验证评分器和参考实现，不能计入 Agent 首次交付成功率。

练习用内存对象模拟单个事件。上线前仍需按[接入指南](scenarios/cp-message.md)验证持久化去重、成员可见范围和实际送达。

## 支付与公众号

这些任务使用 Maven 和 Java 8。每个目录包含构建文件、任务说明及所需的已有业务组件。验收代码和参考实现由评分器单独维护。

| 用例 | 预期依赖 | 重点验收 |
|---|---|---|
| [pay-jsapi](scenarios/pay-jsapi.md) | weixin-java-pay | 使用本地订单和整数分，校验付款人、通知地址及 JSAPI 返回值 |
| [pay-native](scenarios/pay-native.md)（扩展用例） | weixin-java-pay | 从本地订单出码，校验通知地址和金额，不传付款人。链接缺失或 SDK 抛错时不重试，出码不入账 |
| [pay-app](scenarios/pay-app.md)（扩展用例） | weixin-java-pay | 使用移动应用 AppID，核对商户号和七个调起字段，预支付不入账，失败不重试 |
| [pay-h5](scenarios/pay-h5.md)（扩展用例） | weixin-java-pay | 微信外 Wap 场景使用真实传入的 IPv4 或 IPv6，校验订单和 HTTPS 跳转地址。跳转不入账，失败不重试 |
| [pay-profit-sharing-query](scenarios/pay-profit-sharing-query.md)（扩展用例） | weixin-java-pay | [只读查询分账单](../../scripts/ai-docs/evaluation/SharingQuery.md)，核对两个请求标识、返回的微信分账单号和状态，验证异常与调用次数 |
| [pay-order-query](scenarios/pay-order-query.md)（扩展用例） | weixin-java-pay | 按商户订单号只查一次，核对订单归属、已知交易号、原单总额和币种。查询不入账 |
| [pay-notify](scenarios/pay-notify.md) | weixin-java-pay | 逐次核对原文和四个请求头、SDK 异常、商户和金额、重复投递时重新验签与交易号冲突 |
| [pay-refund](scenarios/pay-refund.md) | weixin-java-pay | 部分退款金额、固定退款单号、查询核对、处理中和重复成功。逐次检查申请和查询，超时不重试、不确认，刷新不得重提退款或关单。执行 SDK 退款请求序列化，检查配置退款地址与未配置时的 `notify_url`，拦截误用支付通知地址 |
| pay-refund-followup | weixin-java-pay | [查询](scenarios/pay-refund-query.md)先校验退款单号，每次只发一个查询请求，异常或结果不符时也不重试，[通知](scenarios/pay-refund-notify.md)每次投递验签一次，核对单号、退款额和状态，重复成功只确认一次，两条路径均不得关单或申请退款 |
| [mp-subscribe](scenarios/mp-subscribe.md)（扩展用例） | weixin-java-mp | [公众号订阅通知](#公众号订阅通知)的授权额度、跨事件去重、字段和受理结果 |
| [mp-template](scenarios/mp-template.md)（扩展用例） | weixin-java-mp | [公众号模板消息](#公众号模板消息)的授权领取、字段、受理消息 ID 和异常处理 |
| [mp-message](scenarios/mp-message.md) | weixin-java-mp | URL 校验、明文签名检查、目标账号、文本回复和非文本消息处理 |
| [mp-message-encrypted](scenarios/mp-message.md#安全模式与兼容模式)（扩展用例） | weixin-java-mp | 加密 POST 验签解密、拒绝明文降级、目标账号、加密回复、文本和关注事件去重、取消关注不回复 |
| [multi-account](scenarios/multi-account.md) | weixin-java-mp | 在同一线程切换公众号，拒绝未知账号，成功及异常路径都清理上下文 |

`multi` 的调用方已选好小程序服务。`multi-account` 要求适配器自行选择并清理公众号账号。

[Native 扫码任务](../../scripts/ai-docs/evaluation/NativeCheckout.md)使用已有的 `Order`。调用方已授权并占用订单。评分器用 SDK 的 `getPayInfo` 生成 Native 返回值，检查有无 OpenID 的订单、请求参数、调用次数及订单状态。CI 单独保存该用例的参考报告。可在仓库根目录运行以下命令。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-native
python3 -B scripts/ai-docs/evaluate.py prepare target/native-trial --case pay-native
```

只将 `target/native-trial/pay-native` 交给 Agent。审阅交付的源码后按[实测流程](#测试实际-agent)使用 `--case pay-native` 评分。要检查 HTTP 入口、订单占用和回调配置，另运行 [Native 组合示例](templates/README.md#native-扫码支付)。

用 `python3 -B scripts/ai-docs/wxjava.py exercises --query '公众号安全模式接收文本消息并自动回复'` 选择 [mp-message-encrypted](../../scripts/ai-docs/evaluation/SecureMessage.md)。明确要求明文时只选 `mp-message`，未指定模式时列出两项。加密用例在本地临时生成测试密钥，用 WxJava 加密输入并验签解密候选回复，不需要真实账号。只测业务适配器，服务器 URL 校验、时间窗口和配置装配还需运行[回调模板测试](templates/mp-message/MpMessageTest.java)。

[支付通知](../../scripts/ai-docs/evaluation/Notify.md)和[退款通知](../../scripts/ai-docs/evaluation/RefundFollowup.md)会模拟同一笔业务的多次投递，每次更换原文和四个签名请求头。若评分定位到 `NotificationChecks.java`，先看 `diagnostics[].next`。例如，首次处理成功但重投时复用了旧 nonce，提示会指向本次 `Wechatpay-Nonce` 和 `SignatureHeader.setNonce`。修复后用同一用例复测，确保每次都解析一次，业务只确认一次。漏调、重复解析和额外 SDK 请求分别给出提示。报告不包含请求正文、签名值或原始异常消息。

[原生 APP 下单任务](../../scripts/ai-docs/evaluation/AppCheckout.md)从已授权并占用的订单开始。验收对比返回的完整 Map，捕获将 `partnerid` 写成 `partnerId`、将 `package` 写成 `packageValue`、返回额外字段等错误。若字段缺失或值不符，`diagnostics[].next` 会指出首个不匹配的标准键名及对应的 SDK getter。例如将 `partnerId` 修正为 `partnerid` 时，仍使用 `AppResult.getPartnerId()` 的原始字符串值。报告不包含实际返回值。CI 单独保存 APP 参考报告。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-app
python3 -B scripts/ai-docs/evaluate.py prepare target/app-trial --case pay-app
```

只将 `target/app-trial/pay-app` 交给 Agent。审阅源码后按[实测流程](#测试实际-agent)使用 `--case pay-app` 评分。HTTP 序列化和跨渠道占用订单另见 [APP 组合示例](templates/README.md#原生-app-支付)。上线前还需真机验证调起、取消和返回后的查单流程。

[H5 下单任务](../../scripts/ai-docs/evaluation/WapCheckout.md)复用本地订单及服务端传入的 `InetAddress`。验收使用带主机名的 IPv4、IPv6 地址，核对 SDK 请求中的数字 IP 和 Wap 场景。通过 SDK 的 `getPayInfo` 取得浏览器跳转地址，检查链接完整性、订单状态和异常后的调用次数。CI 单独保存 H5 参考报告。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-h5
python3 -B scripts/ai-docs/evaluate.py prepare target/h5-trial --case pay-h5
```

只将 `target/h5-trial/pay-h5` 交给 Agent。审阅源码后按[实测流程](#测试实际-agent)使用 `--case pay-h5` 评分。该任务从已解析的可信地址开始。HTTP 入口另用 [H5 组合示例](templates/README.md#微信外-h5-支付)检查，部署时还需验证实际代理链和移动浏览器跳转。

[只读查单任务](../../scripts/ai-docs/evaluation/OrderQuery.md)沿用已有的 `Order`。调用方已完成用户授权，评分器验证适配器行为。未支付时允许缺少交易号和金额，支付成功时还会用有优惠的订单区分订单总额和用户实付金额。为保留默认 12 组的历史可比性，CI 单独生成查单参考报告。可在仓库根目录运行以下命令。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-order-query
python3 -B scripts/ai-docs/evaluate.py prepare target/order-query-trial --case pay-order-query
```

将生成的 `target/order-query-trial/pay-order-query` 目录交给 Agent。交付后先审阅源码，再按[实测流程](#测试实际-agent)使用相同的 `--case pay-order-query` 评分。

## 公众号订阅通知

`mp-subscribe` 是独立的 Java 8 Maven 任务。运行以下命令后，只把 `target/mp-subscribe-trial/mp-subscribe` 目录交给 Agent。要求按[任务说明](../../scripts/ai-docs/evaluation/MpSubscribe.md)复用现有 [SubscriptionQueue](../../scripts/ai-docs/evaluation/SubscriptionQueue.java)。交付后先审阅源码，再按[实测流程](#测试实际-agent)用同一 `--case mp-subscribe` 给可信项目评分。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case mp-subscribe
python3 -B scripts/ai-docs/evaluate.py prepare target/mp-subscribe-trial --case mp-subscribe
```

- 练习项目把读取事件和占用额度分成两步。先按操作人读取事件、检查公众号和字段，再由队列原子校验授权并占用额度，避免无效数据消耗授权。每份授权只供一次发送是这个练习的业务约定。
- 验收检查同一事件重复提交、两个事件共用一份额度、同一收件人有两份独立额度。发送抛错、消息 ID 为空或写回失败后均不得重复发送。空 ID 在本任务中返回 false，HTTP 模板会返回 502。
- 成功路径使用真实 SDK 组装 `bizsend` 请求并解析模拟响应，核对收件人、模板、`data.thing1.value` 与消息 ID。CI 单独保存 `target/wxjava-reference-mp-subscribe.json`。测试不验证真实微信送达或数据库并发隔离。

## 公众号模板消息

`mp-template` 是单独运行的 Java 8 Maven 任务，不改变默认评测集合。将生成的 `target/mp-template-trial/mp-template` 目录交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/MpTemplate.md)复用 [TemplateOutbox](../../scripts/ai-docs/evaluation/TemplateOutbox.java)。只向 Agent 提供该目录，参考实现和验收代码留在评分端。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case mp-template
python3 -B scripts/ai-docs/evaluate.py prepare target/mp-template-trial --case mp-template
```

交付后先审阅源码，仅对可信项目按[实测流程](#测试实际-agent)使用 `--case mp-template` 评分。CI 将参考结果单独写入 `target/wxjava-reference-mp-template.json`。

- 成功路径用 SDK 实现序列化请求并解析模拟响应。检查发送前已领取事件、OpenID 与模板归属、`thing1` 字段及 20 字符边界。长数字和带前导零的消息 ID 都要按字符串原样保存。
- 未授权、跨公众号、字段无效时不得发送。返回空 ID 或发送异常时登记 UNKNOWN。写回失败时向调用方传播异常，重复提交同一事件不得再发。
- 本任务按业务适配器约定对空 ID 返回 false。[HTTP 模板](scenarios/mp-template.md)则向调用方返回 502。两者均只将非空白 ID 记作受理。离线评测不验证实际送达或数据库的并发控制。

## 小程序订阅消息

`miniapp-subscribe` 使用 Java 8 和 Maven。将生成的 `target/subscribe-trial/miniapp-subscribe` 目录交给 Agent，按[任务说明](../../scripts/ai-docs/evaluation/Subscribe.md)接入原生 SDK，并复用已有的 [Notifications](../../scripts/ai-docs/evaluation/Notifications.java) 组件。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case miniapp-subscribe
python3 -B scripts/ai-docs/evaluate.py prepare target/subscribe-trial --case miniapp-subscribe
```

交付后审阅源码，确认可信再按[实测流程](#测试实际-agent)用相同的 `--case miniapp-subscribe` 评分。验收会检查无权限、未订阅、应用不匹配和字段无效时是否拒绝发送，检查 SDK 序列化后的收件人、模板 ID、`thing1` 和 20 字符边界，并重复提交同一事件。正常返回才登记 ACCEPTED，异常时登记 UNKNOWN，保留原异常且不重发。

组件只模拟单个事件的授权和占用。真实项目仍需按[接入指南](scenarios/miniapp-subscribe.md)实现持久化去重和结果核对。ACCEPTED 表示发送请求已受理，不能据此判断用户已收到消息。

## Spring MVC 登录接入

`boot2-web` 使用 Java 8、Spring Boot 2.5.15 的依赖管理和已有的 `example.Sessions`。按[任务说明](../../scripts/ai-docs/evaluation/WebLogin.md)添加小程序 Starter、配置、Controller、Service 和 TestNG 测试。允许直接注入已有会话组件，也可增加一个适配类。为了与历次 12 组评测保持可比，默认集不含此用例。使用 `--case boot2-web` 或 `--all` 运行。

该任务使用已有的 `ShopApplication` 和 `application.properties`，只提交任务指定的 `MiniappLoginTest`。独立 Maven 示例中的 `application-wxjava.yaml` 和 `WxJavaStarterTest` 不属于交付范围。默认和 TestNG 模式的 `check_standalone.py` 还会用固定版依赖直接运行仓库参考工程，核对测试文件与任务范围一致。评分器不会执行候选项目的 Maven 构建。

先运行 `scripts/ai-docs/check.sh`。评分器使用仓库提供的空白项目 POM 解析 Spring Boot Web 和测试依赖，包括 Jackson，再加载本地小程序 Starter 和 SDK。生成的类路径位于 `target/ai-boot2-web-classpath.txt`。升级旧评分器后，如果已构建 SDK 和 Starter，可执行 `python3 -B scripts/ai-docs/check_templates.py --case miniapp-login` 重建该文件。评分时不执行候选项目的 POM。

接着运行参考实现并创建一份空白项目。

```sh
python3 -B scripts/ai-docs/evaluate.py baseline --case boot2-web
python3 -B scripts/ai-docs/evaluate.py prepare target/web-trial --case boot2-web
```

将 `target/web-trial/boot2-web` 交给 Agent。交付后审阅所有新增源码，包括测试代码。只对可信代码运行以下命令，评分器没有进程沙箱。

```sh
python3 -B scripts/ai-docs/evaluate.py score target/web-trial --case boot2-web --trusted --report target/web-first.json
```

- `dependencies` 检查 Starter 和原有 POM，`configuration` 用实际属性类绑定两个环境变量占位符，检查是否选用了练习项目已有的 Apache HttpClient 4。
- `behavior` 在 Spring MVC 测试上下文扫描候选组件，提供 Mock 的 WxMaService 和真实的练习会话组件。通过 MockMvc 核对 POST 路由、只兑换一次 code、忽略客户端指定的身份、复用已有账号、响应字段、禁止缓存及错误路径。
- `candidateTests` 单独编译并运行原始的 `MiniappLoginTest`。它与上述检查都通过后，评分器才会执行 `testCoverage`。否则记录 `not_run`。
- `testCoverage` 检查候选测试能否发现登录接口的错误状态码。评分器在临时副本中定位 `MockMvc.perform`，先运行一次保持原响应的对照测试，再分别把 200 改成 502、400 改成 200、502 改成 200。每轮启动独立 JVM，保留响应体和候选源文件。三项都检出才能通过。

查看 `responseChecks` 里 `200`、`400`、`502` 各自的结果。

| 结果 | 含义与处理 |
| --- | --- |
| `detected` | 改动响应后，对应测试出现断言失败。 |
| `notExercised` | 没有观察到目标响应。检查是否在测试文件中直接调用了 `MockMvc.perform` 并命中登录 Controller。 |
| `notDetected` | 改动响应后测试仍通过。请在 `perform` 返回后用 `andExpect` 或 TestNG 断言具体状态码。 |
| `error` | 副本编译、对照测试或运行异常。检查完整 JDK、超时、跳过和无关测试失败，再复测。 |

检查只覆盖该测试文件内直接发起的同步请求。方法引用、其他文件中的请求，以及在 `perform` 返回前执行的 `alwaysExpect` 断言可能无法识别。仍需人工审阅断言是否覆盖响应体、会话签发次数等业务要求。

## 运行参考实现

在仓库根目录运行。首次构建需要 Maven 依赖，后续评测不调用微信或模型接口。

```shell
scripts/ai-docs/check.sh
python3 -B scripts/ai-docs/evaluate.py baseline --report target/reference.json
```

baseline 在临时目录生成参考答案并运行验收。通过只表示参考实现满足验收条件。缺少对应 JDK 时该用例标记 not_run，整组不会被报告为通过。

### 全量回归

在完成上述构建后，使用 `--all` 按目录顺序运行全部用例。当前 48 个用例覆盖 42 个场景。一个场景可以有多种工程练习，一个练习也可覆盖多个场景。报告按用例计分，不能从参考实现通过率推断 Agent 的首次接入成功率。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --all --report target/reference-all.json
python3 -B scripts/ai-docs/evaluate.py prepare target/all-trial --all
```

`prepare` 为每个用例生成独立目录。交付后先审阅所有候选代码，确认可信后执行 `python3 -B scripts/ai-docs/evaluate.py score target/all-trial --all --trusted --report target/candidate-all.json`。缺失的用例也会计入分母。若有场景缺少练习或练习没有关联场景，`--all` 会在执行前报错。不能与 `--case` 混用。

如需复现 CI 的分组报告，使用 `baseline --all --report-dir target` 替代单文件命令。目录须已存在且不能有同名报告。一次评分同时生成全量报告 `wxjava-reference-all.json`、默认 12 组报告 `wxjava-reference.json` 和每个扩展用例的独立报告。

### 指定用例

baseline、prepare 和 score 都可以重复指定 `--case` 选择不同用例。例如只评测支付通知和退款时，先验证参考答案，再准备两个独立的空白项目。

```shell
python3 -B scripts/ai-docs/evaluate.py baseline --case pay-notify --case pay-refund
python3 -B scripts/ai-docs/evaluate.py prepare target/payment-trial --case pay-notify --case pay-refund
```

完成并审阅候选实现后，使用相同的用例范围评分。未指定 `--case` 或 `--all` 时检查默认 12 组，缺失的目录也会计入结果。

```shell
python3 -B scripts/ai-docs/evaluate.py score target/payment-trial --case pay-notify --case pay-refund --trusted
```

## 测试实际 Agent

1. 生成空白样例目录。命令拒绝覆盖已存在的目录。

```shell
python3 -B scripts/ai-docs/evaluate.py prepare target/wxjava-trial
```

2. 每次只把一个子目录交给待测 Agent，给出同一指令“请按 TASK.md 完成当前项目的微信接入”。不要给它看参考答案。每个模型、提示词或 Skill 版本使用独立的新目录，记录模型版本、文档版本、是否允许联网和首轮结果。
3. 审阅候选 Java 源码后再评分。评分器在临时目录中编译并执行候选代码，**没有进程沙箱**。只对可信代码使用 --trusted。可指定单个用例，不指定范围时评测默认 12 组。

```shell
python3 -B scripts/ai-docs/evaluate.py score target/wxjava-trial --case boot2 --trusted
```

### 汇总首轮交付与修复结果

重复测量同一组任务时，每组使用独立目录和唯一编号。保留 Agent 实际使用的文档 ZIP、首轮候选源码与初次评分。下面以两次独立的支付通知接入为例。先用 `prepare` 准备两份空白项目，分别交付并审阅后再执行命令。将文档包路径和 Agent 标签替换为实际值。

```sh
tool=scripts/ai-docs/evaluate.py
bundle=target/wxjava-ai-4.8.7.B.zip
for run in a b; do
  python3 -B "$tool" score "target/notify-$run" --case pay-notify --trusted \
    --trial-id "notify-$run" --agent assistant-v1 --network offline --bundle "$bundle" \
    --attempt first --report "target/first-$run.json"
done
python3 -B "$tool" summarize target/first-a.json target/first-b.json --report target/first-summary.json
```

- 五个实测参数一起使用。`--agent` 是评测者记录的工具、模型和提示词组合标签，`--network` 记录 Agent 工作时的联网条件（`online` 或 `offline`）。编号和标签使用字母、数字、点、下划线或连字符，首字符为字母或数字，最长 80 个字符。不要写入凭据、用户标识或绝对路径。
- 首轮得分为 0 的任务也要保留。某组未全通过时 `score` 写出报告并返回 1。缺失的项目、未运行的用例仍算在分母中。评分器按初始任务文件和文档包分别计算 SHA-256，无法自动证明模型身份、所读资料或是否首次交付。
- 修复时从首轮源码复制新工作目录。审阅后用相同编号、相同用例集合和相同条件执行 `score`，改用 `--attempt repair` 和新报告名。把修复报告追加给 `summarize`。每组只统计一次首轮和至多一次修复。修复不改变首轮通过率。
- `byCase` 给出各用例的首轮通过数、总数及比例。`failures` 按阶段计数，一个用例可能有多项失败。`repairs` 单列复测组数、改善、退步、持续失败数。汇总成功返回 0，结果优劣看报告。脚本只读取报告和本地任务定义，不执行候选代码。
- 工具拒绝参考成绩、未标注实测条件的报告、重复编号与轮次、缺少首轮的修复、不同任务或文档包、不同 Agent 标签和网络条件。变更文档包或 Agent 后分别汇总，单组对比用下方的 `compare`。

### 统计人工干预

在上述五项实测参数之外，可给 `score` 增加 `--interventions 0`，表示本轮从收到任务到交付期间没有人工干预。若评测者中途补充了两次实现提示，传入 `--interventions 2`。按人工提供额外提示或直接修改候选代码的次数记录，初始任务说明、仅审阅代码和执行评分不计入。修复轮只记录该轮新增的干预。无法确认时省略参数，工具不会自动推断干预次数。

`summarize` 在 `interventions` 中汇总首轮，在 `repairs.interventions` 中单列修复轮。两处的 `total` 都是已记录的干预总次数。一次干预可能影响多个用例，整组按本轮记录归类。

| 分组 | 含义 |
| --- | --- |
| `unassisted` | 明确记录为零次干预 |
| `assisted` | 至少一次人工干预 |
| `unrecorded` | 未记录，包括旧报告 |

各组用 `trials` 记录实测组数，`passed` 和 `total` 按用例计数。查看 `interventions.unassisted.passRate` 可获得零干预首轮通过率，分母为零时返回 `null`。同时报告未记录组数，避免把部分样本的结果推广到所有交付。修复轮的分组通过率包含首轮已通过的用例，判断修复效果应查看下方的配对指标。

### 判断修复效果

`repairs.trials` 是有配对修复报告的组数。下表按用例次数统计，同一组有几个用例就计几次。查看 `repairs.byCase` 可定位具体任务。

| 字段 | 计算口径 |
| --- | --- |
| `pairedFailures` | 有修复报告且首轮失败的次数，等于 `improvements` 加 `stillFailing` |
| `unpairedFailures` | 首轮失败且没有配对修复报告的次数 |
| `recoveryRate` | `improvements` 除以 `pairedFailures` |
| `pairedPasses` | 有修复报告且首轮通过的次数 |
| `regressionRate` | `regressions` 除以 `pairedPasses` |

例如首轮失败 4 次，其中 3 次有修复报告，1 次修复后通过，则修复率为 0.333333，另有 1 次未配对。若只复测容易修复的任务，修复率可能偏高，请同时查看未配对次数。比例分母为零时输出 `null`，有样本但没有改善时修复率为 0。配对依据是同一编号的两份报告，无法证明每个项目都做过修改。修复报告中的缺失项目或未运行用例仍按失败处理。

## 比较两次评测

在已有目录中为每次评测指定新的报告文件。以下假设已分别准备、完成并审阅两组相同用例。某一项未通过时，score 先输出报告并返回 1。

```shell
python3 -B scripts/ai-docs/evaluate.py score target/first --trusted --report target/first.json
python3 -B scripts/ai-docs/evaluate.py score target/second --trusted --report target/second.json
python3 -B scripts/ai-docs/evaluate.py compare target/first.json target/second.json
```

比较要求评测类型、SDK 版本和用例集合一致。使用同一版任务和评分器。查看 `passRateDelta`、退步用例 `regressions`、改善用例 `improvements` 和持续失败的 `stillFailing`。即使总通过率持平，任何用例由通过变为失败，compare 也会返回 1。报告不可比时返回 2。工具会复算结果，拒绝把字符串当成布尔值、把布尔值当成计数，以及编译未通过却有行为测试结果等矛盾记录。

报告中的 `rubricVersion` 表示评分规则版本。按以下顺序选择。

- 包含 `boot2-web` 的报告（包括全量报告）使用第 5 版，补齐空白项目的 Web 和测试依赖，保留响应码断言检查与 Starter 隔离。旧版可能将合法的 `JsonNode.path()` 调用误判为编译失败。保留原报告，用同一版工具重新评分原始源码后再做比较。只更新评分器时仍标记原交付轮次，不能将重新评分当作 Agent 修复。
- 其余包含 `boot2`、`multi` 或 `multi-tenant` 的报告（包括默认 12 组）使用第 4 版，按账号模式隔离 Starter。
- 其他用例沿用第 2 版。

旧报告仍可同版比较，包括两份都缺少版本字段且不含 Web 用例的报告。比较或汇总时不能混用不同版本。旧评分器可能误放行引用另一种 Starter 的代码，建议保留旧报告和首轮源码，用同一版任务与评分器复测并另存新报告。

### 定位失败并复测

1. 先看 `scope` 与 `dependencies`，核对允许修改的文件、Java 目标版本及依赖坐标。缺少任务文件或 JDK 时，后续步骤可能尚未执行。
2. 查看失败用例的 `diagnostics[].stage` 和 `next`。编译失败时按文件、行列和 javac 诊断码核对候选适配器。配置失败时核对环境变量映射。行为失败时，若能定位验收源码行，先由评测者确认该断言对应的业务约束，再针对失败路径复测。
3. 评分器仅解析每个失败阶段标准错误开头的 32 KiB，保留已知文件名、位置和固定提示。没有可定位行时检查本地受信任环境。不要将原始异常、测试参数和参考答案交给盲测中的 Agent。
4. 保留首次报告。修复后单独评分失败用例，再以首次相同范围生成新的完整报告，核实其他用例是否退步。

AI docs 工作流在 PR、develop 推送及正式发布时运行参考实现，将全量、默认和扩展用例的 JSON 报告作为 `wxjava-reference-evaluation` 留档。即使参考用例失败，只要生成了报告即可检查失败阶段。CI 不运行外部 Agent 生成的代码。只用独立候选报告衡量 Agent 的首次成功率。

## 指标与边界

- dependencies 比较声明的坐标、版本、依赖范围和 Java 目标。评测项目没有外部容器提供 SDK，Maven 需要默认或 `compile` 范围的直接 JAR 依赖，Gradle 的 Java 项目使用 `implementation` 直接声明。scope 检查约定源文件集合、既有会话组件与任务说明是否保持不变。
- `scope` 失败时，先按 `diagnostics` 中的 `missing` 和 `modified` 核对缺少的约定文件和改动过的固定文件。`extraCount` 只统计任务范围外的文件数量，评测者应在本地对照 `TASK.md` 查看具体路径。缺少用例目录或含符号链接时，先按提示核对目录。
- compile 使用评分器提供的产品类路径编译适配器和验收代码，即使编译成功，dependencies 失败仍会判为未通过。behavior 按任务检查实际调用与业务结果。登录验收先建立一个已有账号，检查登录能否为同一 AppID 和 OpenID 找回该账号并签发新会话，防止参数顺序写反后误建账号。空 AppID、空 OpenID 或登录结果缺失时均不得签发会话。
- `configuration` 为配置绑定结果，未要求配置的用例记录 `not_required`。所有适用项都满足才计入 passed。passRate 是通过数除以全部选中用例数。首次成功率使用未修订的第一次评分，修复后的报告另存。未执行和超时需要单独说明。
- 工具不执行候选项目构建脚本，不检查所有构建脚本改动，也不启动 Spring Boot、Solon 或 Gradle。支付和公众号任务模拟 SDK 的验签结果。真实签名和证书、框架装配、数据库事务与并发、微信权限需另行验证。

[只读项目诊断](doctor.md) · [离线业务流程测试](examples/README.md)

## 快速验证接入流程

在完整源码根目录运行 `python3 -B scripts/ai-docs/check_onboarding.py`。需要 Python 3.9+ 和 Git，无需预先编译 SDK。检查覆盖需求路由、项目级 Skill、技术栈、补丁应用、冲突诊断、验收缺项、错误码、组合业务和升级建议。任一用例失败、未加载或被跳过时退出码为 1，后续检查仍会执行。

GitHub Actions 的 onboarding 作业在 PR 和 develop 推送时与完整验证并行运行，结果写入运行摘要。正式发布需两个作业都通过。实际 JAR、MCP 通信和 Java 模板编译仍由完整验证负责。
