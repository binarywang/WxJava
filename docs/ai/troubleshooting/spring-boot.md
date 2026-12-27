# 服务注入失败或配置为空

适用于 Spring Boot Starter。先区分容器没有 Bean、同类型 Bean 过多、Bean 存在但参数为空三种情况。

1. 只查看启动模块依赖和激活的 profile。检查自动配置条件报告，确认选择了对应产品的单账号或 multi Starter。
2. 对照同版本 Properties 类。示例中小程序使用 wx.miniapp.appid，公众号使用 wx.mp.app-id。核对环境变量是否存在，不输出值。
3. 检查是否又手工创建了服务或配置存储。选择一个初始化入口。若自定义 Bean 使自动装配退让，应核实自定义实例是否完成初始化。

验证时以测试配置启动最小上下文，断言预期服务数量、配置对象及存储类型。切换 profile 再验证。参见[配置样例](../configuration.md)、[自动装配测试](https://github.com/binarywang/WxJava/commit/f778a1a83)和[历史问题 #2177](https://github.com/binarywang/WxJava/issues/2177)。
