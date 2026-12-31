# 只读诊断业务项目

在 WxJava 源码或解压后的 AI 文档包根目录运行，参数是业务项目路径。需要 Python 3.9+。

```shell
python3 scripts/ai-docs/wxjava.py doctor /path/to/my-app
```

工具只读取本地文件，不执行目标项目的构建、插件或 Java 代码。输出 JSON，按最近的构建文件归属模块。每个项目列出 Java、框架、WxJava 依赖、模块及接入模式。报告不回显配置值或源码行，外发报告前仍应检查项目路径和版本信息。

## 如何解读

- analysis 为 declared-only。java 和 frameworks 来自构建声明。null 表示没有识别出具体版本，不代表依赖不存在。运行版本按[兼容性指南](compatibility.md)核实。
- `indexVersion` 表示本次检查弃用方法所用的索引版本。为 `null` 时未加载索引，不能据此判断项目没有使用弃用接口。生成索引期间若发生目录切换，诊断会丢弃本轮结果并重新读取。若反复切换导致读取失败，请在构建结束后重试。
- modules 中 sdk 表示直接依赖核心模块，single 和 multi 表示单账号与多账号的 Starter 或插件。
- `mpAesKeyDeclared: true` 表示模块配置中声明了 `wx.mp.aes-key`，包括空值和未激活的 profile。诊断不读取运行时绑定结果。未出现该字段时，仍需核对外部配置和手动装配。参见[公众号回调模式确认](scenarios/mp-message.md#安全模式与兼容模式)。
- findings 提供相对文件、行号和提示。发现候选问题时命令仍成功退出。没有可识别的 Maven 或 Gradle 构建文件时退出并给出错误。
- indexVersion 为 null 时不会检查弃用调用。源码仓库先运行 scripts/ai-docs/check.sh 生成索引。文档包自带索引，若版本与业务应用不同，请按实际版本确认。

| code | 核对方法 |
|---|---|
| mixed_declared_versions | 版本声明不一致，检查 BOM 管理与最终依赖树 |
| runtime_version_mismatch | 同一组件的编译和运行时请求了不同固定版本。未提供实际类路径时，`--sdk-version auto` 会要求核对。见[对比运行时版本](#对比运行时版本) |
| mixed_account_modes | 同产品引用两种账号模式，核对条件装配与启动模块 |
| runtime_only_dependency | 此模块只在 Maven `runtime` 或 Gradle `runtimeOnly` 等运行时范围声明了该 WxJava 依赖。主代码直接使用 SDK 时先检查编译类路径，必要时调整原声明，避免重复添加 |
| compile_only_dependency | 只发现 [Maven `provided`](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html) 或 [Gradle `compileOnly`、`compileOnlyApi`](https://docs.gradle.org/current/userguide/java_library_plugin.html)。可复用编译依赖，上线前还要核对启动模块的运行时类路径和容器实际提供的 SDK 版本 |
| gradle_constraint_only | 只找到该组件的 [Gradle 版本约束](https://docs.gradle.org/current/userguide/dependency_constraints.html)。检查业务模块的 `compileClasspath`，确认 SDK 是否由其他依赖引入 |
| miniapp_prefix_mismatch | 小程序单账号通常用 wx.miniapp，多账号用 wx.ma；按[配置样例](configuration.md)核对激活的 profile |
| manual_service_with_starter | 同时发现框架集成和手动创建服务。检查是否有意覆盖、是否在不同条件生效 |
| deprecated_in_index | 在索引中该服务的同名方法均已弃用。确认实际调用的类型和版本后再迁移 |
| unresolved_gradle_catalog | 查看下方[Gradle 版本目录](#gradle-版本目录)，检查读取环境、目录位置、别名与版本引用。缺少信息时先导出启动模块的实际 classpath |
| unreadable_build / unreadable_source | 检查 XML 语法及 UTF-8 编码，报告不完整 |

## Maven 多模块项目

传入同时包含父 POM 和业务模块的项目根目录。只传子目录时，工具不会向上读取目录外的父项目。先在 `projects` 中找到业务模块，再看以下字段。

- `mavenParents` 按从近到远列出已核对的本地父 POM 相对路径。省略 `relativePath` 时使用 `../pom.xml`，空的 `<relativePath/>` 禁用本地查找。只采用扫描范围内、父项目坐标逐项匹配的 POM，最多追溯 16 层。
- 支持 [Maven CI 版本占位符](https://maven.apache.org/guides/mini/guide-maven-ci-friendly.html)。父项目的版本与子模块 `parent.version` 必须写成相同的表达式，如 `${revision}` 或 `${revision}${sha1}${changelist}`。若两边写法不同，或需要构建参数才能确定 SDK 版本，请使用实际 classpath。
- SDK 版本显式引用 `${project.version}` 时，按当前模块的项目版本解析。当前模块未写 `version` 时使用其 `parent.version`，例如[小程序 Starter](../../spring-boot-starters/wx-java-miniapp-spring-boot-starter/pom.xml)。缺少 SDK 版本和管理声明时，工具不会自动套用业务项目版本。
- `java`、`frameworks` 和 `dependencies` 会参考父子 POM 的简单属性、Spring Boot 父项目、直接依赖及 `dependencyManagement`。子项目可以覆盖同名属性和依赖声明。仅将没有分类器的普通 JAR 作为 SDK 依赖，避免误用源码包和测试包。
- 仅管理某个 SDK 的版本不会让它出现在 `modules` 中。导入的 BOM 只显示声明，工具不会下载或展开它。遇到无法解析的属性、外部父项目或 profile 时，请核实实际依赖树。

例如 [litemall 的父 POM](https://github.com/linlinjava/litemall/blob/a1ef964a718b7277925b19ea26afe78ea3a1d325/pom.xml) 管理小程序和支付模块的版本，[微信业务模块](https://github.com/linlinjava/litemall/blob/a1ef964a718b7277925b19ea26afe78ea3a1d325/litemall-wx-api/pom.xml) 直接声明这两个依赖。对该版本的项目根目录运行诊断，`litemall-wx-api/pom.xml` 应显示 Java 1.8、Spring Boot 2.1.5.RELEASE 和两个 4.1.0 依赖。启动模块 `litemall-all` 只引用业务模块时，继续按[跨模块检查](onboarding.md#跨模块检查)确认哪些依赖实际参与运行。

## Gradle 版本目录

从包含 `settings.gradle` 或 `settings.gradle.kts` 的构建根目录诊断。工具只读取扫描范围内最近的构建根目录下的 `gradle/libs.versions.toml`。遇到嵌套构建会停止向上查找。Python 3.11+ 使用内置 TOML 解析器，Python 3.9 和 3.10 的 CLI 可在工具虚拟环境安装 `python3 -m pip install 'tomli>=2,<3'`。MCP 安装时会按 Python 版本引入所需依赖。

例如，项目的 `gradle/libs.versions.toml` 有如下声明。

```toml
[versions]
wx = "4.8.7.B"

[libraries]
wx-mini = { module = "com.github.binarywang:wx-java-miniapp-spring-boot-starter", version.ref = "wx" }
wx-open = "com.github.binarywang:weixin-java-open:4.1.0"
```

业务模块 `shop/build.gradle` 只在主代码里使用小程序 Starter。

```groovy
dependencies {
  implementation libs.wx.mini
  testImplementation(libs.wx.open)
}
```

运行 `python3 scripts/ai-docs/wxjava.py doctor /absolute/shop-project`。该模块的 `gradleCatalog` 指向目录文件，`modules.miniapp` 为 `["single"]`。`dependencies` 只包含小程序 Starter 及其声明版本 4.8.7.B。Agent 可以据此复用已有 Starter，无需再添加一条字符串坐标。

- 支持 Groovy、Kotlin DSL 中直接引用的 `libs.*`、`libs.bundles.*` 和启用的 Spring Boot 插件别名。支持字符串坐标、`module`、`group` 与 `name`、简单版本和 `version.ref`。未引用的库不计入结果。
- 出现 `unresolved_gradle_catalog` 时，`detail` 为 `reader` 表示缺少解析器，`missing` 表示未找到可用的普通文件，`invalid` 表示格式或读取错误，`alias` 或 `version` 表示别名或版本未能解析。已识别的坐标保留，未核实的版本显示为 null。仅凭这类声明无法使用 `--sdk-version auto`，可传入[实际依赖清单](onboarding.md#核对实际版本)。
- 自定义目录名、动态脚本、复杂版本约束、BOM 最终选定的版本和传递依赖需要核对 Gradle 的实际解析结果。

## 对比运行时版本

例如 Gradle 项目通过 `compileOnly` 引入支付 SDK 4.8.7.B，又通过 `runtimeOnly` 请求 4.1.0。仅编译成功无法确认部署时使用的 SDK。诊断只对同一组件的明确版本发出冲突提示，动态表达式和 Gradle 最终选择的版本需在项目中核实。

将下列命令中的 `:app` 换成实际启动模块。对比同一组件在两份报告中的选定版本和依赖来源，必要时调整版本约束并重新导出类路径。

```shell
./gradlew :app:dependencyInsight --dependency weixin-java-pay --configuration compileClasspath
./gradlew :app:dependencyInsight --dependency weixin-java-pay --configuration runtimeClasspath
```

## 检查边界

在多模块项目中，根构建里的 `id("org.springframework.boot") version "3.2.5" apply false` 只声明插件版本。诊断会按[插件实际应用范围](https://docs.gradle.org/current/userguide/plugins_intermediate.html)区分模块。子模块直接启用 `id("org.springframework.boot")` 时，即使省略版本也会识别为 Spring Boot。未能从当前模块确定版本时报告为 null。通过约定插件或动态脚本启用框架时，仍需检查启动模块。

例如 `dependencies { constraints { implementation("com.github.binarywang:weixin-java-pay:4.8.0") } }` 只限制版本。诊断会提示 `gradle_constraint_only`，不会据此建议复用支付 SDK 或自动选择 4.8.0 指南。确认编译类路径缺失后，在 `constraints` 外声明实际依赖。版本由约束、BOM 等管理时，按构建解析结果核对。

如果业务库通过 `compileOnly` 编译，启动应用负责提供 SDK，先检查启动应用。对同一模块、同一组件同时声明了 `compileOnly` 和 `runtimeOnly` 时，诊断不会提示单一范围缺失。仍应对比两份类路径的版本，确认与部署环境一致。

Gradle 支持常见字符串坐标、Spring Boot 插件声明、`implementation`、`api`、`compileOnly` 等写法，以及 `platform` 和 `enforcedPlatform` 引入的 WxJava、Spring Boot BOM。注释、示例字符串、测试依赖和仅供运行时使用的声明不会作为主代码可复用的依赖。使用 `provided` 或 `compileOnly` 时还要确认部署环境如何提供 SDK。

诊断不会生成完整的 effective POM，也不解析动态脚本或传递依赖。扫描 application 或 app 开头的常规 properties、分层 YAML 配置，不解析配置中心、运行参数或 YAML 合并。Java 调用检查基于文本，不能替代编译器类型分析。跳过隐藏目录、构建输出、符号链接和 test 目录下的源码。结果仅供定位，不能据此自动删除 Bean 或升级依赖。

确定现象后可转到[排障知识库](troubleshooting/README.md)或[业务接入检查 Skill](../../skills/wxjava-integration-review/SKILL.md)。

## 冲突排查顺序

先按启动模块查看 `mixed_declared_versions`、`runtime_version_mismatch` 和 `mixed_account_modes`，核对实际依赖树及账号模式。再按 findings 中的文件和行号排查以下线索。

- `duplicate_wx_property` 表示同一文档中微信配置键在忽略大小写、连字符和下划线后重复。分文档和列表项不互相比较，结果不包含配置值。
- `duplicate_wx_bean` 表示同一模块中存在同名的微信 Service 工厂方法。只识别未显式命名的简单 Java `@Bean` 声明。核对 profile、条件注解和扫描范围后再决定是否合并，不能仅凭静态提示删除 Bean。
