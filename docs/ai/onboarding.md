# 在已有项目中首次接入 WxJava

可直接使用 [wxjava-init](../../skills/wxjava-init/SKILL.md) 和[安装脚本](tools.md)，或将下面的需求发给已连接 [MCP](mcp.md) 的 Agent。

> 给现有商城接入小程序支付，普通直连商户，需要退款，不分账。先查看现有登录、订单和事务处理，核对实际依赖与配置键。仅追问无法从项目判断的事项，列出改动和离线验证方案。

调用 guide_integration 时从 `{"topic":"payment","answers":{}}` 开始。每轮将返回的 id 和选中的 choices 键追加到 answers。上述需求对应 `{"merchant":"direct","channel":"miniapp","refund":"yes","sharing":"no"}`，依次查看 miniapp-login、pay-jsapi、pay-notify、pay-refund。已有登录时先检查能否复用。ready 表示可以选取示例，review 表示需要核实 notes，不能直接套用其他渠道。

可选主题有 login、payment、messaging、authorization、transfer、account-mode。向导使用安装包自带的决策树。切换索引后需用 get_example 确认目标版本提供该场景。

## 独立启动

需要 Python 3.10+。从可信构建产物取得 wxjava_mcp 开头的 wheel，将下列路径替换为实际文件名。无需克隆 SDK。当前不依赖 PyPI 上已有同名发布。首次安装可能联网解析 MCP 依赖。

```sh
uvx --from /absolute/path/to/package.whl wxjava-mcp
```

长期使用可以将 wheel 安装到独立虚拟环境。离线安装需提前准备包含全部依赖的本地目录。

```sh
python3 -m venv /absolute/venv
/absolute/venv/bin/python -m pip install /absolute/path/to/package.whl
```

Codex 的 TOML 配置示例

```toml
[mcp_servers.wxjava]
command = "/absolute/venv/bin/wxjava-mcp"
args = ["--project", "/absolute/app"]
```

Claude Code 或 Cursor 的项目 MCP JSON 配置示例

```json
{
  "mcpServers": {
    "wxjava": {
      "command": "/absolute/venv/bin/wxjava-mcp",
      "args": ["--project", "/absolute/app"]
    }
  }
}
```

## 核对实际版本

在可信的 Maven 业务启动模块中导出依赖，沿用业务构建的 profile。多模块项目应先准备好内部依赖。

```sh
mvn dependency:build-classpath -DincludeScope=runtime -Dmdep.outputFile=target/wxjava-classpath.txt
```

Gradle Java 项目可在启动模块的 build.gradle 注册任务，再运行 `./gradlew -q printWxClasspath`。

```groovy
tasks.register("printWxClasspath") {
  doLast {
    file("wxjava-classpath.txt").text = configurations.runtimeClasspath.asPath
  }
}
```

在客户端 args 中追加 `"--classpath-file", "/absolute/app/target/wxjava-classpath.txt", "--sdk-version", "auto"`，Gradle 请换成实际导出路径。依赖变更后重新导出并重启。服务不会执行项目构建脚本。仅检查原始 WxJava JAR，使用 PATH 中的 javap 读取方法。先查 resolve_project_dependencies 的缺失和重复项，再核对重载。未收录的配置键仍需检查动态绑定。最终用业务项目编译和测试验证。

默认使用内置索引。auto 优先读取导出的依赖，没有导出文件时参考项目声明，无法确定唯一版本时停止。也可指定 `--sdk-version 4.8.7`。缺少对应索引时可显式加 `--fetch`，仅尝试从 GitHub Release 下载该正式版本的 AI 文档包，缓存数据到 `~/.cache/wxjava-mcp`，可用 --cache 更换目录。早期版本可能没有文档包，开发版需从同版源码生成。仅核对 JAR 时可省略 --sdk-version，注意区分 indexVersion 和实际依赖版本。

## 场景编译预检

导出可信业务模块的完整依赖后，让 Agent 调用 `preflight_scenario({"scenario":"miniapp-phone"})`。也可在源码或解压后的 AI 文档包根目录执行以下命令。

```sh
python3 scripts/ai-docs/wxjava.py preflight miniapp-phone --classpath-file /absolute/app/target/wxjava-classpath.txt
```

| status | 退出码 | 下一步 |
|---|---|---|
| compiled | 0 | 示例可编译，继续在业务模块构建并测试 |
| failed | 1 | 根据 diagnostics 的指南行号、列号和编译器错误码检查依赖和 API |
| blocked | 2 | 先修复缺失的 JAR、重复的 SDK 类或 JDK 环境。参数错误也退出 2 |

例如用 4.8.0 的小程序和公共模块预检 4.8.7.B 的 [手机号示例](scenarios/miniapp-phone.md)，双参数 getPhoneNumber 调用会编译失败。先核对目标重载及 OpenID 校验需求，不能直接删掉第二个参数。未导出某个依赖也可能导致编译失败，需结合 dependencies 判断。

预检只接受已有场景 ID，在临时目录使用 PATH 中的 javac 编译该指南的 Java 代码块，禁用注解处理，不运行示例。仅使用导出列表中的 JAR，忽略类目录，不复现项目编译插件或 Java 目标版本。报告不含源码、原始编译器输出或本地路径。每次编译限时 20 秒。

## 维护者构建

在仓库根目录执行 scripts/ai-docs/check.sh 后，安装 setuptools 和 wheel，再运行 `python3 -B scripts/ai-docs/build_wheel.py`。产物位于 target。开发版的 Python 包版本使用 b0 和提交标识，SDK 版本以 api/version.txt 为准。
