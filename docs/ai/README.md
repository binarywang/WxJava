# 在已有 Java 系统中接入微信

**[五分钟快速体验](quickstart.md)** · [复制业务需求](quickstart.md#选择业务需求) · [配置编程助手](quickstart.md#配置编程助手)

[首次接入与独立安装](onboarding.md) · [连接本地 MCP Server](mcp.md) · [本地项目诊断](doctor.md) · [Agent 接入评测](evaluation.md) · [业务关键词搜索与安装](tools.md) · [能力索引](capabilities.json) · [统一 Skill](../../skills/wxjava/SKILL.md) · [核对版本](compatibility.md) · [查询 API](reference/README.md)

[补充接入指南](business.md)列出 [Redis 共享令牌](scenarios/shared-redis.md)、[公众号多账号](scenarios/multi-account.md)和 [HTTP 正向代理](scenarios/http-proxy.md)。[组合流程](workflows.md)说明登录后绑定手机号、登录后支付、授权与租户隔离、支付通知和跨应用身份关联。

在业务项目中可[按实际 SDK 版本适配](onboarding.md#按实际版本适配)、[检查跨模块调用](onboarding.md#跨模块检查)、[比较接入前后变化](onboarding.md#增量验收)并[生成交付清单](onboarding.md#生成交付清单)。

## 登录、消息与支付基础场景

下表中的场景都可[读取或导出 Controller、Service、配置和 MockMvc 测试](templates/README.md)。支持 TestNG 和 JUnit 5。可以先[在独立 Maven 工程运行测试](templates/README.md#独立运行-mockmvc-测试)，再[用实际项目依赖预检模板](templates/README.md#用业务项目的依赖预检)。

先选业务场景，再按[框架和账号选择依赖与配置](configuration.md)。下表列出注入的服务及调用入口。场景中的 Java 类放在业务项目的微信适配层，由现有服务传入 SDK 实例。示例演示 SDK 调用，认证、事务和 HTTP 响应由宿主项目负责。

| 业务场景 | 模块简称 | 服务 | 调用入口 |
|---|---|---|---|
| [小程序登录](scenarios/miniapp-login.md) | miniapp | `WxMaService` | `getUserService().getSessionInfo` |
| [小程序多租户登录](scenarios/multi-tenant.md) | ma | `WxMaMultiServices` | `getWxMaService(tenant).getUserService().getSessionInfo` |
| [小程序获取手机号](scenarios/miniapp-phone.md) | miniapp | `WxMaService` | `getUserService().getPhoneNumber` |
| [小程序订阅消息](scenarios/miniapp-subscribe.md) | miniapp | `WxMaService` | `getSubscribeService().sendSubscribeMsg` |
| [生成小程序码](scenarios/miniapp-code.md) | miniapp | `WxMaService` | `getQrcodeService().createWxaCodeUnlimitBytes` |
| [小程序文本内容安全](scenarios/miniapp-content.md) | miniapp | `WxMaService` | `getSecurityService().checkMessage` |
| [小程序物流助手查轨迹](scenarios/miniapp-logistics.md) | miniapp | `WxMaService` | `getExpressService().getPath` |
| [第三方平台授权](scenarios/open-authorize.md) | open | `WxOpenService` | `getPreAuthUrl / getQueryAuth` |
| [代公众号读取菜单](scenarios/open-mp.md) | open | `WxOpenService` | `getWxMpServiceByAppid / menuGet` |
| [代小程序生成小程序码](scenarios/open-miniapp.md) | open | `WxOpenService` | `getWxMaServiceByAppid / createWxaCodeUnlimitBytes` |
| [微信小店商品比价](scenarios/store-product.md) | store | `WxStoreService` | `getProductService().getProduct` |
| [微信小店订单发货](scenarios/store-delivery.md) | store | `WxStoreService` | `getOrderService().deliveryOrder` |
| [微信小店售后查询](scenarios/store-after-sale.md) | store | `WxStoreService` | `getAfterSaleService().get` |
| [微信小店订单查询](scenarios/store-order.md) | store | `WxStoreService` | `getOrderService().getOrder` |
| [网站应用微信扫码登录](scenarios/website-login.md) | mp（原生 SDK） | `WxMpService` | `buildQrConnectUrl / getOAuth2Service().getAccessToken` |
| [公众号网页授权登录](scenarios/mp-oauth.md) | mp | `WxMpService` | `getOAuth2Service().buildAuthorizationUrl / getAccessToken` |
| [公众号 JS-SDK 签名](scenarios/mp-js-sdk.md) | mp | `WxMpService` | `createJsapiSignature` |
| [公众号订阅通知](scenarios/mp-subscribe.md) | mp | `WxMpService` | `getSubscribeMsgService().send` |
| [公众号菜单管理](scenarios/mp-menu.md) | mp | `WxMpService` | `getMenuService().menuGet / menuCreate` |
| [公众号用户标签](scenarios/mp-tags.md) | mp | `WxMpService` | `getUserTagService().batchTagging` |
| [公众号模板消息](scenarios/mp-template.md) | mp | `WxMpService` | `getTemplateMsgService().sendTemplateMsg` |
| [公众号消息接收与回复](scenarios/mp-message.md) | mp | `WxMpService` | `checkSignature / WxMpXmlMessage.fromXml` |
| [企业微信网页授权](scenarios/cp-oauth.md) | cp | `WxCpService` | `getOauth2Service().buildAuthorizationUrl / getUserInfo` |
| [企业微信通讯录同步（部门）](scenarios/cp-directory.md) | cp | `WxCpService` | `getDepartmentService().list` |
| [企业微信客户联系](scenarios/cp-customers.md) | cp | `WxCpService` | `getExternalContactService().listExternalContacts` |
| [企业微信群机器人](scenarios/cp-robot.md) | cp | `WxCpService` | `getGroupRobotService().sendText` |
| [企业微信应用消息](scenarios/cp-message.md) | cp | `WxCpService` | `getMessageService().send` |
| [微信支付 V3 JSAPI 下单](scenarios/pay-jsapi.md) | pay | `WxPayService` | `createOrderV3 / queryOrderV3` |
| [普通商户 V3 Native 扫码支付](scenarios/pay-native.md) | pay | `WxPayService` | `createOrderV3(NATIVE)` |
| [微信外移动浏览器 H5 支付](scenarios/pay-h5.md) | pay | `WxPayService` | `createOrderV3(H5)` |
| [原生移动应用 APP 支付](scenarios/pay-app.md) | pay | `WxPayService` | `createOrderV3(APP)` |
| [新版商家转账](scenarios/pay-transfer.md) | pay | `WxPayService` | `getTransferService().transferBills / getBillsByOutBillNo` |
| [V3 交易账单下载](scenarios/pay-bill.md) | pay | `WxPayService` | `applyTradeBill / downloadBill` |
| [微信支付 V3 只读查单](scenarios/pay-order-query.md) | pay | `WxPayService` | `queryOrderV3` |
| [微信支付 V3 支付成功回调](scenarios/pay-notify.md) | pay | `WxPayService` | `parseOrderNotifyV3Result` |
| [微信支付 V3 申请退款与确认](scenarios/pay-refund.md) | pay | `WxPayService` | `refundV3 / refundQueryV3` |
| [微信支付 V3 只读分账查询](scenarios/pay-profit-sharing-query.md) | pay | `WxPayService` | `getProfitSharingService().profitSharingQueryV3` |
| [微信支付 V3 只读退款查询](scenarios/pay-refund-query.md) | pay | `WxPayService` | `refundQueryV3` |
| [微信支付 V3 退款结果通知](scenarios/pay-refund-notify.md) | pay | `WxPayService` | `parseRefundNotifyV3Result` |

已有支付订单只需查询状态时，使用[微信支付 V3 只读查单](scenarios/pay-order-query.md)，无需重新下单。

其他产品见[完整模块表](../../README.md#模块选型)。公众号网页授权与小程序登录的 code 不互通。小程序支付也使用 pay 模块，需要登录身份时再组合 miniapp。

## Agent 执行顺序

1. 检查启动模块、依赖树、激活的配置、认证与持久化实现。识别单账号或多账号、单节点或集群。仅询问仓库无法判断且影响实现的业务选择，例如首次登录能否自动注册。
2. 用 Maven 的 `mvn dependency:tree -Dincludes=com.github.binarywang` 或 Gradle 的 `./gradlew dependencies --configuration runtimeClasspath` 确认实际版本。示例基于本仓库对应提交，使用文档包时先核对 manifest.json，优先核对已解析依赖的源码、同版本标签和 Javadoc。不要默认升级或照搬开发分支。
3. 复用现有 Bean、用户绑定、订单、异常转换和日志脱敏策略。只提交配置占位符，不记录原始请求、令牌、手机号或支付密钥。
4. 在业务模块编译，按每篇验收项写 Mock 测试。没有真实凭据也可验证请求参数、失败分支和幂等。单独列出微信后台配置、待联调项和实际运行结果，未经授权不向真实用户发消息或发起支付、退款。

[运行示例](examples/README.md) · [常见错误](troubleshooting/README.md) · [接入检查](../../skills/wxjava-integration-review/SKILL.md)

[查看接入 Skill](../../skills/wxjava-integration-guide/SKILL.md) · [排查问题](../../skills/wxjava-troubleshooter/SKILL.md)
