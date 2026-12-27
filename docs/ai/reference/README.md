# 查找 SDK 方法

可通过[本地 MCP Server](../mcp.md)按需查询方法和字段，或直接查阅下面的文件。

1. 在[服务目录](modules.json)中按模块或类名搜索。值是从仓库根目录出发的源码路径，可直接打开，无需构建。
2. 需要批量检索方法时，从对应提交的 AI docs 工作流下载 wxjava-api-index，或在仓库根目录运行下方命令。先比对 version.txt 与[业务项目的实际版本](../compatibility.md)。
3. 在模块目录中读取对应全限定类名的 JSON。每个重载独立记录，包含参数、返回类型、泛型、异常、废弃标记、Javadoc 摘要和源码行号。用 imports 对照模块 beans.json 中的全限定类名，定位 bean 包下的请求与响应源码。通配导入、嵌套类型和继承方法需继续查相应声明。

```shell
scripts/ai-docs/check.sh
grep -n -A12 '"name": "getPhoneNumber"' target/ai-reference/weixin-java-miniapp/cn.binarywang.wx.miniapp.api.WxMaUserService.json
```

## 维护与验证

使用 JDK 8（设置 JAVA_HOME 并将其 bin 加入 PATH）、Python 3.9+ 和 Bash。默认使用 Maven Wrapper，可用 MVN=mvn 指定本地 Maven。脚本打包七个场景 Starter 及其依赖，跳过项目测试，随后独立编译场景 Java 代码块，严格绑定配置页的 YAML，运行[业务示例测试](../examples/README.md)，检查文档链接并生成索引。全量测试由 Maven Tests 工作流负责。

索引扫描根 POM 声明的 weixin-java-* 模块中以 Service.java 结尾的源码文件，只记录公开顶层接口直接声明的非静态方法。未展开继承，未运行注解处理器。新增、移动或删除服务时运行 `scripts/ai-docs/check.sh --update`，审查并提交 modules.json 的差异。方法变更会在每次构建时重新提取，无需提交 target 下的文件。

完整检查先在临时目录生成索引，再整体替换 `target/ai-reference`。替换失败时会尝试恢复旧目录。正在使用索引的 Agent 如遇文件切换，请在生成结束后重试。维护旧版适配提示时，还需运行[已发布版本的兼容性回归](../evaluation.md#已发布版本的兼容性回归)。

已有 `weixin-java-common/target/ai-classpath.txt` 时，可用以下命令快速检查服务目录。第一条列出新增、删除、移动的接口，有差异时返回非零。第二条只更新 `docs/ai/reference/modules.json`。它复用 JDK 的声明解析器和已解析的 Gson 依赖，无需重新打包 Starter，也不会刷新 `target/ai-reference`。生成可分发的 MCP 索引前仍需运行完整检查。

```shell
python3 -B scripts/ai-docs/check.py --catalog-only
python3 -B scripts/ai-docs/check.py --catalog-only --update
git diff -- docs/ai/reference/modules.json
```

新增场景时在 scenarios 中使用独立可编译的 java 围栏代码块，类使用包级可见性，配置放在 configuration.md 的 yaml 代码块中，每个模块一段。仅使用占位符。配置绑定不验证远端凭据或微信后台权限。
