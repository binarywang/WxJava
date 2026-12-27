---
name: wxjava-init
description: 为已有 Java 系统规划或实施首次微信接入。用户需求含糊、涉及多个产品或不确定登录入口、支付渠道、商户类型和账号模式时使用。已有故障用 wxjava-troubleshooter。
---

# 首次接入向导

1. 先读启动模块、实际依赖、配置键和相邻业务代码，记录已有认证、订单、消息、数据访问、缓存与异常处理方式。已启用 WxJava MCP 时用 diagnose_project 补充项目声明，使用 resolve_project_dependencies 核对真实 classpath。从相邻实现确认 JWT 或 Session、ORM、Redis 和事务边界，仅复用项目已有能力。不要输出配置值或索取密钥。
2. 选择 login、payment、messaging、authorization、transfer 或 account-mode。调用 guide_integration，传入 topic 与已确认的 answers。也可从 [决策目录](https://github.com/binarywang/WxJava/tree/develop/docs/ai/decisions) 读取同名 JSON。由 start 开始，选项首项为说明，@ 指向下一问题，! 表示需额外核实，其余项为场景 ID。合并 append，再按 next 继续。
3. 只有代码或用户已明确的选择才写入 answers。每轮仅询问尚未解决的业务问题，沿用之前答案。已有 OpenID 绑定时复用身份，不重复开发登录。分账、服务商、网站扫码等分支提示资料不足时先核对实际接口，不强套普通商户或公众号示例。
4. 有 plan_integration 时传入 topic 和已确认的 answers，按需用 build 选择启动模块，已有可信 classpath 时传 verify=true。先核实 notes，按 steps[].reuseEvidence 的文件与行号检查已有调用，再核对文件名候选，再用 steps 的验收项补测试。没有该工具时依据[场景表](https://github.com/binarywang/WxJava/blob/develop/docs/ai/README.md)列出选定模块、复用组件、配置占位符和验收项。已导出依赖且尚未预检时，用 preflight_scenario 逐个编译选定场景。使用 check_method_available 核对目标重载，优先匹配本地依赖。没有实际 JAR 时明确说明依据。
5. 仅咨询时给出方案。已要求实施时按同级 wxjava-integration-guide 的流程完成代码、配置和模拟测试。无该 Skill 时按场景验收项自行验证。未经授权不发真实消息或执行资金操作。说明待联调项。
