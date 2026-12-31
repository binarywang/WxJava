# 按业务项目版本选择 WxJava 接口

先在实际启动模块确认 Java、框架、账号模式和生效的 profile，再记录每个 WxJava 坐标的最终版本。父 POM、BOM、传递依赖或 Gradle 约束都可能改变最终结果。

## 1. 查解析结果

Maven 在业务模块运行，使用项目平时的 profile 和 settings。

```shell
mvn dependency:tree -Dverbose -Dincludes=com.github.binarywang
```

Gradle 在业务模块运行，Android 或自定义变体请替换为实际配置。

```shell
./gradlew dependencyInsight --dependency weixin-java-miniapp --configuration runtimeClasspath
```

涉及编译错误时也检查 compileClasspath。记录冲突中被选中的版本，排除仅用于测试的依赖。不要直接把根 POM 的版本属性或 develop 上的版本当成运行版本。

## 2. 查方法和属性

优先查看 IDE 跳转到的已解析类及同版源码 JAR。下面以小程序为例，在默认 Maven 本地仓库中核对公开签名。先将 WX_VERSION 设为上一步的实际版本，定制仓库请调整路径。

```shell
jar_dir="$HOME/.m2/repository/com/github/binarywang/weixin-java-miniapp/${WX_VERSION:?请设置实际版本}"
javap -public -classpath "$jar_dir/weixin-java-miniapp-$WX_VERSION.jar" cn.binarywang.wx.miniapp.api.WxMaUserService
```

源码缺失时按同版 Git 标签、同版 Javadoc、开发分支的顺序查阅。使用[服务目录](reference/README.md)定位类，再用实际依赖验证方法、参数顺序、返回类型和废弃标记。检查 Starter 的 Properties 与自动配置类，确认单账号和多账号的前缀、Bean 类型和条件。

| 现象 | 处理 |
|---|---|
| 手机号示例的双参数 getPhoneNumber 不存在 | 查同版重载及其身份校验语义。需要 OpenID 校验时不能静默退回单参数 |
| 支付 V3 示例编译失败 | 同时核对请求、枚举、结果及签名头所属包，避免混入 V2 或服务商模型 |
| 编译通过但启动报 NoSuchMethodError | 对比编译与运行依赖树、打包内容及容器共享库，定位实际加载的类 |
| Starter 配置不生效 | 查激活的配置、同版属性前缀和条件装配，排除重复手动初始化 |

## 3. 选择兼容方案

现有版本可满足需求时沿用。如必须升级，给出缺失能力、可验证的目标版本和影响范围，按[升级指南](../../skills/wxjava-upgrade-guide/SKILL.md)处理。保留原依赖与配置作为回退基线，运行受影响模块编译、启动和场景回归测试。报告中区分已验证版本与待确认版本。

## 升级前核对调用点

在目标版本的源码或文档包根目录运行 `python3 -B scripts/ai-docs/wxjava.py upgrade WxMaUserService --compare /path/to/old-bundle --method getPhoneNumber`。省略 `--method` 比较整个服务。MCP 启动时传入旧版目录后调用 `compare_versions`。

逐项核对 `items[].kind` 和 `action`。优先检查旧声明缺失和签名变化，再处理弃用提示和新增重载。索引按源码参数声明比较，参数改名可能同时出现 missing 和 added。无差异也不能保证运行时行为兼容，请在业务项目用目标 JAR 编译并复测。
