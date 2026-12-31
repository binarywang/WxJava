# 组合多个微信能力

按[场景表](business.md)和[配置](configuration.md)装配服务。下列流程共用同一业务系统中的账号、订单和权限记录。各阶段通过持久化业务 ID 关联，避免在浏览器或队列中传递微信凭据。

## 小程序登录后绑定手机号

已有登录态时直接复用当前会话和账号绑定。若两步都要接入，用[组合方案](onboarding.md#小程序登录与手机号授权)按顺序处理，两步共用同一个小程序的 `WxMaService`。

1. 客户端将 `wx.login` 返回的 `code` 交给[登录接口](templates/miniapp-login/MiniappLoginController.java)。服务端用 `getSessionInfo` 兑换一次，按 AppID 和 OpenID 签发业务会话。由项目原有认证机制把会话解析为当前业务用户。
2. 用户主动同意获取手机号后，再将按钮事件中的 `detail.code` 作为 `phoneCode` 提交到[手机号接口](templates/miniapp-phone/MiniappPhoneController.java)。取消授权时不提交。服务端从当前用户和 AppID 读取绑定的 OpenID，调用 `getPhoneNumber(phoneCode, openId)`。不要传登录时用过的 code，也不要信任前端指定的 OpenID。
3. 在事务内复核绑定和号码归属，冲突时保留原账号和登录态。测试无会话、跨应用、过期授权码和号码已占用四种情况。用[离线业务示例](examples/miniapp-login/MiniappFlowTest.java)核对流程，再在实际项目中验证会话和鉴权组件。

按[组合方案](onboarding.md#小程序登录与手机号授权)导出后，运行 [MiniappLoginPhoneTest](templates/flows/MiniappLoginPhoneTest.java)。测试从登录响应中读取业务令牌，通过内存会话表设置 `Principal`。请求体伪造的用户和 OpenID 不得改变绑定对象。会话失效应返回 401，当前应用无绑定应返回 409，两种情况都不能兑换手机号。手机号授权码过期时应返回 400，保留登录态和原有绑定。接入业务系统时，用实际认证组件替换测试中的会话表。

使用[多租户登录](scenarios/multi-tenant.md)时，登录会话绑定租户、AppID 和 OpenID。手机号请求从可信路由取得租户，核对会话后重新选取服务。构造 `MultiTenantPhone` 时，Spring Boot 和 Solon 多账号项目传入 `tenants::getWxMaService`，原生 SDK 的服务端租户映射传入 `services::get`。检查实际 AppID 和当前用户的绑定，全部匹配后再把所选服务、授权码和 OpenID 交给[手机号示例](scenarios/miniapp-phone.md)。顶层请求在 `finally` 中执行 `WxMaConfigHolder.remove()`，包括提前返回和异常分支。

Spring MVC 项目可以[组合导出多租户模板](templates/README.md#多租户登录后绑定手机号)。登录后租户对应的 AppID 被替换，手机号请求应在兑换前返回 409。若兑换期间用户的绑定被更换，在 `Bindings.bindIfCurrent` 中复核并返回冲突，保留最新绑定。检查 `review.flowTest` 时使用多租户工程自己的测试报告。

参照[多租户绑定代码](examples/miniapp-login/MultiTenantPhone.java)、[独立服务验收](examples/miniapp-login/TenantFlowChecks.java)和[共享模式测试](examples/miniapp-login/MultiTenantPhoneTest.java)，让两个应用返回相同 OpenID。拿 north 的会话请求 south 时，应在兑换授权码前拒绝，两个租户的绑定都不变。随后在同一线程用 south 的合法会话请求，确认只对 south 生效。

## 小程序登录后支付

使用 Spring MVC 单账号 Starter 的项目可[一次导出登录、下单、通知和退款模板](templates/README.md#组合导出)。先核实哪些业务组件已经存在，再迁移需要的部分。

1. [登录](scenarios/miniapp-login.md)时按小程序 AppID 和 OpenID 建立会话。客户端提交订单号，服务端按会话校验订单归属。
2. [JSAPI 下单](scenarios/pay-jsapi.md)使用与登录小程序相同且已与商户绑定的 AppID，从该应用的绑定读取付款人 OpenID。金额取自本地订单。
3. 前端调起后等待[支付通知](scenarios/pay-notify.md)或主动查单。用另一小程序的绑定测试，确认不能跨应用下单。

在[小程序收款组合测试](templates/flows/MiniappCheckoutTest.java)中核对预支付和入账的区别。替换内存订单实现后，另用并发通知验证数据库唯一约束和事务回滚。

## 公众号网页授权后支付

[网页授权](scenarios/mp-oauth.md)先完成 state 校验。用公众号身份匹配业务订单，并按该公众号选择支付配置。按[JSAPI 下单](scenarios/pay-jsapi.md)返回的支付参数调起，不能用[页面 JS-SDK 签名](scenarios/mp-js-sdk.md)替代支付参数。模拟同一用户同时绑定公众号和小程序，核对付款人属于本次公众号。

用 `mp-oauth pay-jsapi pay-notify` [组合导出](templates/README.md#组合导出)并运行 [MpCheckoutTest](templates/flows/MpCheckoutTest.java)。它模拟浏览器会话轮换和商户通知。在业务系统中，保留授权前的会话再次请求下单，确认不能获取支付参数。用新会话下单后核对付款人所属公众号，收到[支付通知](scenarios/pay-notify.md)后再核实商户、AppID、原单和金额。

## 第三方平台服务多个租户

从[授权入口](scenarios/open-authorize.md)为当前租户生成一次性关联标识，回调后持久化平台、租户、授权方及权限。后台任务以租户和授权方为输入，执行时校验有效绑定，再[代公众号调用](scenarios/open-mp.md)或[代小程序调用](scenarios/open-miniapp.md)。撤销授权后使队列中的旧任务失效。用两个租户交换授权方 ID，断言调用前拒绝。

## 商户回调后向用户发送消息

[组合计划](onboarding.md#商户回调后向用户发送消息)适用于已有下单或退款系统，需要新增商户回调和用户通知的项目。保留原系统配置的通知 URL，核实它能路由到相应入口。

1. **确认结果。** [支付回调](templates/pay-notify/PayNotifyService.java)通过验签、解密和订单核对后，在 `Ledger.creditIfPending` 的首次入账事务中写入待通知事件。以商户、订单和事件类型建立唯一约束，主动查单确认也走同一状态转换。
2. **区分退款状态。** [退款回调](templates/pay-refund-notify/PayRefundNotifyService.java)通过 `Inbox.insertIfAbsent` 幂等保存事件。后台仅在首次确认 `SUCCESS` 的事务中写入成功通知任务。以商户、退款单号和事件类型去重，允许同一订单的多次部分退款。不要把 `ABNORMAL` 或 `CLOSED` 发成退款成功。
3. **提交后发送。** 回调成功应答只依赖本地处理结果。后台任务按业务事件编号重新读取收件应用的用户绑定、模板和授权，以有权限的服务身份调用消息 Service。付款人的 OpenID 不能跨应用使用。避免在回调内同步请求发送接口。
4. **处理失败。** 重复回调应得到相同的成功应答，不再创建任务。模拟发送超时或受理后写回失败，检查待核对记录仍然存在。核实消息结果后再决定是否补发，不能再次入账或申请退款。

组合导出 `pay-notify` 和 `miniapp-subscribe` 时自动附带 [PaidMiniappMessageTest](templates/flows/PaidMiniappMessageTest.java)。测试从 MockMvc 支付回调开始，调用实际的两个 Service，模拟微信 SDK 响应。它在回调返回后单独调用消息 Service，避免把微信推送耗时计入回调。

| 业务情况 | 离线断言 |
|---|---|
| 重复回调、任务重投和用户重新授权 | 只有一次入账和一次发送。收件人取自小程序绑定，收件应用与支付应用不同 |
| 金额不符、同一订单出现不同交易号、订阅授权失效 | 拒绝错误金额与交易号，原交易不变。无授权时不发送 |
| 本地提交失败 | 不应答成功，未入账也没有任务。恢复后重投回调可正常入账 |
| 发送超时、发送成功后写回失败 | 超时登记 UNKNOWN，写回失败保留领取记录。再次收到支付回调或任务也不重发 |

将回调换成 `pay-refund-notify` 时，导出 [RefundMiniappMessageTest](templates/flows/RefundMiniappMessageTest.java)。回调返回 204 表示本地已保存通知。后台消费者只为 `SUCCESS` 生成退款成功消息任务。

| 业务情况 | 离线断言 |
|---|---|
| 同一订单两笔部分退款，同一退款换通知 ID 重投 | 按商户、退款单号和状态去重。两笔退款各自取得订阅授权后各发送一次 |
| 退款异常或关闭 | 两条通知均保存，不生成成功任务。异常退款随后收到成功回调时只生成一条任务 |
| 找不到退款单、保存失败、金额或事件类型不符 | 前两种返回 503，后两种返回 400，均未保存通知。存储恢复后重投成功 |
| 消息发送超时 | 保留 UNKNOWN 状态，重复回调和重新授权都不会触发自动重发 |

以下命令在新目录验证组件装配和上述流程。测试用内存对象模拟一个订单的入账与通知任务，仅供离线验证。业务系统仍需实现数据库事务、唯一约束与后台消费者，并补测并发回调、事务回滚和任务重复投递。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-notify miniapp-subscribe \
  --maven-sdk 4.8.7.B --dest target/payment-message
mvn -f target/payment-message/pom.xml test

python3 -B scripts/ai-docs/wxjava.py template pay-refund-notify miniapp-subscribe \
  --maven-sdk 4.8.7.B --dest target/refund-message
started=$(python3 -c 'import time; print(time.time_ns() // 1000000)')
mvn -f target/refund-message/pom.xml test &&
  python3 -B scripts/ai-docs/wxjava.py plan '处理退款回调后发送小程序订阅消息' \
    --project target/refund-message --review --reports-after-ms "$started" --handoff
```

交付清单应显示参考流程测试 `passed`，可确认通过 4/4 个方法。核对支付流程时把需求换成“处理支付回调后发送小程序订阅消息”，项目目录改成 `target/payment-message`，并在支付工程测试前重新记录时间。单独审查一个场景不会生成组合流程结论。详见[核对测试执行记录](onboarding.md#核对测试执行记录)。

## 支付或退款回调后发送公众号消息

使用[商户回调流程](#商户回调后向用户发送消息)保存业务事件。后台用收件公众号的 AppID 查找该用户在此公众号绑定的 OpenID。下表每个组合有 4 个离线用例。

| 收件方式 | 支付回调 | 退款回调 | 领取任务时核对 |
|---|---|---|---|
| [模板消息](scenarios/mp-template.md) | [PaidMpTemplateTest](templates/flows/PaidMpTemplateTest.java) | [RefundMpTemplateTest](templates/flows/RefundMpTemplateTest.java) | 核对收件资格和已批准模板，调用 `getTemplateMsgService().sendTemplateMsg` |
| [订阅通知](scenarios/mp-subscribe.md) | [PaidMpSubscribeTest](templates/flows/PaidMpSubscribeTest.java) | [RefundMpSubscribeTest](templates/flows/RefundMpSubscribeTest.java) | 同时预留本次授权和事件，调用 `getSubscribeMsgService().send`。新授权不能让已领取的事件再次发送 |

例如，处理退款回调后发送公众号订阅通知，在新目录执行以下命令。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-refund-notify mp-subscribe \
  --maven-sdk 4.8.7.B --dest target/refund-mp
started=$(python3 -c 'import time; print(time.time_ns() // 1000000)')
mvn -f target/refund-mp/pom.xml test &&
  python3 -B scripts/ai-docs/wxjava.py plan '处理退款回调后发送公众号订阅通知' \
    --project target/refund-mp --review --reports-after-ms "$started" --handoff
```

检查金额不符的支付通知和 `ABNORMAL`、`CLOSED` 退款通知均不触发成功消息。受理时按字符串保存完整消息 ID，缺失时记录 `UNKNOWN`，保留领取记录并人工核对。重复回调不能引发重发。每个组合独立审查，模板消息报告不能代替订阅通知报告。示例模拟 SDK 返回和事件存储，生产中还需验证实际模板字段、授权有效期、并发领取和写回失败。

## 企业微信网页授权后发送应用消息

适用于员工在企业微信内登录业务系统，再由有权限的操作人触发一条已有的成员通知。两个入口共用同一企业、同一自建应用的 `WxCpService`。若已接入登录，仅导出 `cp-message`，复用现有业务会话。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '企业微信网页授权后发送应用消息'
python3 -B scripts/ai-docs/wxjava.py template cp-oauth cp-message --maven-sdk 4.8.7.B --dest target/cp-login-message
mvn -f target/cp-login-message/pom.xml test
```

1. 用[网页授权](scenarios/cp-oauth.md)建立登录态。`Sessions` 按企业、应用和原浏览器会话原子消费一次性 state，核实成员身份与访问权限后轮换会话。回调只完成登录并跳转。将已认证的业务用户映射为 `Principal`。
2. 操作人通过 `POST /wechat/cp/events/{eventId}/send` 触发[应用消息](scenarios/cp-message.md)。`Deliveries.claim` 核对操作人、企业、应用和事件权限，原子领取待发事件。收件人和正文都从服务端读取，拒绝广播。示例模拟有权代发的操作人。若只通知本人，在领取事件的事务内核对收件人的 UserID 与本次登录在该企业和应用下绑定的 UserID 一致。用他人的事件 ID 请求时应返回 409，且不调用发送接口。
3. 202 表示接口已受理。遇到发送超时，先持久化 `UNKNOWN` 并核查结果，重复请求不能再次领取同一事件。用 [CpOauthMessageTest](templates/flows/CpOauthMessageTest.java) 核对跨浏览器回调、应用切换、重复请求和超时。测试以单浏览器内存状态模拟认证，另用实际会话组件验证过期、轮换和跨节点并发消费。

## 支付成功后发送企业微信通知

先确认企业微信通知的收件人。群机器人使用独立的 [Webhook](scenarios/cp-robot.md)。以下流程只向自建应用可见的单个成员发送[应用消息](scenarios/cp-message.md)。

已确认支付结果时，输入“支付成功后发送企业微信应用消息”，只接入 `cp-message`。需要新增境内普通商户 V3 回调时，明确说“处理支付回调后发送企业微信应用消息”。退款使用“处理退款回调后发送企业微信应用消息”。也可在 MCP 使用 `plan_integration`，传入 `{"topic":"messaging","answers":{"recipient":"payment-event","event":"paid","delivery":"cp-message"}}`，退款时把 `event` 改为 `refunded`。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-notify pay-refund-notify cp-message \
  --maven-sdk 4.8.7.B --dest target/pay-cp-message
mvn -f target/pay-cp-message/pom.xml test
```

- [支付流程测试](templates/flows/PaidCpMessageTest.java)模拟首次入账和通知任务同时提交或同时失败。生产环境把两次写入放在同一事务，查单与回调共用状态转换。按商户、订单和事件类型去重。提交失败时不应答成功，重投后只入账一次。
- [退款流程测试](templates/flows/RefundCpMessageTest.java)按商户、退款单号和状态保存通知。仅为 `SUCCESS` 创建成功消息任务。同一订单两笔部分退款各通知一次，换通知 ID 重投不新增任务。
- 提交后由后台以受限身份调用 `CpMessageService.send`。`Deliveries.claim` 核对企业和应用，按商户与岗位映射成员 UserID，不能用付款人 OpenID 代替。结果未知或写回失败时保留领取记录，核实结果后再决定是否补发。通知失败不回滚入账，也不重新申请退款。

测试在内存中模拟存储和后台消费。接入时用业务数据库复验事务回滚、并发领取和任务重投，并验证实际的岗位权限及成员可见范围。

## 商户回调后的企业微信群提醒

需要新增境内普通商户 V3 回调和内部群提醒时，输入“处理支付回调后发送企业微信群机器人消息”或“处理退款回调后发送企业微信群机器人消息”。只补发送端时，输入“已有退款回调，只向企微群机器人发通知”。[群机器人](scenarios/cp-robot.md)只用于已授权的内部业务群，面向买家发送通知时另选客户订阅或模板消息。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '退款回调后发企微通知' --answers '{"delivery":"cp-robot"}' --handoff
python3 -B scripts/ai-docs/wxjava.py template pay-notify pay-refund-notify cp-robot \
  --maven-sdk 4.8.7.B --dest target/pay-cp-robot
mvn -f target/pay-cp-robot/pom.xml test
```

只需要一种回调时，从导出命令里去掉另一种。测试使用内存存储、模拟的微信服务和占位 Webhook，不会向群发消息。

- [支付测试](templates/flows/PaidCpRobotTest.java)在首次入账时写入唯一任务，验证金额错误、交易号冲突、提交失败和重复回调。生产环境将入账和写任务放在同一数据库事务内。
- [退款测试](templates/flows/RefundCpRobotTest.java)在通知落库后异步处理。按商户和退款单号区分多笔部分退款，只有首次确认 `SUCCESS` 时才创建成功提醒，重投和重复扫描不得补发。
- 事务提交后由授权后台任务调用 `CpRobotService.send`。在 `Outbox.claimIfPending` 中核对操作人、企业、业务群和事件的归属，执行限流和原子领取。服务端读取对应群的 Webhook key，禁止从请求中接受地址或消息正文。只发送已审核的脱敏文本，不提及成员。
- 发送超时或结果写回失败时保留领取记录，人工核对后再决定是否补发。轮换 Webhook 或暂停群提醒时保持回调和对账可用。

## 多小程序统一用户体系

使用[租户服务](scenarios/multi-tenant.md)选择当前小程序。先匹配租户、AppID、OpenID，再根据业务授权及同一开放平台下可用的 UnionID 查关联。身份冲突要求已验证的绑定流程。不同平台或缺失 UnionID 时不能自动合并。测试同一人在两个应用、两个不同用户均缺失 UnionID、已有绑定冲突三种情况。

## 登录、收款、申请退款和双通知

向 `plan` 或 `plan_integration` 提交“小程序登录后下单支付，境内普通商户 V3，需要退款和退款通知，不分账”。公众号场景把“小程序登录”改为“公众号网页授权”。省略商户模式时先回答向导问题。

向导的 `refund=notify` 会在收款流程后追加申请退款和退款通知。支付通知按交易核对订单，退款通知按退款单独立核算，申请超时后先对账。若还要面向用户的只读退款查询，选择 `refund=full`。已有下单和退款服务、只缺通知时使用“接收支付和退款回调”。
