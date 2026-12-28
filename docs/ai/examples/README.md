# 运行微信业务示例

在 WxJava 仓库根目录运行。需要 Bash、Python 3.9+ 和 JDK 8，JAVA_HOME 与 PATH 指向同一 JDK。初次构建需要下载 Maven 依赖。无需配置微信凭据，测试不会向微信发送请求。

```shell
scripts/ai-docs/check.sh
```

已有本机 Maven 时也可运行 `MVN=mvn scripts/ai-docs/check.sh`。检查 TestNG 汇总中的失败数和跳过数是否均为零，再核对索引统计。只修改示例且已经完成过构建时，可以直接运行 `python3 scripts/ai-docs/check.py`。

脚本提取[场景指南](../README.md)中的 Java 类，再编译下面的业务代码和 TestNG 用例。每个用例都是一个入口，按实际调用顺序展示输入、SDK 返回值和应满足的业务条件。复制到自己的项目时需要同时带上对应指南的类。

| 流程 | 从哪里读起 | 输入和预期结果 |
|---|---|---|
| 小程序 | [入口](miniapp-login/MiniappFlowTest.java) · [账号与会话](miniapp-login/MiniappFlow.java) · [登录](../scenarios/miniapp-login.md) · [手机号](../scenarios/miniapp-phone.md) | 同一身份两次登录得到不同会话和同一账号。允许重复确认原号码，拒绝换绑或占用他人号码。缺少授权码或登录身份时不请求手机号 |
| 多租户小程序 | [入口](miniapp-login/MultiTenantPhoneTest.java) · [绑定](miniapp-login/MultiTenantPhone.java) · [多租户登录](../scenarios/multi-tenant.md) · [手机号](../scenarios/miniapp-phone.md) | 两个租户返回相同 OpenID 时拒绝跨租户绑定。核对手机号请求中的 code 和 openid、实际选中的 AppID 及异常后的线程清理 |
| 网页登录 | [入口](business/WebLoginTest.java) · [公众号](../scenarios/mp-oauth.md) · [网站扫码](../scenarios/website-login.md) · [企业微信](../scenarios/cp-oauth.md) | 核对网站授权地址、作用域和回调编码。模拟一次性 state 存储，拒绝跨会话、过期和重复回调。公众号要求 OpenID，企业内部登录要求成员 UserID |
| 公众号明文消息 | [入口](mp-message/MpFlowTest.java) · [接收与回复](../scenarios/mp-message.md) | GET 校验通过后回显，POST 文本交换收发方并回复，其他消息返回 success，签名不通过时拒绝处理 |
| 普通商户 V3 | [入口](wechat-pay/PaymentFlowTest.java) · [订单状态](wechat-pay/PaymentFlow.java) · [下单](../scenarios/pay-jsapi.md) · [只读查单](../scenarios/pay-order-query.md) · [通知](../scenarios/pay-notify.md) · [退款](../scenarios/pay-refund.md) | 只读查单不重复下单或退款。1000 分订单经通知和查单确认只入账一次，32 次重复提交也只成功一次。全额退款从处理中转为成功，重复结果不重复记账 |

[扩展场景测试](business/BusinessScenariosTest.java)还验证了[公众号订阅通知](../scenarios/mp-subscribe.md)的请求字段、消息 ID 与异常处理，Native、APP 和 H5 的下单返回类型，异常后的账号选择清理、JS-SDK 签名地址、开放平台授权方选择和小店商品数据类型。详见[扩展场景表](../business.md)。

## 迁移到业务系统

- 这些示例共用仓库构建和模拟数据。需要 Spring Boot 启动工程时，见[已有 Demo](../../../demo.md)和[环境变量配置](../configuration.md)。
- 每个 MiniappFlow 只对应一个应用。生产系统使用现有登录态、过期与注销机制，以数据库唯一约束保护绑定。示例仅演示首次绑定，不提供换绑。
- 多租户示例复用两篇指南中的 `MultiTenant` 与 `MiniappPhone`。从已认证的业务会话还原 `MultiTenant.Identity`，从可信路由读取租户。实现 `MultiTenantPhone.Bindings` 时按用户、租户和 AppID 查当前 OpenID，写入事务内重新核对绑定及号码归属。示例通过 Mock 模拟存储，需另测真实事务与并发冲突。
- 公众号示例模拟 SDK 的校验结果，仅覆盖明文模式。接入 HTTP 时还要限制正文大小、校验目标账号、处理重复事件，并使用真实 SDK 校验。
- PaymentFlow 仅表示一个订单和一次全额退款。入账及退款确认返回 true 表示首次变更。生产系统使用持久化事务与唯一约束，区分处理中、失败和超时，不能依赖进程锁。验签、证书加载及真实资金状态需要另外联调。
