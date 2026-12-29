# Java 接入模板

## Java 配置与账号选择

[公众号多账号](../scenarios/multi-account.md)按实际依赖导出[菜单读取服务](multi-account/MultiAccountService.java)及[原生 SDK 测试](multi-account/MultiAccountTest.java)或[组件测试](multi-account/registry/MultiAccountTest.java)。`multi-account` 单独导出，复用宿主已有服务。使用多账号 Starter 或 Solon 时必须提供对应依赖清单，不能将原生切换代码套到组件返回的服务上。

[Redis 共享公众号令牌](../scenarios/shared-redis.md)提供[初始化代码](shared-redis/SharedRedisService.java)和[离线测试](shared-redis/SharedRedisTest.java)。用 `template shared-redis` 单独导出，支持 `all`、`service`、`test`。可指定 Java 包名、TestNG 或 JUnit 5。独立 Maven 工程沿用测试依赖版本管理，只引入公众号 SDK 和测试依赖，无需启动 Spring、Redis 或访问微信。

[公众号 HTTP 正向代理](../scenarios/http-proxy.md)用 `template http-proxy` 导出[初始化代码](http-proxy/HttpProxyService.java)和[请求测试](http-proxy/HttpProxyTest.java)。已有单账号 Starter 的项目可直接合并指南中的配置，避免重复初始化。

## Spring MVC 接入模板

返回业务对象的 JSON 接口在映射上声明 `produces = "application/json"`，避免宿主同时加载 XML 转换器时默认响应格式变化。客户端可发送 `Accept: application/json`。仅接受 XML 的请求会在进入这些方法前收到 406。微信回调仍按各自协议应答。

