# 查找 SDK 方法

可通过[本地 MCP Server](../mcp.md)按需查询方法和字段，或直接查阅下面的文件。

1. 在[服务目录](modules.json)中按模块或类名搜索。值是从仓库根目录出发的源码路径，可直接打开，无需构建。
2. 需要批量检索方法时，从对应提交的 AI docs 工作流下载 wxjava-api-index，或在仓库根目录运行下方命令。先比对 version.txt 与[业务项目的实际版本](../compatibility.md)。
3. 在模块目录中读取对应全限定类名的 JSON。每个重载独立记录，包含参数、返回类型、泛型、异常、废弃标记、Javadoc 摘要和源码行号。用 imports 对照模块 beans.json 中的全限定类名，定位 bean 包下的请求与响应源码。通配导入、嵌套类型和继承方法需继续查相应声明。

```shell
scripts/ai-docs/check.sh
grep -n -A12 '"name": "getPhoneNumber"' target/ai-reference/weixin-java-miniapp/cn.binarywang.wx.miniapp.api.WxMaUserService.json
```

## 查询实际编译的访问方法

在源码仓库生成索引后，或在解压的 AI 文档包中执行。只需 Python 3.9+，不需要 MCP 服务或业务凭据。

```sh
python3 scripts/ai-docs/wxjava.py bean WxPayConfig --accessor getMchId
python3 scripts/ai-docs/wxjava.py bean WxPayNotifyV3Result.DecryptNotifyResult --accessor getMchid
python3 scripts/ai-docs/wxjava.py bean WxPayRefundNotifyV3Result.Amount
```

前两项都返回 `java.lang.String`，但方法名的大小写不同。第三项列出字段、显式序列化注解和访问方法。类名支持全限定名及 `外部类.内部类`。同名类需要补全包名。可用 `--sdk-version` 选择已有的同版索引，`--cache` 指定本地缓存根目录。

- `fields` 取自源码声明，忽略 static、transient 和初始值。`accessors` 取自 SDK 模块编译后的 class 文件，包含 Lombok 生成的方法。配置类索引只含声明，没有运行时配置值。
- 只列出本类型直接声明、公开且非静态的常规 getter、布尔 is 方法和单参数 setter，过滤桥接及编译器合成方法。重载逐项返回，参数及返回值使用类型擦除后的名称。没有展开父类、流式访问器或序列化策略。
- 旧版索引、缺少编译产物、产物早于源码或类型不公开时，可能没有 `accessors`。此时不要从字段名推断方法。先核对版本，再用 [MCP 的 check_method_available](../mcp.md) 检查实际 JAR，或用业务模块的依赖编译验证。

## 维护与验证

使用 JDK 8（设置 JAVA_HOME 并将其 bin 加入 PATH）、Python 3.9+ 和 Bash。默认使用 Maven Wrapper，可用 MVN=mvn 指定本地 Maven。脚本打包七个场景 Starter 和十个 SDK 模块，跳过项目测试，随后独立编译场景 Java 代码块，严格绑定配置页的 YAML，运行[业务示例测试](../examples/README.md)，检查文档链接并生成索引。全量测试由 Maven Tests 工作流负责。

索引扫描根 POM 声明的 weixin-java-* 模块中以 Service.java 结尾的源码文件，服务索引只记录公开顶层接口直接声明的非静态方法。源码解析不运行注解处理器。Bean 和配置类的访问方法由脚本读取本轮构建的字节码补充，构建前请确认使用同一份源码。新增、移动或删除服务时运行 `scripts/ai-docs/check.sh --update`，审查并提交 modules.json 的差异。方法变更会在每次构建时重新提取，无需提交 target 下的文件。

完整检查先在临时目录生成索引，再整体替换 `target/ai-reference`。替换失败时会尝试恢复旧目录。正在使用索引的 Agent 如遇文件切换，请在生成结束后重试。维护旧版适配提示时，还需运行[已发布版本的兼容性回归](../evaluation.md#已发布版本的兼容性回归)。

完整索引中的 `deprecated-methods.json` 汇总同一服务中所有重载都已弃用的方法名。[项目诊断](../doctor.md)优先读取这一份文件。使用不含该文件的旧版文档包时，工具从各服务的 JSON 现算相同结果。更新 SDK 后请重新生成完整索引，`--catalog-only` 只核对服务目录。

在刚克隆的仓库中，用 JDK 8 和 Python 3.9+ 即可离线核对目录。设置 `JAVA_HOME` 并将其 `bin` 加入 `PATH`，在仓库根目录运行第一条命令。它会列出新增、删除和移动的接口，目录有差异时返回非零。确认差异属于本次修改后，再执行第二条命令并审阅 Git 差异。

```shell
python3 -B scripts/ai-docs/check.py --catalog-only
python3 -B scripts/ai-docs/check.py --catalog-only --update
git diff -- docs/ai/reference/modules.json
```

快速检查与完整索引共用 JDK 源码解析器，无需 Maven、下载依赖或已有构建产物。`--update` 只更新服务目录，遇到源码语法错误会保留原目录。方法、Bean 和配置字段仍需通过完整检查生成，发布 MCP 索引前运行 `scripts/ai-docs/check.sh`。

新增场景时在 scenarios 中使用独立可编译的 java 围栏代码块，类使用包级可见性，配置放在 configuration.md 的 yaml 代码块中，每个模块一段。仅使用占位符。配置绑定不验证远端凭据或微信后台权限。
