---
name: wxjava
description: 在 Java 业务项目或 WxJava 源码仓库中处理微信相关任务。用户只说“用 WxJava 帮我接入、排错、升级或补接口”或需求跨模块时，用此入口选择专项指南。明确指定某个专项 Skill 时直接使用该项。
---

# WxJava 任务入口

先区分用户要修改的仓库和目标。只读咨询保持只读。业务项目优先核对实际依赖、框架和已有服务，SDK 开发先读仓库 AGENTS.md。

按当前任务选择下表一项。先读安装目录下同级对应的 SKILL.md，缺少时使用表中的仓库链接。相对路径以所选文件所在目录为准。无需安装其他 Skill 才能开始。离线且缺少资料时仅依赖本地已解析的类、源码和测试，说明无法验证的部分。

| 用户目标 | 专项指南 | 交付重点 |
|---|---|---|
| 首次接入，业务流程有待确认 | [wxjava-init](https://github.com/binarywang/WxJava/blob/develop/skills/wxjava-init/SKILL.md) | 按决策树逐项确认并复用现有架构 |
| 不清楚产品、依赖或账号模式 | [wxjava-module-selector](https://github.com/binarywang/WxJava/blob/develop/skills/wxjava-module-selector/SKILL.md) | 推荐模块与选择依据 |
| 在现有系统中实现登录、支付或消息等业务 | [wxjava-integration-guide](https://github.com/binarywang/WxJava/blob/develop/skills/wxjava-integration-guide/SKILL.md) | 复用业务架构，补测试及联调说明 |
| 检查已有业务接入是否正确 | [wxjava-integration-review](https://github.com/binarywang/WxJava/blob/develop/skills/wxjava-integration-review/SKILL.md) | 代码证据、业务影响与回归用例 |
| 已有功能报错或配置不生效 | [wxjava-troubleshooter](https://github.com/binarywang/WxJava/blob/develop/skills/wxjava-troubleshooter/SKILL.md) | 脱敏复现、定位并验证修复 |
| 切换版本、迁移旧接口 | [wxjava-upgrade-guide](https://github.com/binarywang/WxJava/blob/develop/skills/wxjava-upgrade-guide/SKILL.md) | 对比版本、兼容风险与回退步骤 |
| 给 WxJava 本身增加或修复接口 | [wxjava-api-contributor](https://github.com/binarywang/WxJava/blob/develop/skills/wxjava-api-contributor/SKILL.md) | 接口、实现、Bean、文档与回归测试 |

业务描述没有明确产品时，先查[能力索引](https://github.com/binarywang/WxJava/blob/develop/docs/ai/capabilities.json)的 clarifications 和 aliases。若本地有 WxJava 源码或 AI 文档包，可在其根目录执行 `python3 scripts/ai-docs/wxjava.py search "微信收款"`。按实际入口和前置条件筛选，不能把网站扫码登录直接当作公众号网页授权。

跨场景时按需继续，例如小程序登录后支付，先确认 miniapp 与 pay 的组合，再分别读取[业务场景表](https://github.com/binarywang/WxJava/blob/develop/docs/ai/README.md)中的登录和下单指南。业务项目缺少方法时先[核对版本](https://github.com/binarywang/WxJava/blob/develop/docs/ai/compatibility.md)，不要直接修改 SDK 或升级依赖。

只提供脱敏配置。说明版本依据、验证结果和未完成的真实联调。未经授权不发消息、下单或退款。
