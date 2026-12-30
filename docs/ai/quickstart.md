# 五分钟体验 WxJava 接入

已有项目可以直接复制下面的需求。想先看能运行的代码，跳到[验证小程序登录](#验证小程序登录)。两条路径都无需安装 Skill 或 MCP，也无需提供微信凭据。

## 选择业务需求

在编程助手中打开**业务项目**，先发送这段通用要求，再从表格复制一行需求。助手无法访问 GitHub 时，把对应指南作为附件提供。

```text
请参考 https://github.com/binarywang/WxJava/blob/develop/docs/ai/README.md 处理我接下来给出的需求。
先定位启动模块，核对实际解析的 WxJava 版本、配置和已有业务实现。复用现有组件，缺少关键业务信息时先问我。
补齐代码、配置占位符和 Mock 测试。不要读取或输出真实密钥，不调用微信。
运行编译和测试，列出改动文件、验证结果、待配置的环境变量名和待联调项。
```

| 指南 | 复制给助手 |
|---|---|
| [登录](scenarios/miniapp-login.md) + [手机号](scenarios/miniapp-phone.md) | 请接入小程序登录后绑定手机号。先建立业务会话，再用手机号授权码绑定当前用户，测试两种 code 混用时的拒绝行为。 |
| [支付通知](scenarios/pay-notify.md) | 请接入微信支付 V3 支付通知。使用境内普通直连商户，验签解密后核对商户、订单和金额，测试重复通知只入账一次。 |
| [退款查询](scenarios/pay-refund-query.md) | 请接入微信支付 V3 退款查询。按商户退款单号只读查询，校验订单归属，不申请退款，不修改订单。 |
| [公众号回调](scenarios/mp-message.md) | 请接入公众号消息回调。使用安全模式接收文本并加密回复，测试无效签名和重复推送。 |
| [应用消息](scenarios/cp-message.md) | 请接入企业微信应用消息。用自建应用向指定成员发送审批提醒，测试接收人为空时拒绝发送。 |
| [群机器人](scenarios/cp-robot.md) | 请接入企业微信群机器人。通过群 Webhook 发送构建失败提醒，日志中隐藏完整地址，测试发送失败的处理。 |

使用 [接入向导](onboarding.md) 时，只把需求第一句作为 `topic`，其余内容作为实现和验收要求。返回 `review` 时先核对 `notes` 中的项目和依赖信息。

## 验证小程序登录

在 WxJava 源码或[解压的文档包](tools.md#版本化文档包)根目录运行。准备 Python 3.9+、Maven 和 JDK 21。首次下载 Maven 依赖可能超过五分钟。目标目录必须尚不存在，重试时请同步换掉两条命令中的目录名。

```shell
python3 -B scripts/ai-docs/wxjava.py template miniapp-login --maven-sdk 4.8.7.B --test-framework junit5 --dest target/wxjava-login
mvn -B -ntp -f target/wxjava-login/pom.xml test
```

检查 Maven 输出中的 `MiniappLoginTest`、`WxJavaStarterTest` 和 `BUILD SUCCESS`。前者用 MockMvc 测试登录，后者验证 Starter 装配。示例没有验证微信凭据或真实登录。迁入业务项目时按[实际依赖版本](compatibility.md)调整，保留项目原有构建配置。

## 配置编程助手

### 给单个项目安装 Skills

在上面的 WxJava 根目录执行。把 `/path/to/my-app` 替换为已有业务项目的绝对路径，按助手选一个 `--agent` 值。

```shell
python3 -B scripts/ai-docs/wxjava.py install --agent codex --project "/path/to/my-app"
```

| 助手 | --agent | 在业务项目中检查 |
|---|---|---|
| Codex | codex | `.agents/skills/wxjava/SKILL.md` |
| Claude Code | claude | `.claude/skills/wxjava/SKILL.md` |
| Cursor | cursor | `.cursor/skills/wxjava/SKILL.md` |
| GitHub Copilot | copilot | `.github/skills/wxjava/SKILL.md` |

重新打开业务项目会话，让助手使用 wxjava Skill 处理上面的需求。表中路径为安装脚本预设。助手未识别时，核对它实际加载的目录，参见[自定义路径、更新和卸载](tools.md#安装更新与卸载)。

### 用 MCP 查询本地 SDK

需要查方法和配置时再启用。使用含 `api/version.txt` 的同版文档包和 Python 3.10+。从源码运行时先按 [MCP 准备步骤](mcp.md#准备索引和运行环境)构建索引。以下命令适用于 macOS 和 Linux，在包或源码根目录生成客户端所需的绝对路径。

```shell
python3 -m venv .venv-wxjava
.venv-wxjava/bin/python -m pip install -r scripts/ai-docs/mcp-requirements.txt
.venv-wxjava/bin/python -B scripts/ai-docs/wxjava.py mcp-config --check
```

Codex 用户把最后一条命令换成下面这条，将输出的 TOML 配置合并到 `config.toml`，已有同名段时更新该段。

```shell
.venv-wxjava/bin/python -B scripts/ai-docs/wxjava.py mcp-config --format codex --check
```

看到 `MCP 自检通过` 后，只复制配置部分。自检默认查询小程序登录，无需微信凭据。也可以把 `--check` 换为 `--check "微信支付 V3 退款查询"`，检查是否只匹配 `pay-refund-query`。更多示例见[连接客户端](mcp.md#连接客户端)。

默认输出 JSON。在支持 `mcpServers` 的客户端把输出中的 `wxjava` 项合并到已有配置。其他客户端选择 stdio，分别填入 `command` 和 `args`，见[连接客户端](mcp.md#连接客户端)。默认不传业务项目路径。重新连接后发送下面的指令，确认工具返回的步骤包含 `miniapp-login`。

```text
请调用 wxjava 的 plan_integration，传入 {"topic":"小程序登录","answers":{}}。只列出场景 ID 和待核对项，不修改文件。
```
