# NoSuchMethodError 或 NoClassDefFoundError

适用于编译通过、启动或首次调用失败的项目。先读首个异常及 cause，区分类缺失、类初始化失败和方法签名不匹配。

1. 按[版本核对指南](../compatibility.md)记录引用方法的模块和提供该类的 JAR，比较编译、运行及最终打包版本。Java 8 可在本地测试启动时用 -verbose:class 查看加载来源。
2. 核查 BOM 覆盖、依赖排除、容器共享库和旧包残留。HTTP 客户端迁移需对照[升级指南](../../HTTPCLIENT_UPGRADE_GUIDE.md)与[历史变更 #3824](https://github.com/binarywang/WxJava/commit/e46da01cc)。
3. 仅调整已证实冲突的坐标，保留原依赖树作为回退依据。避免为解决单个缺类问题同时引入多个 HTTP 实现。

重新打包并从交付物启动，复跑首次触发错误的调用。确认实际加载版本与预期一致，并检查其他使用相同依赖的模块。
