# 只读诊断业务项目

在 WxJava 源码或解压后的 AI 文档包根目录运行，参数是业务项目路径。需要 Python 3.9+。

```shell
python3 scripts/ai-docs/wxjava.py doctor /path/to/my-app
```

工具只读取本地文件，不执行目标项目的构建、插件或 Java 代码。输出 JSON，按最近的构建文件归属模块。每个项目列出 Java、框架、WxJava 依赖、模块及接入模式。报告不回显配置值或源码行，外发报告前仍应检查项目路径和版本信息。

## 如何解读

- analysis 为 declared-only。java 和 frameworks 来自构建声明。null 表示没有识别出具体版本，不代表依赖不存在。运行版本按[兼容性指南](compatibility.md)核实。
- modules 中 sdk 表示直接依赖核心模块，single 和 multi 表示单账号与多账号的 Starter 或插件。
- findings 提供相对文件、行号和提示。发现候选问题时命令仍成功退出。没有可识别的 Maven 或 Gradle 构建文件时退出并给出错误。
- indexVersion 为 null 时不会检查弃用调用。源码仓库先运行 scripts/ai-docs/check.sh 生成索引。文档包自带索引，若版本与业务应用不同，请按实际版本确认。

| code | 核对方法 |
|---|---|
| mixed_declared_versions | 版本声明不一致，检查 BOM 管理与最终依赖树 |
| mixed_account_modes | 同产品引用两种账号模式，核对条件装配与启动模块 |
| runtime_only_dependency | 此模块只在 Maven `runtime` 或 Gradle `runtimeOnly` 等运行时范围声明了该 WxJava 依赖。主代码直接使用 SDK 时先检查编译类路径，必要时调整原声明，避免重复添加 |
| miniapp_prefix_mismatch | 小程序单账号通常用 wx.miniapp，多账号用 wx.ma；按[配置样例](configuration.md)核对激活的 profile |
| manual_service_with_starter | 同时发现框架集成和手动创建服务。检查是否有意覆盖、是否在不同条件生效 |
| deprecated_in_index | 在索引中该服务的同名方法均已弃用。确认实际调用的类型和版本后再迁移 |
| unreadable_build / unreadable_source | 检查 XML 语法及 UTF-8 编码，报告不完整 |

## Maven 多模块项目

传入同时包含父 POM 和业务模块的项目根目录。只传子目录时，工具不会向上读取目录外的父项目。先在 `projects` 中找到业务模块，再看以下字段。

- `mavenParents` 按从近到远列出已核对的本地父 POM 相对路径。省略 `relativePath` 时使用 `../pom.xml`，空的 `<relativePath/>` 禁用本地查找。只采用扫描范围内、父项目坐标逐项匹配的 POM，最多追溯 16 层。
- `java`、`frameworks` 和 `dependencies` 会参考父子 POM 的简单属性、Spring Boot 父项目、直接依赖及 `dependencyManagement`。子项目可以覆盖同名属性和依赖声明。仅将没有分类器的普通 JAR 作为 SDK 依赖，避免误用源码包和测试包。
- 仅管理某个 SDK 的版本不会让它出现在 `modules` 中。导入的 BOM 只显示声明，工具不会下载或展开它。遇到无法解析的属性、外部父项目或 profile 时，请核实实际依赖树。

例如 [litemall 的父 POM](https://github.com/linlinjava/litemall/blob/a1ef964a718b7277925b19ea26afe78ea3a1d325/pom.xml) 管理小程序和支付模块的版本，[微信业务模块](https://github.com/linlinjava/litemall/blob/a1ef964a718b7277925b19ea26afe78ea3a1d325/litemall-wx-api/pom.xml) 直接声明这两个依赖。对该版本的项目根目录运行诊断，`litemall-wx-api/pom.xml` 应显示 Java 1.8、Spring Boot 2.1.5.RELEASE 和两个 4.1.0 依赖。启动模块 `litemall-all` 只引用业务模块时，继续按[跨模块检查](onboarding.md#跨模块检查)确认哪些依赖实际参与运行。

## 检查边界

Gradle 支持常见字符串坐标、Spring Boot 插件声明、`implementation`、`api`、`compileOnly` 等写法，以及 `platform` 和 `enforcedPlatform` 引入的 WxJava、Spring Boot BOM。注释、示例字符串、测试依赖和仅供运行时使用的声明不会作为主代码可复用的依赖。使用 `provided` 或 `compileOnly` 时还要确认部署环境如何提供 SDK。

诊断不会生成完整的 effective POM，也不解析动态脚本、版本目录或传递依赖。扫描 application 或 app 开头的常规 properties、分层 YAML 配置，不解析配置中心、运行参数或 YAML 合并。Java 调用检查基于文本，不能替代编译器类型分析。跳过隐藏目录、构建输出、符号链接和 test 目录下的源码。结果仅供定位，不能据此自动删除 Bean 或升级依赖。

确定现象后可转到[排障知识库](troubleshooting/README.md)或[业务接入检查 Skill](../../skills/wxjava-integration-review/SKILL.md)。
