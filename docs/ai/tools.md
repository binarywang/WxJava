# 按业务需求使用 WxJava

使用 Python 3.9+，在可信的 WxJava 源码或解压后的文档包根目录运行。搜索和安装仅使用本地文件，不读取业务项目配置，不连接微信。

已确定产品时可直接运行 `python3 scripts/ai-docs/wxjava.py plan "小程序手机号授权"`。用 `plan "企业微信发消息"` 会先确认是成员消息还是群机器人。涉及服务商、子商户或 V2 时，先核实协议与商户模式，避免直接套用普通商户 V3 示例。

支持 stdio 的客户端可[连接本地 MCP Server](mcp.md)。已有业务项目可使用[只读诊断](doctor.md)。需要比较 Agent 首次接入效果时使用[标准样例](evaluation.md)。

可用 [plan 命令](onboarding.md#生成接入方案)根据启动模块和实际依赖生成接入方案与验收项。

用 `python3 scripts/ai-docs/wxjava.py template` 列出可迁移的 [Java 模板](templates/README.md)。选择场景后可按层读取，或导出完整模板到新目录。配置模板 `shared-redis`、[multi-account](scenarios/multi-account.md) 和 [http-proxy](scenarios/http-proxy.md) 单独导出，只提供服务和测试源码。公众号多账号按 `--classpath-file` 识别 Starter 或 Solon 组件。

## 查询字段和访问方法

通过 [bean 命令](reference/README.md#查询实际编译的访问方法)核对 SDK 字段名、序列化映射和实际方法。只查一个方法时可以运行 `python3 scripts/ai-docs/wxjava.py bean WxPayConfig --accessor getMchId`。省略 `--accessor` 查看完整列表。

## 查找接口

```shell
python3 scripts/ai-docs/wxjava.py search "小程序登录和 JSAPI 支付"
python3 scripts/ai-docs/wxjava.py search "给用户打款"
python3 scripts/ai-docs/wxjava.py search "微信扫码登录"
```

前两条分别匹配两个场景和新版商家转账。第三条返回 question 和候选 ID，先澄清入口，避免给网站扫码登录套用公众号代码。搜索按[能力索引](capabilities.json)中的标题、ID 和同义词匹配，忽略大小写、空白、连字符和下划线。未命中时换用产品名和短语，或直接查[服务目录](reference/modules.json)。

Agent 读取 capabilities 时先核对 requires，按 module 查[依赖及配置](configuration.md)，再打开相对 docs/ai 的 guide。遇到 clarifications 时先检查项目已有信息，只追问尚未确定的分支。组合需求可查[跨模块示例](workflows.md)。

## 安装、更新与卸载

每条命令单独使用。把 /path/to/my-app 换成业务项目根目录。更新时从选定的新版本源码或文档包运行，沿用初次安装的目标。安装后重新打开智能体会话并试用 `$wxjava`。

```shell
python3 scripts/ai-docs/wxjava.py install --agent codex --project /path/to/my-app
python3 scripts/ai-docs/wxjava.py update --agent codex --project /path/to/my-app
python3 scripts/ai-docs/wxjava.py uninstall --agent codex --project /path/to/my-app
```

将 `--project /path/to/my-app` 换为 `--user` 可使用用户目录。以下为脚本提供的目录预设。客户端识别路径不同时，改用 `--dest /path/to/skills` 指定实际的 skills 父目录。

| --agent | --project 下的相对路径 | --user 默认目录 |
|---|---|---|
| codex | .agents/skills | $CODEX_HOME/skills，未设置时为 ~/.codex/skills |
| claude | .claude/skills | ~/.claude/skills |
| cursor | .cursor/skills | ~/.cursor/skills |
| copilot | .github/skills | ~/.copilot/skills |

安装全部 wxjava 系列目录，并在每项内保存 .wxjava-installed.json 文件指纹。重复安装同版不会改写文件。update 会补装缺失项。更新与卸载前检查整组目录，遇到同名未托管目录、符号链接或手动修改时停止。此前手工复制的版本请先移到其他位置备份。卸载请使用包含原有 Skill 的版本。

## 版本化文档包

从 [GitHub Releases](https://github.com/binarywang/WxJava/releases) 选择业务项目实际使用的版本，查找 `wxjava-ai-X.Y.Z.zip`。旧版本可能没有附件。若缺失，请按[同版依赖](compatibility.md)核对源码。开发分支和 PR 的预览包位于 [AI docs 工作流](https://github.com/binarywang/WxJava/actions/workflows/ai-docs-check.yml) 的 wxjava-ai-docs 构件中。

解压后从 manifest.json 确认 version、sourcePom、tag 和 commit。正式版构建可能在打标签后才去掉 .B，因此以标签版本为准。预览包的 tag 为空。dirty 为 true 表示含本地变更，此时 commit 仅代表基础提交，新增内容以包内文件为准。

从 `llms.txt` 开始，按 ZIP 根目录下的相对路径读取指南，保留链接中的章节锚点。包外源码链接固定到对应提交或标签，需要联网或另备源码。docs/ai 内含指南与能力索引，api 内含服务、方法和 Bean 路径，skills 和 scripts/ai-docs/wxjava.py 可直接用于本地安装。运行 Java 示例需另取对应提交的完整源码。

维护者在源码根目录执行以下命令生成预览包。

```shell
scripts/ai-docs/check.sh
python3 scripts/ai-docs/bundle.py
```

正式发布由 GitHub Release 的 published 事件触发，仅处理非预发布的 vX.Y.Z 标签。工作流先校验文档、运行测试，再核对标签、提交和 POM，最后上传 ZIP。仅推送 Git 标签或部署 Maven 不会触发附件上传。已存在的同名附件不会被自动覆盖。

## 按启动模块选择模板

`plan "小程序登录" --project /path/to/app --build service/pom.xml` 和 MCP 的 `plan_integration` 返回 `stack`。先核对构建工具、Java 版本及框架声明，再按 `steps[].template.javaPackage` 和 `testFramework` 设置模板的 `--java-package` 和 `--test-framework`。

工具查看启动模块标准 Java 测试目录下每个文件开头的 32768 个字符，识别 JUnit Jupiter、TestNG 的测试注解导入，忽略注释。没有导入线索时参考测试 classpath。遇到混用、JUnit 4 或依赖与源码矛盾时查看 `stack.testReview`，手动确认测试引擎。源码线索不能证明测试已执行。

## 生成新增文件补丁

先查看普通方案中的依赖、配置和业务接口要求。启动模块具备唯一 Spring Boot 包和明确测试框架时，可在 WxJava 根目录生成补丁。以下示例使用临时文件，先在业务仓库根目录检查能否应用。

```shell
patch_file=$(mktemp)
python3 -B scripts/ai-docs/wxjava.py plan "小程序登录" --project /path/to/app --patch > "$patch_file" &&
  git -C /path/to/app apply --check "$patch_file"
```

审阅后用 `git -C /path/to/app apply "$patch_file"` 新增 Java 文件。补丁不会写入依赖、配置或覆盖现有业务代码。遇到已检测的同名文件、路由冲突或符号链接时停止。仍需实现宿主接口、核对 SDK 兼容性并运行测试。

如果发现已有实现，`--patch` 以退出码 2 停止，标准输出不含补丁。标准错误按场景同时列出以下线索，路径均相对于项目根目录。

- `reuseEvidence` 给出已有 SDK 调用的方法、文件和行号。
- `routeChecks` 给出模板请求方法、路由、首个匹配位置和匹配总数。
- `mergeChecks` 给出同名文件的角色、首个路径和匹配总数，优先显示补丁目标路径。

去掉 `--patch` 可查看完整计划。先核对文件、行号和调用用途，复用现有实现，再单独为缺少的场景生成补丁。仅声明 Service 类型不会阻止生成。静态扫描可能遗漏动态调用，也可能匹配到其他用途的同名操作。

### 已有登录，只补齐手机号绑定

先检查普通计划的 `reuseEvidence`。确认已有登录可复用后，再加 `--patch --missing-only`。例如，某项目仅在启用 `wechat` 且未启用 `offline` 时提供 `WxMaService`，新增组件应沿用这个条件。

```shell
patch_file=$(mktemp)
python3 -B scripts/ai-docs/wxjava.py plan "小程序登录后绑定手机号" --project /path/to/app \
  --patch --missing-only --patch-profile 'wechat & !offline' > "$patch_file" &&
  if test -s "$patch_file"; then git -C /path/to/app apply --check "$patch_file"; fi
```

- 仅跳过发现 SDK 调用的场景。标准错误列出跳过的候选位置，标准输出只写补丁。全部跳过时退出码为 0，补丁为空。未跳过的场景遇到同名文件或路由冲突仍会中止。
- 只生成缺少的组件和测试，保留多账号手机号模板。跨越已跳过步骤的组合测试需要按实际业务补写。识别到调用不能证明业务已完成，也不能证明账号隔离正确。
- `--patch-profile` 可单独配合 `--patch` 使用，给新增的 Spring MVC 控制器和服务加上 `@Profile`，不改变测试或项目配置。支持单个名称或以 `&` 连接的条件，首项必须为正。按项目实际条件填写，无条件限制时省略。
- 应用前核对依赖和启动条件。单账号示例仍需实现 `MiniappPhoneService.Phones`，从当前登录会话取得用户身份，再验证绑定冲突和用户隔离。加载完整 Spring 上下文的测试也需要提供该接口的实现或 Mock。离线测试通过后，还需在实际启用的 Profile 下验证组件装配。

诊断和方案生成会忽略所属构建模块下的 `benchmark/`、`benchmarks/`、`src/testFixtures/` 和 `src/jmh/`，避免把演练样例当作业务实现。若自定义构建把这些目录作为生产源码，需另行核对。
