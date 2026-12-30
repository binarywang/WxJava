# WxJava 本地 MCP Server

在支持 stdio 的 MCP 客户端中查询 WxJava API、Bean、配置和场景。服务进程使用本地索引，不启动 HTTP 端口，不调用微信，不需要 AppID 或密钥。安装 Python 依赖和首次构建源码可能需要联网。

也可以[用独立 wheel 启动并选择 SDK 版本](onboarding.md)。默认只查本地，显式使用 --fetch 时允许启动阶段下载同版发布包。

需要[增量验收](onboarding.md#增量验收)时，给 `plan_integration` 传 `review=true` 和 `with_snapshot=true`，保存返回的 `snapshot`。完成修改、编译和测试后，将该对象作为 `baseline` 传入同范围的审查。服务端不读写快照文件。若只验收[本次测试报告](onboarding.md#核对测试执行记录)，在运行构建前记录 13 位 Unix 毫秒时间戳，完成后通过 `reports_after_ms` 传入。比较两次快照时均需启用此选项，并分别记录当次起点。

接入小程序、公众号或微信小店单账号 Starter 时，查看 `dependencies[].httpClient` [核对运行时依赖](onboarding.md#核对单账号-starter-的-http-客户端)。变更依赖后重新导出启动模块的运行时清单并重启 MCP 服务，再比较快照。

要单独验证示例装配，可调用 `get_example` 并传入 `{"scenario":"miniapp-login","template":"all","maven_sdk":"4.8.7.B"}`。将全部文件写入新的测试目录，运行返回的 Maven 命令，按 `maven.starterTest` [核对启动测试](templates/README.md#验证真实-starter-装配)。

若示例编译通过但启动或联调失败，给 `plan_integration` 传入 `review=true`，按 [configurationChecks](onboarding.md#核对配置来源与绑定) 核对配置来源、AgentId 类型、同一产品的示例变量映射及通知地址。

准备交付时用 `handoff=true` 获取 [Markdown 核对单](onboarding.md#生成交付清单)。其中包含配置键、预检和测试报告摘要、待联调项和上线回退建议。再传 `env_checklist=true` 可列出所选指南的示例变量名、对应配置键和是否可省略。实际部署值须另行核对。

使用 `plan_integration` 时，先用 `build` 指定启动模块。需要[跨模块检查](onboarding.md#跨模块检查)时，用 `include_builds` 追加诊断中列出的构建文件。按[测试方法和业务断言](onboarding.md#核对测试方法和业务断言)区分测试预设、断言和实际执行记录。

## 准备索引和运行环境

选择与业务依赖匹配的[文档包](tools.md#版本化文档包)，解压后确认根目录有 api/version.txt 和 scripts/ai-docs/wxjava_mcp.py。若从源码运行，在仓库根目录先执行 `scripts/ai-docs/check.sh` 生成 target/ai-reference，环境要求见[索引说明](reference/README.md)。切换版本或修改源码后重新生成索引并重启服务。

在上述根目录使用 Python 3.10+ 创建独立环境。Python 3.10 会额外安装 tomli，用于读取 [Gradle 版本目录](doctor.md#gradle-版本目录)。

```shell
python3 -m venv .venv-wxjava
.venv-wxjava/bin/python -m pip install -r scripts/ai-docs/mcp-requirements.txt
.venv-wxjava/bin/python -B scripts/ai-docs/wxjava_mcp.py --help
```

## 连接客户端

在源码或解压后的文档包根目录选择一种输出格式。使用刚才安装依赖的虚拟环境执行，Windows 下把解释器替换为 `.venv-wxjava/Scripts/python.exe`。

```shell
.venv-wxjava/bin/python -B scripts/ai-docs/wxjava.py mcp-config
.venv-wxjava/bin/python -B scripts/ai-docs/wxjava.py mcp-config --format codex
```

第一条输出 JSON，第二条输出 [Codex 配置](https://developers.openai.com/codex/mcp/)中的 `[mcp_servers.wxjava]` 段。命令在本地加载服务并检查索引，只打印配置，不修改客户端文件。将对应条目合并到已有配置，保留其他服务。移动虚拟环境或文档包后重新生成。

给任一命令追加 `--check`，可在配置客户端前验证本地连接。脚本按生成的命令启动临时 stdio 服务，完成握手后用 `search_capability` 查询“小程序登录”，确认首个匹配为 `miniapp-login` 后关闭服务。自检不调用微信，也不检查客户端是否加载了配置。

也可以在 `--check` 后传入一句业务需求。只填写产品和操作，避免在命令历史中留下凭据或用户数据。

```shell
.venv-wxjava/bin/python -B scripts/ai-docs/wxjava.py mcp-config --check "小程序登录后绑定手机号"
.venv-wxjava/bin/python -B scripts/ai-docs/wxjava.py mcp-config --format codex --check "微信支付 V3 退款查询"
```

- 第一条应返回 `miniapp-login, miniapp-phone`，第二条应只返回 `pay-refund-query`。请核对场景是否符合预期。成功时标准输出只包含配置，标准错误列出匹配的场景 ID。需求不会写入配置。
- 如果提示“MCP 已连接”，说明握手成功，但需求需要澄清或没有匹配的场景。例如把“企业微信发消息”改为“企业微信应用消息”或“企业微信群机器人”后重试。这两种未通过的情况都不会输出配置。
- 连接失败或 20 秒内未完成查询时，先检查虚拟环境和服务启动日志。工具调用失败或场景不匹配时，检查同版文档包的 `docs/ai/capabilities.json`。失败时命令以非零状态退出，不输出配置。不要直接重定向到已有配置文件，Shell 会提前清空它。

默认不读取业务项目。需要启用下方的项目诊断时，在生成命令末尾追加 `--project "/path/to/my-app"`。输出包含本机绝对路径，分享前请脱敏。

以下为采用 mcpServers 配置结构的客户端示例。把两个绝对路径改为实际位置。在其他客户端中分别填写相同的启动命令和参数，选择 stdio。Windows 的虚拟环境解释器通常位于 Scripts/python.exe。

```json
{
  "mcpServers": {
    "wxjava": {
      "command": "/path/to/WxJava/.venv-wxjava/bin/python",
      "args": ["-B", "/path/to/WxJava/scripts/ai-docs/wxjava_mcp.py"]
    }
  }
}
```

服务启动后等待客户端握手，直接从终端启动时不会显示交互菜单。需要扩展读取范围时，在 args 中追加以下可选参数。目录由启动者选定，工具参数不接受任意文件路径。

- `--project /path/to/my-app` 启用对指定项目的[声明诊断](doctor.md)。返回构建文件相对路径、依赖版本和提示。使用远程模型的客户端可能转发这些结果，请按业务项目的数据要求选择客户端。
- `--compare /path/to/older-bundle` 同时读取旧版文档包、源码索引或已解压的 API 索引目录。当前版本为新版本。无对应参数时诊断或比较工具会解释如何启用。

使用 `plan_integration` 的 `review=true` 时，若识别出带限定注解的 Lombok 构造器注入候选，工具还会读取所选模块的现有编译产物，[核对参数注解](onboarding.md#核对编译后的参数注解)。结果位于 `injection.compiled`，不含注解值。

需要核对多商户注入时，可在 `review=true` 的基础上显式传入 `compare_qualifiers=true`，在本地[比较限定值和候选工厂](onboarding.md#比较限定值和候选工厂)。默认关闭。除 Lombok 外，也可[核对手写构造器、字段和方法参数](onboarding.md#核对手写注入点)。对经过接口的调用，查看 `injection.compiled.implementationComparisons` [逐个核对实现类](onboarding.md#比较接口实现的限定值)。工具返回注解类型、比较状态、候选序号和位置，不返回原值。实际使用的账号仍需结合运行环境确认。

多账号审查可先读 [`steps[].review.injectionChecks`](onboarding.md#注入核对清单)。按 `reason` 和 `next` 确认核查顺序，用 `at` 从本步骤的 `review` 回到注入点。接口实现和工厂方法分别统计，各自的候选序号不能混用。

同时检查多个场景时，在上述两个选项基础上加 `injection_summary=true`，直接查看[跨场景注入摘要](onboarding.md#跨场景注入摘要)中的 `coverage` 和顶层 `injectionChecks`。

要[回查单个注入点](onboarding.md#回查单个注入点)，把 `injection_summary` 改为 `injection_detail`，值取该项的 `detailRef` 字符串。保留其他参数，在 `injectionDetail` 核对编译证据、工厂和实现。需要完整调用路径时去掉这两个选项，用摘要中的 `at` 从完整方案根节点回查。

## 试用 16 个工具

| 工具 | 示例参数 | 结果 |
|---|---|---|
| search_capability | `{"query":"小程序登录"}` | 业务前置条件与场景 ID，模糊需求返回澄清问题 |
| get_example | `{"scenario":"miniapp-login"}` | 场景指南、Java 示例和验收建议。另传 `"template":"all"` 可读取 [Java 模板](templates/README.md)。加上 `"maven_sdk":"auto"` 可按实际 JAR 版本生成[独立测试工程](templates/README.md#独立运行-mockmvc-测试) |
| get_configuration | `{"module":"miniapp"}` | 单账号 Starter 与占位配置。多账号小程序用 ma |
| search_api | `{"query":"getSessionInfo","module":"miniapp"}` | 直接声明该方法的服务和重载 |
| get_method | `{"service":"WxMaUserService","method":"getSessionInfo"}` | 参数、返回类型、异常、相关导入和源码位置 |
| get_bean | `{"name":"WxMaJscode2SessionResult"}` | 字段、显式映射和[编译后的访问方法](reference/README.md#查询实际编译的访问方法)。也可传 `{"name":"WxPayConfig","accessor":"getMchId"}` 精确查询 |
| compare_versions | `{"service":"WxMaUserService","method":"getPhoneNumber"}` | 两份索引的声明差异。省略 method 比较整个服务 |
| diagnose_project | `{}` | 启动时选定项目的静态诊断 |
| guide_integration | `{"topic":"login","answers":{}}` | 下一问或场景清单 |
| resolve_project_dependencies | `{}` | 优先使用导出的 classpath，否则只查项目声明 |
| plan_integration | `{"topic":"payment","answers":{},"verify":false}` | [生成接入方案](onboarding.md#生成接入方案)，可用 build 选择模块，按步骤返回[复用依据](onboarding.md#核对已有实现)，review=true 启用[完整性检查](onboarding.md#接入完整性检查)、[业务专项审查](onboarding.md#微信业务专项审查)、[跨方法调用路径](onboarding.md#跨方法调用路径)、[Spring 注入点](onboarding.md#定位-spring-注入点)、[Lombok 构造器](onboarding.md#核对-lombok-构造器)、[接口实现候选](onboarding.md#核对接口实现候选)、[Spring 工厂方法](onboarding.md#核对-spring-工厂方法)与[测试报告核对](onboarding.md#核对测试执行记录) |
| inspect_local_sdk | `{"service":"WxMaUserService","offset":0,"limit":20}` | 本地 JAR 公开方法 |
| check_method_available | `{"service":"WxMaUserService","method":"getPhoneNumber","parameter_types":["java.lang.String"]}` | 按擦除后参数类型匹配重载 |
| find_compatible_api | `{"service":"WxMaUserService","keyword":"phone"}` | 最多 50 个候选，需确认语义 |
| check_configuration_keys | `{"keys":["wx.miniapp.appid"]}` | Starter 元数据来源 |
| preflight_scenario | `{"scenario":"miniapp-login"}` | 用导出的 JAR [编译场景示例](onboarding.md#场景编译预检)并定位错误行。另传 `"template":"main"` 或 `"template":"all"` 可[预检业务模板](templates/README.md#用业务项目的依赖预检) |

合并前查看 `steps[].template.routeChecks`，[核对已有请求映射](onboarding.md#核对已有请求映射)。路径引用其他模块的常量时，通过 `include_builds` 加入相应构建文件，再按 `matches[].constantSources` 核对声明位置。查看 `steps[].template.mergeChecks`，[核对同名文件](onboarding.md#合并前核对同名文件)，避免覆盖已有代码。

当 `plan_integration` 返回 `steps[].template.javaPackage` 时，先按[启动模块包名建议](onboarding.md#从启动模块选择-java-包名)核对组件扫描范围，再将该值同时传给 `get_example` 和 `preflight_scenario` 的 `java_package`。例如 `{"scenario":"miniapp-login","template":"all","java_package":"com.shop.wechat"}`。

`get_example` 和 `preflight_scenario` 处理完整模板时，传入相同的 `"test_framework":"auto"` 可按测试 classpath [选择测试框架](templates/README.md#选择测试框架)。也可显式传 `junit5` 或 `testng`，默认使用 TestNG。组合接入时，两次调用都传入相同的 `include_scenarios`，以便一次编译同一模块的全部所选模板。

读取 `multi-account` 指南时，若启动依赖清单中有唯一的公众号多账号 Starter 或 Solon 多账号插件，`get_example` 和 `preflight_scenario` 会使用相应包下的 `WxMpMultiServices`。传入 `template="all"` 时会同时导出服务和测试。核对返回的 `registry` 与项目组件一致。未提供清单时返回原生 SDK 的切换示例。

原生配置可用 `get_example` 传入 `{"scenario":"shared-redis","template":"all"}`。返回的 `framework` 为 `Java`，只提供服务和测试，单独预检和导出。独立工程运行 Maven 测试后核对测试报告，无需查找 Starter 启动测试。

读取 `multi-tenant` 指南时，`get_example` 和 `preflight_scenario` 根据启动参数 `--classpath-file` 选择原生 SDK 或 Solon 多账号插件对应的登录代码。未提供依赖清单时返回默认的 Spring Boot 示例。显式选择 `template` 时仍为 Spring MVC 模板，仅适用于相应的 Spring Boot 项目。

例如搜索“公众号安全模式回调”，将返回的 `{"topic":"messaging","answers":{"recipient":"follower","direction":"encrypted-reply"}}` 传给 `plan_integration`。单独传 `mp-message` 会丢失加密要求。若步骤中 `template.mpEncrypted` 为 `true`，调用 `get_example` 和 `preflight_scenario` 时都传 `mp_encrypted=true`。

若 `plan_integration` 的某一步提供 `template.scenarios`，将首项传给 `scenario`，其余传给 `include_scenarios`。例如[多租户登录后绑定手机号](templates/README.md#多租户登录后绑定手机号)向两个工具传 `{"scenario":"multi-tenant","include_scenarios":["miniapp-phone"],"template":"all"}`。

已有多租户登录时，将 `template.miniappMode` 传给两个工具的 `miniapp_mode`，例如 `{"scenario":"miniapp-phone","template":"all","miniapp_mode":"multi"}`。这样只新增手机号接口。省略模式时按已加载的小程序 Starter 判断，缺少依据时默认单账号。合并前核对业务会话提供的租户、用户、AppID 和 OpenID。

如果 `get_example` 指定了 `maven_sdk` 并提示旧版缺少手机号接口或 OpenID 重载，先单独导出登录步骤。省略 `maven_sdk` 仍可读取源码，使用 `preflight_scenario` 查看编译诊断和版本适配提示。请保留手机号绑定所需的 OpenID 校验。

最后五项需要 --classpath-file。方法查询需要 JDK 的 javap，场景预检需要 javac。

可直接向 Agent 提问“用 WxJava MCP 核对小程序登录的依赖、方法和返回字段，列出与我的版本有关的待确认项”。先核对返回的 version，重名类使用全限定名。搜索与版本比较支持 offset 和 limit 分页，单页最多 50 条。

## 结果边界与验证

- 方法与字段都只取直接声明。字段索引位于每个模块的 fields 目录，覆盖 bean 包中的普通类及其嵌套类、config 包中的配置类和接口，忽略 static、transient 和字段初始值。保留 SerializedName、JsonProperty 和 WxXmlAlias 注解。继承、自定义适配器和全局命名策略需再查源码。
- 比较以方法名和参数声明为键，参数改名也可能显示为删除和新增。只变更注释或行号会忽略该差异。不能据此判断完整二进制兼容性。
- 旧索引没有 fields 时，工具会提示重新生成或查看相应源码。缺少整个索引时服务会退出并提示构建命令。
- 在已构建索引的源码仓库运行 `.venv-wxjava/bin/python -B scripts/ai-docs/test_mcp.py`，可通过真实 stdio 连接验证源码和解压包。版本差异测试使用本地模拟的旧接口声明。
