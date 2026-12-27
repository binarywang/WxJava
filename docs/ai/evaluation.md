# 评测 Agent 的小程序登录接入

目标是比较同一任务在不同项目声明下的首次交付结果。六组用例共享一个小程序登录契约，使用本地 SDK 和 Mockito。需要完整 WxJava 源码、Python 3.9+、JAVA_HOME 指向 JDK 8、JAVA17_HOME 指向 JDK 17。运行前让 PATH 使用 JDK 8。

| 用例 | 项目声明 | 预期依赖 |
|---|---|---|
| java | 原生 Maven、Java 8 | weixin-java-miniapp |
| boot2 | Spring Boot 2、Java 8 | wx-java-miniapp-spring-boot-starter |
| boot3 | Spring Boot 3、Java 17 | wx-java-miniapp-spring-boot-starter |
| gradle | Gradle、Java 8 | weixin-java-miniapp |
| solon | Solon、Java 8 | wx-java-miniapp-solon-plugin |
| multi | Spring Boot 2、多个小程序 | wx-java-miniapp-multi-spring-boot-starter |

## 运行参考实现

在仓库根目录运行。首次构建需要 Maven 依赖，后续评测不调用微信或模型接口。

```shell
scripts/ai-docs/check.sh
python3 -B scripts/ai-docs/evaluate.py baseline
```

baseline 在临时目录生成参考答案并运行验收。通过只表示参考实现满足验收条件。缺少对应 JDK 时该用例标记 not_run，整组不会被报告为通过。

## 测试实际 Agent

1. 生成空白样例目录。命令拒绝覆盖已存在的目录。

```shell
python3 -B scripts/ai-docs/evaluate.py prepare target/wxjava-trial
```

2. 每次只把一个子目录交给待测 Agent，给出同一指令“请按 TASK.md 完成当前项目的微信接入”。不要给它看参考答案。每个模型、提示词或 Skill 版本使用独立的新目录，记录模型版本、文档版本、是否允许联网和首轮结果。
3. 审阅候选 Java 源码后再评分。评分器在临时目录中编译并执行候选代码，**没有进程沙箱**。只对可信代码使用 --trusted。可指定单个用例，省略 --case 时评测全部。

```shell
python3 -B scripts/ai-docs/evaluate.py score target/wxjava-trial --case boot2 --trusted
```

## 指标与边界

- dependencies 比较声明的坐标、版本和 Java 目标。scope 检查约定源文件集合、既有会话组件与任务说明是否保持不变。
- compile 使用仓库构建得到的 Java 类路径编译候选适配器和验收代码。behavior 检查 code 兑换、已有会话服务复用、重复登录、不同应用与用户隔离、空身份拒绝。
- 只有四项都满足才计入 passed。首次成功率使用未修订的第一次评分，修复后的报告另存。未执行和超时需要单独说明。
- 工具不执行候选项目构建脚本，不检查所有构建脚本改动，也不启动 Spring Boot、Solon 或 Gradle。框架配置、真实多租户服务选择、数据库并发和线上微信权限需另行验证。用例中调用方已经选择目标服务。

[只读项目诊断](doctor.md) · [离线业务流程测试](examples/README.md)