适用于使用 Spring MVC 和 Spring Boot Starter 的项目。`multi-tenant` 使用小程序多账号 Starter，`miniapp-phone` 支持单账号和多账号，`website-login` 直接使用 `weixin-java-mp` 和模板自定义的 `wx.website`，其余模板使用对应产品的单账号 Starter。每个模板包含 Controller、Service、MockMvc 测试和使用环境变量的配置片段。先按[实际依赖版本](../onboarding.md#核对实际版本)核对 SDK 和装配方式，保留项目现有包名、路由、业务组件与异常规范。

| 场景 | 入口 | 需要业务系统提供的实现 |
|---|---|---|
| [miniapp-login](../scenarios/miniapp-login.md) | [POST /wechat/miniapp/login](miniapp-login/MiniappLoginController.java) | [MiniappLoginService.Sessions](miniapp-login/MiniappLoginService.java) 对接账号绑定和会话签发 |
| [multi-tenant](../scenarios/multi-tenant.md) | [POST /wechat/miniapp/login](multi-tenant/MultiTenantController.java) | 可信路由设置 `verifiedTenant`，[MultiTenantService.Sessions](multi-tenant/MultiTenantService.java) 按租户、AppID 和 OpenID 签发业务会话 |
| [miniapp-phone](../scenarios/miniapp-phone.md) | [POST /wechat/miniapp/phone](miniapp-phone/MiniappPhoneController.java) | [MiniappPhoneService.Phones](miniapp-phone/MiniappPhoneService.java) 查登录用户的 OpenID 并检查换绑冲突 |
| [miniapp-phone 多账号](#多租户登录后绑定手机号) | [POST /wechat/miniapp/phone](multi-tenant-phone/MultiTenantPhoneController.java) | [MultiTenantPhoneService.Bindings](multi-tenant-phone/MultiTenantPhoneService.java) 按租户、应用和用户复核绑定与号码归属 |
| [miniapp-subscribe](../scenarios/miniapp-subscribe.md) | [POST /wechat/miniapp/events/{eventId}/send](miniapp-subscribe/MiniappSubscribeController.java) | [MiniappSubscribeService.Notifications](miniapp-subscribe/MiniappSubscribeService.java) 校验发送权限与订阅授权，原子领取通知并记录结果 |
| [miniapp-code](../scenarios/miniapp-code.md) | [POST /wechat/miniapp/links/{linkId}/code](miniapp-code/MiniappCodeController.java) | [MiniappCodeService.Store](miniapp-code/MiniappCodeService.java) 逐次校验链接权限，按 AppID、环境、页面和 scene 区分缓存 |
| [miniapp-content](../scenarios/miniapp-content.md) | [POST /wechat/miniapp/drafts/{draftId}/submit](miniapp-content/MiniappContentController.java) | [MiniappContentService.Drafts](miniapp-content/MiniappContentService.java) 校验草稿归属，按送审版本原子写入决定 |
| [miniapp-logistics](../scenarios/miniapp-logistics.md) | [GET /wechat/miniapp/orders/{orderId}/parcels/{parcelId}/track](miniapp-logistics/MiniappLogisticsController.java) | [MiniappLogisticsService.Parcels](miniapp-logistics/MiniappLogisticsService.java) 按应用、用户、订单和包裹查找已授权运单 |
| [website-login](../scenarios/website-login.md) | [GET /wechat/website/login 和 /wechat/website/callback](website-login/WebsiteLoginController.java) | [WebsiteLoginService.Sessions](website-login/WebsiteLoginService.java) 按网站 AppID 和浏览器绑定一次性 state，登录后轮换会话 |
| [mp-oauth](../scenarios/mp-oauth.md) | [GET /wechat/mp/login 和 /wechat/mp/callback](mp-oauth/MpOauthController.java) | [MpOauthService.Sessions](mp-oauth/MpOauthService.java) 保存并原子消费 state，按公众号绑定身份并更新会话 |
| [mp-js-sdk](../scenarios/mp-js-sdk.md) | [POST /wechat/mp/js-sdk](mp-js-sdk/MpJsSdkController.java) | [MpJsSdkService.Hosts](mp-js-sdk/MpJsSdkService.java) 按 AppID 读取允许签名的页面域名 |
| [mp-subscribe](../scenarios/mp-subscribe.md) | [POST /wechat/mp/subscriptions/{eventId}/send](mp-subscribe/MpSubscribeController.java) | [MpSubscribeService.Notifications](mp-subscribe/MpSubscribeService.java) 校验订阅权限，原子领取授权与事件，记录受理结果 |
| [mp-menu](../scenarios/mp-menu.md) | [GET /wechat/mp/menu/{changeId}/preview 和 POST /wechat/mp/menu/{changeId}/publish](mp-menu/MpMenuController.java) | [MpMenuService.Changes](mp-menu/MpMenuService.java) 核对审批版本、备份原菜单、记录发布结果 |
| [mp-tags](../scenarios/mp-tags.md) | [POST /wechat/mp/tag-tasks/{taskId}/assign](mp-tags/MpTagsController.java) | [MpTagsService.Tasks](mp-tags/MpTagsService.java) 按公众号授权领取任务，逐批记录打标结果 |
| [mp-template](../scenarios/mp-template.md) | [POST /wechat/mp/events/{eventId}/send](mp-template/MpTemplateController.java) | [MpTemplateService.Notifications](mp-template/MpTemplateService.java) 按公众号授权领取事件，保存受理消息 ID |
| [mp-message](../scenarios/mp-message.md) | [GET 和 POST /wechat/mp/message](mp-message/MpMessageController.java) | [MpMessageService.Inbox](mp-message/MpMessageService.java) 提供公众号原始 ID 和消息路由，安全模式需启用强制加密 |
| [store-product](../scenarios/store-product.md) | [GET /wechat/store/items/{localId}/price-difference](store-product/StoreProductController.java) | [StoreProductService.Catalog](store-product/StoreProductService.java) 核对店铺、权限和货品映射，按平台 SKU ID 比较草稿价与线上价 |
| [store-delivery](../scenarios/store-delivery.md) | [POST /wechat/store/shipments/{batchId}/send](store-delivery/StoreDeliveryController.java) | [StoreDeliveryService.Shipments](store-delivery/StoreDeliveryService.java) 核对拆包数量与售后状态，原子预留后提交自寄批次 |
| [store-after-sale](../scenarios/store-after-sale.md) | [POST /wechat/store/after-sales/{localId}/refresh](store-after-sale/StoreAfterSaleController.java) | [StoreAfterSaleService.Cases](store-after-sale/StoreAfterSaleService.java) 按售后单核对归属、更新状态，未知值登记核查 |
| [store-order](../scenarios/store-order.md) | [POST /wechat/store/orders/{localId}/refresh](store-order/StoreOrderController.java) | [StoreOrderService.Snapshots](store-order/StoreOrderService.java) 核对店铺归属，脱敏查单，仅写入更新的状态 |
| [open-authorize](../scenarios/open-authorize.md) | [POST /wechat/open/authorize 和 GET /wechat/open/callback](open-authorize/OpenAuthorizeController.java) | [OpenAuthorizeService.Approvals](open-authorize/OpenAuthorizeService.java) 从会话识别租户和管理员，原子消费 state，核对权限后绑定 |
| [open-mp](../scenarios/open-mp.md) | [GET /wechat/open/mp/menu](open-mp/OpenMpController.java) | [OpenMpService.Directory](open-mp/OpenMpService.java) 依据会话选择授权公众号，复核权限和版本后显示普通菜单和个性化菜单的按钮名称 |
| [open-miniapp](../scenarios/open-miniapp.md) | [POST /wechat/open/miniapp/links/{link}/code](open-miniapp/OpenMiniappController.java) | [OpenMiniappService.Grants](open-miniapp/OpenMiniappService.java) 按平台、租户和链接取得授权方，读写缓存时复核映射版本 |
| [cp-oauth](../scenarios/cp-oauth.md) | [GET /wechat/cp/login 和 /wechat/cp/callback](cp-oauth/CpOauthController.java) | [CpOauthService.Sessions](cp-oauth/CpOauthService.java) 绑定企业、应用和浏览器，核对成员访问权限并轮换会话 |
| [cp-customers](../scenarios/cp-customers.md) | [POST /wechat/cp/customer-links/members/{memberRef}/refresh 和 POST /wechat/cp/customer-links/events/{eventId}/unlink](cp-customers/CpCustomersController.java) | [CpCustomersService.Relations](cp-customers/CpCustomersService.java) 授权查询跟进成员，按已确认事件解除单条本地关系 |
| [cp-directory](../scenarios/cp-directory.md) | [POST /wechat/cp/departments/sync](cp-directory/CpDirectoryController.java) | [CpDirectoryService.Departments](cp-directory/CpDirectoryService.java) 按企业和应用读取可见部门，复核授权版本后一次合并 |
| [cp-robot](../scenarios/cp-robot.md) | [POST /wechat/cp/groups/{groupId}/events/{eventId}/notify](cp-robot/CpRobotController.java) | [CpRobotService.Outbox](cp-robot/CpRobotService.java) 按企业和群领取已审核事件，记录发送状态 |
| [cp-message](../scenarios/cp-message.md) | [POST /wechat/cp/events/{eventId}/send](cp-message/CpMessageController.java) | [CpMessageService.Deliveries](cp-message/CpMessageService.java) 校验发送权限、领取单人成员通知并记录结果 |
| [pay-jsapi](../scenarios/pay-jsapi.md) | [POST /wechat/pay/orders/{orderNo}/jsapi](pay-jsapi/PayJsapiController.java) | [PayJsapiService.Orders](pay-jsapi/PayJsapiService.java) 校验登录身份、归属、账号和订单状态，锁定下单请求 |
| [pay-native](../scenarios/pay-native.md) | [POST /wechat/pay/orders/{orderNo}/native](pay-native/PayNativeController.java) | [PayNativeService.Orders](pay-native/PayNativeService.java) 跨渠道锁定本人待支付订单，只记录出码 |
| [pay-h5](../scenarios/pay-h5.md) | [POST /wechat/pay/orders/{orderNo}/h5](pay-h5/PayH5Controller.java) | 设置可信请求属性 `verifiedPayerIp`，[PayH5Service.Orders](pay-h5/PayH5Service.java) 锁定订单并记录跳转链接已签发 |
| [pay-app](../scenarios/pay-app.md) | [POST /wechat/pay/orders/{orderNo}/app](pay-app/PayAppController.java) | [PayAppService.Orders](pay-app/PayAppService.java) 复核移动应用与订单归属，跨渠道锁定订单并记录预支付标识 |
| [pay-transfer](../scenarios/pay-transfer.md) | [POST /wechat/pay/transfers/{local}/submit 和 /reconcile](pay-transfer/PayTransferController.java) | [PayTransferService.Ledger](pay-transfer/PayTransferService.java) 占用审批单，按原单查证后幂等记账 |
| [pay-bill](../scenarios/pay-bill.md) | [POST /wechat/pay/trade-bills/{jobId}/import](pay-bill/PayBillController.java) | [PayBillService.Imports](pay-bill/PayBillService.java) 读取已授权任务，限量下载并校验原始文件后幂等导入 |
| [pay-order-query](../scenarios/pay-order-query.md) | [GET /wechat/pay/orders/{orderNo}/status](pay-order-query/PayOrderQueryController.java) | [PayOrderQueryService.Orders](pay-order-query/PayOrderQueryService.java) 按用户、商户和应用读取已授权订单，提供原单总额和已知交易号 |
| [pay-notify](../scenarios/pay-notify.md) | [POST /wechat/pay/notify](pay-notify/PayNotifyController.java) | [PayNotifyService.Ledger](pay-notify/PayNotifyService.java) 查本地订单并在事务中幂等入账 |
| [pay-refund](../scenarios/pay-refund.md) | [POST /wechat/pay/refunds/{refundNo}/submit 或 refresh](pay-refund/PayRefundController.java) | [PayRefundService.Refunds](pay-refund/PayRefundService.java) 核对操作权限、锁定退款余额、持久化受理记录和幂等确认 |
| [pay-profit-sharing-query](../scenarios/pay-profit-sharing-query.md) | [GET /wechat/pay/profit-sharing/{sharingNo}/status](pay-profit-sharing-query/PaySharingQueryController.java) | [PaySharingQueryService.Records](pay-profit-sharing-query/PaySharingQueryService.java) 按用户和商户授权查询已有分账单 |
| [pay-refund-query](../scenarios/pay-refund-query.md) | [GET /wechat/pay/refunds/{refundNo}/status](pay-refund-query/PayRefundQueryController.java) | [PayRefundQueryService.Records](pay-refund-query/PayRefundQueryService.java) 按用户和商户授权读取退款记录，只返回核对后的状态 |
| [pay-refund-notify](../scenarios/pay-refund-notify.md) | [POST /wechat/pay/refunds/notify](pay-refund-notify/PayRefundNotifyController.java) | [PayRefundNotifyService.Inbox](pay-refund-notify/PayRefundNotifyService.java) 按商户和退款单核对通知，幂等落库并异步处理 |

## 读取和导出

在 WxJava 源码或解压的文档包根目录运行。第一条列出支持的场景，第二条只读取服务层，第三条向**尚不存在**的目录导出全套文件。命令不会修改已有项目。

```shell
python3 scripts/ai-docs/wxjava.py template
python3 scripts/ai-docs/wxjava.py template pay-notify --part service
python3 scripts/ai-docs/wxjava.py template miniapp-login --dest target/login-example
```

MCP 调用 `get_example` 并传入 `{"scenario":"miniapp-login","template":"all"}`。可将 `all` 换成 `controller`、`service`、`test` 或 `config`。省略 `template` 时返回原场景指南。MCP 仅读取内容，由 Agent 在目标项目中合并。

### 使用业务项目包名

先查看接入方案的[启动模块包名建议](../onboarding.md#从启动模块选择-java-包名)，再从现有 Controller 或 Service 的 `package` 声明确认包名，选择业务应用能扫描到的子包。合并前[核对同名文件](../onboarding.md#合并前核对同名文件)和[已有请求映射](../onboarding.md#核对已有请求映射)。下面以 `com.shop.wechat` 为例，把支付回调和订阅消息导出到新目录。

```shell
python3 -B scripts/ai-docs/wxjava.py template pay-notify miniapp-subscribe \
  --java-package com.shop.wechat --maven-sdk 4.8.7.B --dest target/shop-wechat
mvn -f target/shop-wechat/pom.xml test
```

主源码和测试分别放在 `src/main/java/com/shop/wechat` 和 `src/test/java/com/shop/wechat`。独立工程的 `example.starter.WxJavaStarterTest` 保持原位，导入和扫描范围随业务包名更新。合入实际应用时保留原有构建和配置，按项目注入业务实现，单独验证应用能装配这些组件。

- CLI 预检用 `preflight pay-notify miniapp-subscribe --template all --java-package com.shop.wechat --classpath-file /absolute/shop/target/wxjava-test.txt`，与导出时使用相同测试框架。
- MCP 的 `get_example` 和 `preflight_scenario` 可传相同的 `java_package`。指定后响应的 `javaPackage` 回显包名。仅查询指南或配置时省略该参数。
- 默认包名为 `example.wxjava`。自定义包名最长 200 个字符，用点分隔，每段以英文字母或下划线开头，其余可含数字。避开 Java 保留字、单个下划线、`java` 命名空间及装配测试包 `example.starter`。

### 小程序多租户登录

```shell
python3 -B scripts/ai-docs/wxjava.py template multi-tenant --maven-sdk 4.8.7.B --dest target/tenant-tests
mvn -f target/tenant-tests/pom.xml test
```

[多租户测试](multi-tenant/MultiTenantTest.java)模拟同一个 OpenID 在两个应用登录、未知租户、登录交换失败和线程复用。生产环境由服务端验证租户归属，将可信租户键放入请求属性 `verifiedTenant`。模板不从请求头、查询参数或 JSON 读取租户。未提供或无法识别租户时返回 403。登录成功只返回业务会话。

`multi-tenant` 与 `miniapp-login` 使用相同路径，不能一起导出。小程序订阅消息模板仍使用单账号装配，不能直接与多租户登录组合。其他产品可按需组合，例如 `multi-tenant mp-message`。

### 多租户登录后绑定手机号

同时接入登录和手机号时，选择 `multi-tenant` 和 `miniapp-phone`，顺序不限。导出结果共用一套 `wx.ma.apps` 配置。

```sh
python3 -B scripts/ai-docs/wxjava.py template multi-tenant miniapp-phone \
  --maven-sdk 4.8.7.B --dest target/tenant-phone
mvn -f target/tenant-phone/pom.xml test
```

组合导出的 [MultiTenantLoginPhoneTest](flows/MultiTenantLoginPhoneTest.java) 读取登录响应中的令牌，再由测试会话表还原 `verifiedIdentity`。可信路由独立提供 `verifiedTenant`。运行时检查跨租户拒绝、AppID 变化、兑换期间绑定变更，以及 SDK 异常后同一线程服务下一租户的结果。用项目实际的路由、鉴权和数据库事务复验这四种情况。

已有多租户登录时，只导出手机号接口，保留现有登录路由和会话实现。下面的工程只需要补齐业务侧的身份信息和 `Bindings`，测试使用模拟实现。

```sh
python3 -B scripts/ai-docs/wxjava.py template miniapp-phone --miniapp-mode multi \
  --maven-sdk 4.8.7.B --dest target/phone-only
mvn -f target/phone-only/pom.xml test
```

单独选择 `miniapp-phone` 时，`template` 和 `preflight --template all` 都支持 `--miniapp-mode single` 或 `multi`。提供 `--classpath-file` 时，工具会识别小程序 Starter。两种 Starter 并存或指定模式与实际依赖冲突时，先核实启动模块。没有指定模式且没有 Starter 依据时默认单账号。

1. 登录成功时由 `Sessions.issue` 把当前用户、租户、AppID 和 OpenID 关联到业务会话。鉴权成功后，服务端将这四项还原为 `MultiTenantPhoneService.Identity`，设置请求属性 `verifiedIdentity`。路由独立设置 `verifiedTenant`。
2. 客户端向[手机号接口](multi-tenant-phone/MultiTenantPhoneController.java)提交按钮授权的 `phoneCode`。[绑定服务](multi-tenant-phone/MultiTenantPhoneService.java)先核对会话、当前 OpenID 和实际选中的 AppID，再兑换一次。实现 `Bindings.bindIfCurrent` 时在事务内复核用户绑定与号码归属，禁止自动换绑。
3. [MockMvc 测试](multi-tenant-phone/MultiTenantPhoneTest.java)覆盖缺少会话、跨租户、绑定变更、授权失败和号码冲突。成功返回 204，响应不带手机号。旧版 4.8.0 缺少传入 OpenID 的重载，先[核对实际 SDK](../scenarios/miniapp-phone.md)。

### 组合导出

小程序登录、下单、支付查单、支付通知、退款申请、退款查询和退款通知可以一次导出。先确认这些支付入口共用同一境内普通商户配置，付款人 OpenID 与下单 AppID 对应。

```shell
python3 scripts/ai-docs/wxjava.py template miniapp-login pay-jsapi pay-order-query pay-notify pay-refund \
  pay-refund-query pay-refund-notify --dest target/checkout-example
```

MCP 在 `get_example` 中传入 `{"scenario":"miniapp-login","template":"all","include_scenarios":["pay-jsapi","pay-order-query","pay-notify","pay-refund","pay-refund-query","pay-refund-notify"]}`。组合输出按场景列出 `integration`，按产品合并 `starters` 及 YAML。本例输出 21 个场景 Java 文件、5 个组合测试文件（小程序收款、只读查单与通知入账、退款申请与通知恢复、退款查询与通知存储、支付退款事件隔离）和一份含 `wx.miniapp`、`wx.pay` 的配置。已有登录时先复用现有绑定，按需要选择支付场景。不同商户、同产品多账号和不同部署模块请分别处理。

同时选择 `cp-oauth` 和 `cp-message` 时，`all` 和 `test` 附带 [CpOauthMessageTest](flows/CpOauthMessageTest.java)。按[企业微信组合流程](../workflows.md#企业微信网页授权后发送应用消息)分别验证登录身份与发送权限。

单账号同时选择 `miniapp-login` 和 `miniapp-phone` 时，`all` 和 `test` 附带 [MiniappLoginPhoneTest](flows/MiniappLoginPhoneTest.java)，串联两个 HTTP 入口。按[登录与手机号授权](../onboarding.md#小程序登录与手机号授权)导出并运行。复用已有登录时，单独选择 `miniapp-phone`，用项目自己的会话验证绑定。

支付和退款回调也能分别与 `mp-template`、`mp-subscribe` 组合。选择 `all` 或 `test` 时，按[公众号消息流程](../workflows.md#支付或退款回调后发送公众号消息)附带对应测试。每个组合单独核对发送接口、收件人、授权和消息 ID。

同时选择 `pay-notify` 和 `pay-refund-notify` 时，`all` 和 `test` 会附带 [PaymentEventIsolationTest](flows/PaymentEventIsolationTest.java)。该测试让两个回调服务共用内存事件表，刻意让订单号与首笔退款单号相同。验收时检查一笔支付和两笔部分退款生成三个独立任务，重投后不能再次领取。另验退款回调先到、非成功状态和交易号冲突。接入生产系统时应在实际数据库上复验事务与并发约束，按商户、事件类型、对应单号建立唯一键。

选择 `cp-robot` 后，`all` 和 `test` 按所选回调附带 [PaidCpRobotTest](flows/PaidCpRobotTest.java) 或 [RefundCpRobotTest](flows/RefundCpRobotTest.java)。按[内部群提醒流程](../workflows.md#商户回调后的企业微信群提醒)核对群授权、脱敏和重复发送。

选择 `cp-message` 后，`all` 和 `test` 按所选回调附带 [PaidCpMessageTest](flows/PaidCpMessageTest.java) 或 [RefundCpMessageTest](flows/RefundCpMessageTest.java)。按[企业微信通知流程](../workflows.md#支付成功后发送企业微信通知)分别验证支付入账和退款成功后的成员通知。

选择 `miniapp-subscribe` 后，`all` 和 `test` 会按同时选择的回调附带流程测试。`pay-notify` 对应 [PaidMiniappMessageTest](flows/PaidMiniappMessageTest.java)，`pay-refund-notify` 对应 [RefundMiniappMessageTest](flows/RefundMiniappMessageTest.java)。可用 [Maven 示例](../workflows.md#商户回调后向用户发送消息)运行，或通过 MCP 传入 `{"scenario":"pay-notify","template":"test","include_scenarios":["miniapp-subscribe"]}`。只有测试源码包含内存存储，生产代码需要接入已有的订单和消息组件。

### Native 扫码支付

PC 结账页可以把[出码](../scenarios/pay-native.md)、[只读查单](../scenarios/pay-order-query.md)和[支付通知](../scenarios/pay-notify.md)导出到同一个工程。只需一个支付 Starter 和一份 `wx.pay` 配置。将 `WX_PAY_NOTIFY_URL` 指向业务网关实际转发到通知接口的 HTTPS 地址。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-native pay-order-query pay-notify \
  --maven-sdk 4.8.7.B --dest target/native-checkout
mvn -f target/native-checkout/pom.xml test
```

在 MCP 的 `get_example` 和 `preflight_scenario` 中使用 `{"scenario":"pay-native","include_scenarios":["pay-order-query","pay-notify"],"template":"all"}`。需要独立工程时，仅在 `get_example` 追加 `"maven_sdk":"4.8.7.B"`。如果只需查看已有订单的支付状态，单独选择 `pay-order-query`。

### 微信外 H5 支付

微信外移动浏览器的 Wap 收银台可单独导出 [H5 下单](../scenarios/pay-h5.md)，也可与查单、支付通知共用一个 Starter。微信内网页使用 JSAPI。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-h5 pay-order-query pay-notify \
  --maven-sdk 4.8.7.B --dest target/h5-checkout
mvn -f target/h5-checkout/pom.xml test
```

MCP 的 `get_example` 可传 `{"scenario":"pay-h5","include_scenarios":["pay-order-query","pay-notify"],"template":"all","maven_sdk":"4.8.7.B"}`。合并前落实可信终端 IP、跨渠道订单锁和 `WX_PAY_NOTIFY_URL`。前端使用 `h5Url` 跳转，回到商户页面后按原订单查单。

### 原生 APP 支付

已注册的移动应用可组合导出 [APP 下单](../scenarios/pay-app.md)、查单与支付通知。设置移动应用对应的 AppID 和商户配置，将 `WX_PAY_NOTIFY_URL` 指向对外可访问的 HTTPS 支付通知地址。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-app pay-order-query pay-notify \
  --maven-sdk 4.8.7.B --dest target/app-checkout
mvn -f target/app-checkout/pom.xml test
```

MCP 的 `get_example` 可传 `{"scenario":"pay-app","include_scenarios":["pay-order-query","pay-notify"],"template":"all","maven_sdk":"4.8.7.B"}`。移动端按[响应字段表](../scenarios/pay-app.md#移动端响应)接收调起参数。用户回到应用后只查原单，最终按已核实的支付结果更新订单。

## 独立运行 MockMvc 测试

在合并模板前，可按选中的场景生成一份 Maven 测试工程。它使用所选 Starter 和模拟服务，不启动业务应用，不访问微信，不需要真实凭据。下例使用回归测试覆盖的 WxJava 4.8.7.B。接入已有项目时请核对实际版本。

[单账号](miniapp-phone/MiniappPhoneTest.java)和[多账号](multi-tenant-phone/MultiTenantPhoneTest.java)手机号成功用例会调用所选版本的 `WxMaUserServiceImpl`，用 Mockito 截获 `WxMaService.post`。测试验证请求地址、授权码 `code`、服务端绑定的 `openid` 和响应中的区号与纯号码。若业务项目替换了用户服务，在同一测试里接入自己的实现，保留模拟的 HTTP 调用。仅通过编译预检无法确认请求内容。

```sh
python3 -B scripts/ai-docs/wxjava.py template miniapp-login pay-jsapi pay-notify \
  --maven-sdk 4.8.7.B --dest target/checkout-tests
cd target/checkout-tests
mvn test
```

默认使用 JDK 8 和 Spring Boot 2.5.15 管理的依赖。若使用 JDK 17，在**新导出的目录**执行 `mvn -Pboot3 test`，对应 Spring Boot 3.2.5。切换环境时用新的导出目录，防止旧的编译产物或测试报告影响结果。查看 `target/surefire-reports/TEST-*.xml`，核对每个场景的测试类都已执行，失败、错误和跳过数均为零。

首次运行需能解析指定版本、插件和依赖。缓存准备好后，沿用相同的 Maven、仓库设置与 profile，分别用 `mvn -o test` 或 `mvn -o -Pboot3 test` 离线复测。若出现 `present, but unavailable`，先核对 Maven Wrapper 与本机 Maven 使用的仓库 ID 和镜像，并用实际要离线运行的工具在线完成一次测试。

小程序、公众号和微信小店单账号模板显式使用示例工程已有的 Apache HttpClient 4。合并到业务项目时保留已验证的客户端，先[核对运行时依赖](../configuration.md#单账号-starter-的-http-客户端)。

### 验证真实 Starter 装配

从上表中选择一个或多个兼容场景，导出完整 Maven 工程时会附带一份 [WxJavaStarterTest](standalone/WxJavaStarterTest.java)。它只装配选中场景的业务组件。普通源码导出不附带启动测试。旧版指南可能只支持部分场景，请以返回的 `maven.starterTest` 为准。

```sh
python3 -B scripts/ai-docs/wxjava.py template miniapp-login cp-message pay-jsapi pay-refund \
  --maven-sdk 4.8.7.B --test-framework junit5 --dest target/starter-tests
cd target/starter-tests
mvn test
```

测试在无 Web 监听的 Spring Boot 上下文中加载导出的 `application-wxjava.yaml`，使用模拟业务组件和假凭据，检查实际 SDK 服务及各 Controller。请只在独立测试目录运行，勿将模拟 Bean 带入业务应用。

| 产品 | 启动时检查的内容 |
|---|---|
| 小程序、公众号 | HTTP 客户端实现、AppID 和 Secret 绑定。选中公众号消息回调时还核对 Token |
| 企业微信 | 企业 ID、应用 Secret 占位符和数字类型的 AgentId |
| 微信支付 | AppID、商户号、API v3 配置、公钥模式、证书序列号与密钥路径。JSAPI 与 Native 下单共用支付通知地址，退款申请另查退款通知地址 |

支付示例使用虚构的文件路径，只核对配置值传递到 `WxPayConfig`。启动测试不打开密钥文件、不发起支付请求，也无法证明商户权限、证书有效性或通知地址可达。仅接收通知或查询退款时不会增加下单、退款申请的地址配置。

当 `pay-jsapi` 与 `miniapp-login`、`mp-oauth` 中恰好一个一起导出时，启动测试给登录和支付注入同一模拟 AppID，并核对两端 SDK 实际绑定的 AppID。两个登录入口同时导出时分别测试属性绑定，部署前按支付入口独立核对账号。离线测试不会读取部署环境的真实变量。参见[交付清单](../onboarding.md#生成交付清单)。

检查 Surefire XML 中是否有 `classname="example.starter.WxJavaStarterTest"` 的成功用例。TestNG 可能将它与 MockMvc 结果放在同一个 `TEST-TestSuite.xml` 中。若 MockMvc 成功但启动测试失败，先按[启动排障指南](../troubleshooting/spring-boot.md)核对缺类、配置和实际版本。已有系统仍需用自己的依赖、业务 Bean 与生效配置验证启动。

回到 WxJava 或文档包根目录，运行 `python3 -B scripts/ai-docs/wxjava.py plan miniapp-login --project target/starter-tests --review`。在 [`review.starterTest.execution`](../onboarding.md#核对测试执行记录) 核对启动结果，在 `review.testCandidates` 单独核对业务测试。

### 使用项目版本

已有[编译类路径清单](../onboarding.md#核对实际版本)时，用 `auto` 提取 JAR 版本。下面的命令在文档包或 WxJava 仓库根目录执行。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-refund-query pay-refund-notify \
  --maven-sdk auto --classpath-file /absolute/shop/target/wxjava-classpath.txt \
  --dest target/refund-tests
```

- `--sdk-version` 选择本地指南，指定 `--sdk-version auto` 时从清单读取唯一版本，需已备好同版索引。`--maven-sdk` 写入测试工程的 WxJava 版本。只有完整模板支持生成 POM。未指定 `--maven-sdk` 时保持原来的文件清单。
- `auto` 要求所选产品的 SDK 均在清单内，且版本一致、无缺失 JAR 和重复 SDK 类。生成工程不会复制用户的路径、配置或依赖代码。仍需验证对应 Starter 和模板调用能否在目标项目中编译。
- `miniapp-code` 与 `open-miniapp` 均使用八参数 `createWxaCodeUnlimitBytes`。导出 Maven 工程时优先检查实际 JAR。无法读取签名时会拦截已验证不兼容的 4.1.0。不要为兼容旧版而丢弃页面检查或环境选择。
- 为 `miniapp-phone` 生成独立 Maven 工程时，如果提供了 classpath，工具会用 JDK 的 `javap` 核对 `getPhoneNumber(String, String)`。确认缺少该重载时会在写入文件前停止。没有可读签名时，仅对已回归的 4.1.0 和 4.8.0 使用已知的不兼容结论。工具不会据此推断其他版本兼容。
- 遇到这个提示时，可先单独导出 `miniapp-login` 或 `multi-tenant` 验证登录。查看手机号服务代码时省略 `--maven-sdk`，再用实际项目的 [classpath 预检](#用业务项目的依赖预检)。不要删除 OpenID 参数。即使签名匹配，仍需核实[实际实现是否传递 openid](../scenarios/miniapp-phone.md)。
- MCP 的 `get_example` 可传 `{"scenario":"pay-refund-query","include_scenarios":["pay-refund-notify"],"template":"all","maven_sdk":"auto"}`，启动时指定 classpath。工具返回包含 `pom.xml` 的 `files` 和 `maven` 测试命令。由 Agent 在新的测试目录写入并执行。

测试通过后仍需在业务模块中执行预检和回归，核对实际框架、账号、配置加载、事务和真实签名。独立 POM 仅供测试，保留业务项目原有的依赖管理。旧版编译不通过时按[实际版本适配](../onboarding.md#按实际版本适配)，不能通过去掉业务校验来消除编译错误。

### 选择测试框架

默认导出 TestNG 测试。已有 JUnit 5 项目可加 `--test-framework junit5`。单独读取测试时也可以指定框架。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-jsapi --part test --test-framework junit5
```

如需沿用项目的测试框架，先在业务模块导出包含测试依赖的清单，按下方示例预检后再导出。编译和测试运行时应使用同一套依赖。

- `--test-framework auto` 核对 `junit-jupiter-api` 和 `testng` JAR 内的测试注解。清单中有缺失 JAR、未识别出框架或两种框架并存时，请补齐清单或显式选择 `junit5` 或 `testng`。JUnit 4 不适用。
- `plan` 的 `classpath.testFrameworks` 列出检测结果。预检和导出的 `testFramework` 显示实际选用的框架，缺省仍为 `testng`。识别到注解不能证明测试引擎已启用，请核对实际测试报告。
- `--maven-sdk auto` 和 `--test-framework auto` 可共用同一份清单。生成的独立 POM 只为所选框架引入测试依赖。

## 用业务项目的依赖预检

查看 `plan` 或 `plan_integration` 的 `steps[].template`。仅当当前版本包含完整模板时才有此项。匹配实际 Starter、元数据包含示例固定键且场景指南编译通过时，状态为 `candidate`。其他情况为 `review`，先核对框架和账号模式。即使是候选模板也需确认业务项目使用 Spring MVC。动态的 `wx.ma.apps` 映射需单独执行启动测试。

先[导出可信的项目依赖](../onboarding.md#核对实际版本)。`main` 预检 Controller 和 Service，`all` 额外编译 MockMvc 测试。测试依赖需包含 Spring Test、Mockito 及所选测试框架。Maven 可用 `mvn dependency:build-classpath -DincludeScope=test -Dmdep.outputFile=target/wxjava-test.txt`，Gradle Java 项目可使用 testCompileClasspath。

```sh
python3 scripts/ai-docs/wxjava.py preflight pay-jsapi pay-notify --template main \
  --classpath-file /absolute/shop/target/wxjava-classpath.txt
python3 scripts/ai-docs/wxjava.py preflight pay-jsapi pay-notify --template all \
  --test-framework auto --classpath-file /absolute/shop/target/wxjava-test.txt
python3 scripts/ai-docs/wxjava.py template pay-jsapi pay-notify --dest target/payment-tests \
  --test-framework auto --maven-sdk auto --classpath-file /absolute/shop/target/wxjava-test.txt
```

同一业务模块内的多个模板会在一次 `javac` 调用中共同编译。组合报告的 `scenarios` 列出全部场景，`status` 表示整组结果。分属不同部署模块时，按各自的依赖清单分别预检。省略 `--template` 时每次只能检查一篇指南。

MCP 启动时指定测试 classpath，向 `preflight_scenario` 和 `get_example` 传入相同的 `{"scenario":"pay-jsapi","include_scenarios":["pay-notify"],"template":"all","test_framework":"auto"}`。如需独立 POM，调用 `get_example` 时再加 `"maven_sdk":"auto"`。

预检只编译模板 Java 文件，失败时返回文件名、行列和诊断码。不会运行测试、启动框架或验证 YAML 绑定。若选择本地其他版本，预检和导出时使用相同的 `--sdk-version` 与 `--cache`。在业务模块中合并后重新编译并执行测试。

## 迁移到已有工程

1. 根据 `starter` 核对[依赖坐标](../configuration.md)。项目应有 Spring Web MVC 及 JSON 转换器。按所选框架核对测试依赖和测试引擎。不要混用不同 Spring 版本。
2. 将 `src/main/java/example/wxjava` 和 `src/test/java/example/wxjava` 下的包改为项目组件扫描和测试覆盖的包。将 `application-wxjava.yaml` 中需要的键合并到生效配置，或显式启用对应 profile。避免覆盖同名前缀和重复创建 SDK 服务。
3. 按 `integration` 将上述接口交给已有业务服务实现，并注册为 Spring Bean。模板没有内置数据库、认证或订单实现，单独启动时需要先接好这些依赖。保持支付通知的 HTTP 状态码和消息回复的原始响应，检查全局响应包装、鉴权过滤器和网关重写规则。
4. 在目标项目执行编译和测试。核查公开入口的限流、请求体大小上限、服务器时钟、敏感字段日志过滤及异常脱敏。模板在读取请求体后检查 1 MiB 上限，网关也应在读取前限制。两个回调的 300 秒窗口是示例业务策略，部署时结合重试策略确认。

### 业务验收

- [登录测试](miniapp-login/MiniappLoginTest.java) 以 JSON 提交一次性 code。会话由自身系统签发，接口只返回业务 token。补测并发首次绑定、不同 AppID 的相同 OpenID、过期与注销。
- [手机号测试](miniapp-phone/MiniappPhoneTest.java) 从当前业务会话取得用户。JSON 只需 `phoneCode`。从相同小程序的服务端绑定取得 OpenID，确认实际 SDK 实现会传递它。绑定前核对换绑权限，在事务中规范化号码、检查归属并拒绝冲突。响应不带号码。
- [订阅消息测试](miniapp-subscribe/MiniappSubscribeTest.java) 核对收件人、模板和字段只取自已授权事件。按实际模板替换 `thing1`，为同一应用、事件、收件人和模板实现并发去重。发送超时或受理后写回失败时，先核查原记录。
- [网页授权测试](mp-oauth/MpOauthTest.java) 使用固定 HTTPS 回调，示例的 state 有效期为 300 秒。实现跨节点共享的一次性状态存储，校验浏览器与 AppID 后原子消费。登录时轮换会话标识，把站内目标 `/account` 换成本项目的固定页面。网关和应用日志要过滤回调查询参数。单独导出时只需提供公众号 AppID 和 Secret，组合导出 `mp-message` 时才会额外生成 `WX_MP_TOKEN` 占位符。
- [公众号订阅通知测试](mp-subscribe/MpSubscribeTest.java) 核对授权、重复事件、`dataMap` 序列化和消息 ID。模板需要 `send` 返回字符串。独立 Maven 工程导出会拦截 4.1.0 和实际 JAR 中返回 `void` 的签名，详见[旧版适配](../onboarding.md#旧版公众号订阅通知)。
- [普通菜单测试](mp-menu/MpMenuTest.java) 核对只读预览、无权限拒绝、备份顺序、子菜单回读差异及超时处理。
- [批量打标签测试](mp-tags/MpTagsTest.java) 覆盖跨公众号拒绝、去重、分批失败与核对后续跑。
- [模板消息测试](mp-template/MpTemplateTest.java) 核对 SDK 序列化字段、事件去重和消息 ID。按实际模板替换 `thing1`，收件人和模板从业务系统读取。缺失消息 ID 时保留待核对状态。
- [消息测试](mp-message/MpMessageTest.java) 覆盖明文和加密模式。用公众号原始 ID 核对收件方。按账号和 MsgId 持久化去重，重试时复用已生成的回复。关注事件没有消息 ID 时，按[关注欢迎语指南](../scenarios/mp-message.md#关注后回复欢迎语)覆盖 `welcomeOnce`。默认不发欢迎语，其他非文本消息返回 success。[安全模式与兼容模式](../scenarios/mp-message.md#安全模式与兼容模式)导出时加 `--mp-encrypted`，通过 `WX_MP_AES_KEY` 注入密钥。保持 `requireEncryption()` 返回 `true`，只处理加密报文。
- [小店商品比价测试](store-product/StoreProductTest.java) 覆盖大商品编号、SKU 乱序、同价、缺失或重复 SKU、异常价格和撤权。
- [小店发货测试](store-delivery/StoreDeliveryTest.java) 覆盖跨包累计、重复运单、售后限制、并发冲突、超时和结果登记失败。
- [小店售后测试](store-after-sale/StoreAfterSaleTest.java) 覆盖同一订单多笔售后、跨店访问、超出 int 的时间戳、未知状态、过期响应和写入冲突。
- [小店订单测试](store-order/StoreOrderTest.java) 覆盖跨店访问、字符串订单号、脱敏选项、未知状态、响应乱序和并发写入冲突。
- [第三方平台授权测试](open-authorize/OpenAuthorizeTest.java) 覆盖票据未就绪、会话不匹配、重复回调、权限不足、绑定冲突和换码失败。
- [代公众号读取菜单测试](open-mp/OpenMpTest.java) 交替读取两个租户，检查菜单字段、空菜单、调用异常和查询期间的撤权或换绑。
- [代小程序生成码测试](open-miniapp/OpenMiniappTest.java) 核对授权方隔离、缓存命中、撤权、生成期间换绑、空响应及异常。
- [企业微信登录测试](cp-oauth/CpOauthTest.java) 只使用服务端配置的 HTTPS 回调。按企业、应用和浏览器会话保存 state，300 秒内原子消费一次。登录前检查成员 UserID 和业务访问权限。将 `/account` 替换成固定站内页面，过滤网关和应用日志中的回调查询参数。
- [客户联系测试](cp-customers/CpCustomersTest.java) 覆盖跨企业和跨应用拒绝、权限失效、空结果保护及共享客户的单条关系解除。
- [部门同步测试](cp-directory/CpDirectoryTest.java) 验证授权根去重、子树越界、跨根冲突、环路、授权失效和中途超时。
- [群机器人测试](cp-robot/CpRobotTest.java) 验证固定目标、UTF-8 字节上限、不提醒成员、去重和异常结果隔离。
- [企业微信应用消息测试](cp-message/CpMessageTest.java) 只允许已授权人员触发服务端已有的通知事件。对企业、应用、事件和成员去重，拒绝广播及收件人列表。202 表示接口受理，未确认成员已读。无法确定发送结果时先核实记录，再决定是否重试。
- [下单测试](pay-jsapi/PayJsapiTest.java) 使用服务端认证的 Principal。若项目用其他认证方式，替换身份获取逻辑。只从服务端读取分值、付款人和回调地址。锁定下单尝试后，发生超时或写入失败时先按原商户订单号查单并核对状态。预支付成功不能发货。按[六个调起字段](../scenarios/pay-jsapi.md#调起支付的-http-响应)检查 HTTP 响应，保留字符串类型。调起结果无效时返回空正文的 502，不记录预支付成功。
- [商家转账测试](pay-transfer/PayTransferTest.java) 核对审批快照、重复提交、超时、待确认、查单冲突和终态。
- [交易账单测试](pay-bill/PayBillTest.java) 核对授权、分段下载、摘要、大小限制、重复导入和失败清理。
- [查单测试](pay-order-query/PayOrderQueryTest.java) 验证未授权时不查微信、未支付时可缺交易号和金额、交易信息不符时不展示结果。接口只返回支付状态并禁止缓存。按用户和订单限流，补偿入账交给与支付通知共用的幂等事务。
- [支付测试](pay-notify/PayNotifyTest.java) 使用模拟验签结果。接口必须保留正文和四个请求头，核对普通商户号、AppID、订单、交易号、成功状态、币种及整数分金额。实现 Ledger 时在同一事务内复核订单归属和状态、条件更新、约束交易号唯一、记录后续履约任务。仅在事务提交或确认相同交易已入账后返回 true。冲突返回 false，数据库异常向上抛出并映射到 5xx。另测并发通知、回滚重试与主动查单。
- [退款测试](pay-refund/PayRefundTest.java) 从已审批的退款单开始。提交及查询均需校验操作权限。测试执行 SDK 的 `refundV3`，在 HTTP 发送前截获 JSON。配置退款地址时检查 `notify_url`，留空为 `null` 时检查该字段被省略。事务内按商户及退款单号预留可退余额，重复提交不得再次占用。提交成功仅返回 202，网络异常时保留预留并通过 refresh 查询原单。核对原交易、订单、币种和金额后，只有 SUCCESS 能确认，重复确认必须幂等。409 需核查，禁止自动释放额度或改号重试。补测并发超额、末态冲突和存储回滚。
- [退款查询测试](pay-refund-query/PayRefundQueryTest.java) 验证授权前不访问微信，金额或交易不符时不展示结果。线上按用户及退款单限流。查询端点不写账，后台确认使用退款模板的 refresh。
- [退款通知测试](pay-refund-notify/PayRefundNotifyTest.java) 模拟 SDK 解析结果，验证四个请求头、商户、退款状态、退款单号及整数分金额。模板限境内人民币退款。按商户、退款单和状态去重，相同通知重投可应答成功。若通知早于本地微信退款单号落库，先返回 503，及时查单补全记录。异步消费者与主动查单共用事务和幂等确认，保留异常、关闭及后续成功事件。另测真实验签、回滚、乱序和并发。

六个支付模板共用同一份 `wx.pay` 配置。导出时按所选场景合并通知地址，选择下单时包含 `notify-url`，选择退款申请或退款通知时包含可选的 `refund-notify-url`。仅导出支付查单或退款查询时两者都省略。已有项目应保留其他入口正在使用的配置。增量验收的 `missingKeys` 只统计当前步骤所需的键，退款通知地址另行核对。

同一商户合并时保留一份配置和一个相应账号的 WxPayService。给下单与退款路由接入已有的认证、授权和防重复提交机制，通知路由按 SDK 验签结果处理。

## 维护者验证

`scripts/ai-docs/check.sh` 根据项目 Starter 所用的 Spring Test 版本，单独解析匹配的 Spring MVC 测试依赖，编译实际导出的 Java 8 源码并运行 MockMvc。默认先逐个验证，再分别组合全部单账号模板，以及多租户登录、手机号绑定与公众号消息模板，使用构建出的 Starter JAR 一起编译和运行。脚本将 TestNG 产生的 JUnit XML 放入临时应用的 Surefire 报告目录，逐场景检查依赖、配置、SDK 调用点、业务断言和测试执行记录。

[独立 Maven 工程回归](../evaluation.md#独立-maven-工程回归)覆盖 TestNG、JUnit 5 和两个 Spring Boot 版本。排查单个场景缺依赖时，可[逐个运行独立工程](../evaluation.md#逐个运行独立工程)，每个工程仅使用该场景导出的 POM。

已有构建类路径时可在源码根目录只验证一个模板。重复指定 `--case` 还会检查所选模板的组合，此时需要先生成方法索引并打包相应 Starter。

```shell
MVN=mvn python3 -B scripts/ai-docs/check_templates.py --case pay-notify
```

测试不会连接微信。真实签名、证书、后台回调配置、事务与线上路由需在获授权的环境单独验证。

## 分账订单

境内普通商户 V3 的 JSAPI、APP、H5 和 Native 模板默认省略 `settle_info`。确认商户权限后，在 `Orders.claim` 中按已授权的服务端订单决定是否分账。例如 JSAPI 返回 `new PayJsapiService.Order(cents, openId, description, true)`，其他三个渠道使用 `new Order(orderNo, cents, description, true)`。不要从客户端读取该标记。

运行导出工程的 `markProfitSharingFromServerOrderOnly` 测试，核对序列化后的 `settle_info.profit_sharing` 为 `true`。普通订单测试同时检查客户端无法开启分账。模板只负责下单标记，实际分账需另行接入 `WxPayService.getProfitSharingService().profitSharingV3(...)`。
