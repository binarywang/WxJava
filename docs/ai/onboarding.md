# 在已有项目中首次接入 WxJava

可直接使用 [wxjava-init](../../skills/wxjava-init/SKILL.md) 和[安装脚本](tools.md)，或将下面的需求发给已连接 [MCP](mcp.md) 的 Agent。

> 给现有商城接入小程序支付，普通直连商户，需要退款，不分账。先查看现有登录、订单和事务处理，核对实际依赖与配置键。仅追问无法从项目判断的事项，列出改动和离线验证方案。

把第一句业务需求传给 `plan_integration`，`answers` 初始传 `{}`。上例已说明需要退款、不分账，但还要确认是否使用境内普通商户 V3。保留返回的 `answers` 和原始需求，按 `id` 追加选项。确认后对应 `{"merchant":"direct","channel":"miniapp","refund":"yes","sharing":"no"}`，依次查看 miniapp-login、pay-jsapi、pay-notify、pay-refund。已有登录时先检查能否复用。ready 表示可以选取示例，review 表示需要核实 notes，不能直接套用其他渠道。

对“小程序登录后下单支付”和“公众号网页授权后下单支付”，`search_capability` 返回的 `channelHint` 分别是 `miniapp` 和 `wechat`。调用 `plan_integration` 时保留原始需求作为 `topic`，首轮传 `answers={}`。确认境内普通商户 V3 后传 `{"merchant":"direct"}`，工具会带上对应渠道，只询问未说明的退款或分账选择。商户模式、退款和分账可用逗号分隔，顺序不限。仅收款时可直接运行以下命令。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '小程序登录后下单支付，境内普通商户 V3，不退款，不分账'
```

明确需要申请退款时可写“需要退款”，需要完整流程时写“申请退款、查询退款和退款通知”。只查询已有退款或接收退款结果时，分别使用 `pay-refund-query` 或 `pay-refund-notify`。选择“需要分账”时，按[收款模板](templates/README.md#分账订单)从服务端订单读取分账标记。预检会编译下单模板。已有订单只核对原下单参数。

按 `template.scenarios` [导出并运行组合测试](templates/README.md#独立运行-mockmvc-测试)。公众号入口的首项是 `mp-oauth`，小程序入口的首项是 `miniapp-login`，随后均为 `pay-jsapi` 和 `pay-notify`。核实登录 AppID 与支付 AppID 一致，服务端按当前用户和 AppID 读取 OpenID。预支付成功不能作为入账依据。

公众号项目同时导出 `mp-oauth`、`pay-jsapi` 和 `pay-notify` 时会带上 [MpCheckoutTest](templates/flows/MpCheckoutTest.java)。它验证旧浏览器会话不能下单，其他浏览器和其他公众号不能消费本次 state，重复回调不能再次兑换授权码。支付 AppID 与登录绑定不一致时不创建预支付单，其他 AppID 的支付通知不得入账。在 `mp-oauth` 步骤查看 `review.checkoutTest`，联调时还需确认集群共享的一次性 state 存储、过期时间和会话轮换。

单独组合 `pay-jsapi` 和 `pay-notify` 时，[BoundCheckoutTest](templates/flows/BoundCheckoutTest.java) 从 SDK 下单请求构造模拟通知，检查已有 OpenID 绑定、订单归属、预支付不入账、金额与商户匹配、重复通知和交易号冲突。加入公众号授权或小程序登录后，导出对应的登录收款测试。内存账本和模拟验签结果只用于离线测试，联调时还要验证真实签名、数据库事务和并发去重。

同时导出 `miniapp-login`、`pay-jsapi` 和 `pay-notify` 时会带上 [MiniappCheckoutTest](templates/flows/MiniappCheckoutTest.java)。它用同一笔模拟订单检查登录绑定、跨应用与跨用户拒绝、预支付不入账、通知金额和重复交易。宿主用内存模拟，实际项目还需验证数据库并发、事务回滚和微信通知验签。用上述命令追加 `--project <工程目录> --review`，在登录步骤查看 `review.checkoutTest`。三个步骤中任一服务更新后都应重跑。新快照记录 `gaps.checkoutTest` 和 `evidence.checkoutMethodsPassed`。

```sh
python3 -B scripts/ai-docs/check_standalone.py --isolated --flow miniapp-login+pay-jsapi+pay-notify --flow mp-oauth+pay-jsapi+pay-notify --java-target 8 --test-framework testng
```

申请退款并接入查询和通知时，将上例的 `refund` 设为 `full`。已有境内普通商户 V3 退款单时，可直接说“退款查询和回调”，或在 MCP 中传入 `{"topic":"payment","answers":{"merchant":"direct-refund-followup"}}`。组合计划仅包含 `pay-refund-query` 和 `pay-refund-notify`。这两项不发起退款，前者只向获授权的用户返回状态，后者接收微信通知并保存待处理事件。

需要同时开发申请和用户查询入口时，可说“申请退款后查询退款状态”，或在支付向导选 `direct-refund-query`。操作员通过 `pay-refund` 申请和对账，用户通过 `pay-refund-query` 查看自己的退款进度。若只需操作员主动对账，单独选择 `pay-refund` 即可。

只需普通商户 V3 退款申请和通知时，可说“申请退款并接收退款通知”，或在支付向导选 `direct-refund-notify`。如还需用户查询入口，说“申请退款、查询退款和退款通知”，或选 `direct-refund-full`。[RefundRecoveryTest](templates/flows/RefundRecoveryTest.java) 验证申请超时后按原单对账、提前到达的通知重投、金额或微信退款单号不符时拒绝记账，以及对账和通知消费共用幂等确认。

组合导出时，[RefundStatusTest](templates/flows/RefundStatusTest.java) 模拟同一订单下的两笔部分退款。查询成功不写入通知事件。通知早于本地退款记录时应允许重试，重复通知保留首条事件，不同退款单或状态分别存储。联调时还需验证真实验签、数据库唯一约束和后续消费者的状态变更。

```sh
python3 -B scripts/ai-docs/wxjava.py template pay-refund-query pay-refund-notify \
  --maven-sdk 4.8.7.B --dest target/refund-status
mvn -f target/refund-status/pom.xml test
```

可选主题有 login、payment、messaging、authorization、transfer、account-mode。向导使用安装包自带的决策树。切换索引后需用 get_example 确认目标版本提供该场景。

### 多账号先确认产品和凭据归属

“多个小程序登录”会选择[小程序多租户](scenarios/multi-tenant.md)，核对现有的 `wx.ma.apps` 和 `WxMaMultiServices`。“公众号多租户”会选择[公众号多账号](scenarios/multi-account.md)，已使用多账号 Starter 或 Solon 多账号插件时复用 `WxMpMultiServices`，按可信账号键选择服务。原生 SDK 项目保留 `switchover` 调用。

已有项目只说“小程序登录”时，`plan` 会检查启动模块和提供的 classpath。若明确使用 `wx-java-miniapp-multi-spring-boot-starter` 或 `wx-java-miniapp-multi-solon-plugin`，自动选择 `multi-tenant`，包括登录向导和小程序支付流程中的登录步骤。附加模块单独声明、依赖冲突或 classpath 不完整时不会自动切换。显式指定 `miniapp-login` 仍保留原指南，遇到多账号装配时提示复核。

“多个小程序登录并绑定手机号”会依次选择 `multi-tenant` 和 `miniapp-phone`，按现有装配方式共用同一份租户映射。已有原生 SDK 的项目复用服务端维护的租户服务映射。MCP 可直接传这句话，也可用 `{"topic":"login","answers":{"entry":"multi-tenant-phone"}}`。已有单账号 Starter 时先核实装配，工具会标为 `review`。

已有登录时，描述为“小程序登录已接好，只需要绑定手机号”。启动模块使用多账号 Starter 时，方案会给出 `template.miniappMode=multi`。尚未提供工程时可以直接说“多个小程序已登录，只绑手机号”，或使用 `{"topic":"login","answers":{"entry":"multi-tenant-phone-only"}}`。按[手机号模板](templates/README.md#多租户登录后绑定手机号)复用现有会话，只接入手机号接口。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '多个小程序登录并绑定手机号' --project /absolute/shop
```

按手机号步骤的 `template.scenarios` [组合导出多租户模板](templates/README.md#多租户登录后绑定手机号)。使用 `template multi-tenant miniapp-phone`，并以相同组合预检。旧版文档包若缺少该组合，请参照[多租户绑定流程](workflows.md#小程序登录后绑定手机号)迁移校验和测试，勿单独导出单账号手机号模板。

只说“多租户”或“多账号切换”时，`plan` 和 MCP 的 `plan_integration` 会进入 `account-mode` 向导。确认是自有多个小程序后，传 `{"topic":"account-mode","answers":{"mode":"multi","product":"miniapp"}}`。如果由客户授权给第三方平台，使用 `{"topic":"account-mode","answers":{"mode":"delegated"}}` 核对[平台授权](scenarios/open-authorize.md)，不要要求客户提供小程序密钥。

### 小程序登录与手机号授权

在需求里说明登录是否已经接好，以及本次是否需要绑定手机号。单账号项目可以用以下说法核对 `plan` 返回的 `steps`。

| 需求 | 预期步骤 |
| --- | --- |
| 小程序用 code 获取 OpenID | 用 `miniapp-login` 在服务端换取 OpenID 并建立业务会话 |
| 小程序登录后暂不绑定手机号 | 只接入 `miniapp-login` |
| 已实现小程序登录，只需绑定手机号 | 只接入 `miniapp-phone`，复用当前会话 |
| 小程序登录成功后绑定手机号 | 依次接入 `miniapp-login`、`miniapp-phone`，共用一份依赖和配置 |
| 小程序手机号一键登录 | 先确认是否已有登录态，手机号授权码不能代替登录码 |

收到 `entry` 追问时，向 CLI 的 `plan` 或 MCP 的 `plan_integration` 再次传入原需求，并从 `choices` 中选择。单账号已有登录态选 `miniapp-phone-only`，需要先接登录选 `miniapp-phone`。多租户对应 `multi-tenant-phone-only` 和 `multi-tenant-phone`，两种选择都复用租户映射。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '小程序手机号一键登录' --answers '{"entry":"miniapp-phone"}'
python3 -B scripts/ai-docs/wxjava.py plan '多租户小程序手机号登录' --answers '{"entry":"multi-tenant-phone-only"}'
```

若允许用户跳过绑定，但仍要提供绑定入口，可说“小程序登录后不强制绑定手机号，但支持用户主动绑定手机号”。用户拒绝授权时保留登录态。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '小程序登录并绑定手机号' --project /absolute/shop
python3 -B scripts/ai-docs/wxjava.py template miniapp-login miniapp-phone --maven-sdk 4.8.7.B --dest target/identity-example
mvn -f target/identity-example/pom.xml test
```

MCP 的 `plan_integration` 可传同一句需求和空的 `answers`，也可传 `{"topic":"login","answers":{"entry":"miniapp-phone"}}`。用 `get_example` 组合读取时传 `{"scenario":"miniapp-login","include_scenarios":["miniapp-phone"],"template":"all"}`。按[组合流程](workflows.md#小程序登录后绑定手机号)对接会话和手机号绑定。上例在独立工程运行参考测试。接入已有项目时，用实际依赖组合预检两个步骤，确认 SDK 支持带 OpenID 的手机号接口。

### 网页登录先确认打开页面的客户端

需要登录后向企业成员发通知时，使用[企业微信网页授权后发送应用消息](workflows.md#企业微信网页授权后发送应用消息)。MCP 的 `plan_integration` 可传 `{"topic":"login","answers":{"entry":"enterprise-message"}}`。按 `template.scenarios` 将 `cp-oauth` 和 `cp-message` 一起导出。已有登录时，只选 `cp-message`。

把“微信内 H5 登录”或“企业微信内 H5 登录”传给 `plan` 或 MCP 的 `plan_integration`。前者选择[公众号网页授权](scenarios/mp-oauth.md)，后者选择[企业微信网页授权](scenarios/cp-oauth.md)。仅提供 `snsapi_base` 或“H5 登录”时，先确认入口。两个 SDK 都使用这一授权范围。

公众号示例只用 OpenID 建立业务会话。涉及头像、昵称等用户资料时另行确认授权需求。只说“微信扫码登录”时，按 `login` 向导的 `entry` 选项确认实际入口。

“PC 网站微信扫码登录”直接选择[网站应用登录](scenarios/website-login.md)，也可传 `{"topic":"login","answers":{"entry":"website"}}`。网站应用使用 `weixin-java-mp` 的 `buildQrConnectUrl` 和 `snsapi_login`，单独提供网站应用凭据。已有公众号时保留其配置。移动 App 微信登录会返回 `review`，先核对移动应用注册、客户端 SDK 和授权码交接。

### 网页支付按实际浏览器选渠道

“微信内 H5 网页获取 OpenID 后发起支付”会先确认商户模式。境内普通商户 V3 只收款时，计划依次包含公众号网页授权、JSAPI 下单和支付通知。若需求是“小程序登录获取 OpenID 后支付”，第一步改用小程序登录。核对付款人的 OpenID 属于下单使用的 AppID，已有可信绑定时复用原有登录流程。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '微信内 H5 网页获取 OpenID 后发起支付，普通商户 V3，只收款'
```

已有小程序或公众号登录，且能从服务端按用户和支付 AppID 取得对应 OpenID 时，可说“已有公众号 OpenID，只接 JSAPI 下单和支付通知”。`channelHint=jsapi-bound` 会复用这份绑定。普通商户 V3 只收款时，导出清单只有 `pay-jsapi` 和 `pay-notify`。在 `Orders.claim` 中校验订单归属并读取绑定，不要接受客户端指定的 OpenID。若还要主动查单，使用下方的 `jsapi-query`。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '已有小程序 OpenID，只接 JSAPI 下单和支付通知，普通商户 V3，只收款'
```

已有项目可用 `plan --review` 检查渠道。若只找到其他渠道的下单调用，`review.otherPaymentChannels` 会给出目标渠道和最多五处相关调用位置。例如已有 H5 的项目新增 Native 时，先沿调用位置核对订单和支付配置，保留原有 H5 入口。其他渠道的调用和测试不计入 Native 验收。动态渠道需要另行追踪运行时取值。

`review.business.sites[].paymentChannel` 逐次记录 `createOrderV3` 的渠道。值为 `unknown` 时，按文件和行号追踪首参来源。共用下单方法时，对每个入口分别用 Mockito 验证渠道和返回值。例如 Native 返回二维码链接，H5 返回跳转地址，两者都是字符串，编译无法区分。保留正确的动态路由。

已有分账单时，直接用“微信支付查询分账结果”或 `pay-profit-sharing-query` 进入[只读分账查询](scenarios/pay-profit-sharing-query.md)。从本地授权记录读取商户分账单号和微信支付订单号。查支付订单、查分账回退和查剩余待分金额各用不同接口。

在同版 API 索引可用时，复用检查和测试审查也能识别直接注入的 `ProfitSharingService` 与 `TransferService`。保留现有注入方式，用明确的 SDK 类型导入或全限定类名帮助定位调用。

审查查询代码时，按 `review.business.sites[].sharingQueryIssues` 定位 `profitSharingQueryV3` 的调用行。工具在同一方法内比对双参数调用和返回对象的 `equals` 或 `Objects.equals` 检查。首参应与 `getOutOrderNo()` 对应，第二个参数应与 `getTransactionId()` 对应。

- `reversed` 表示两个比对关系与参数顺序相反，`duplicate` 表示两个实参使用了同一变量或字段。
- `outOrderNo` 和 `transactionId` 表示未找到对应比对。对象重新赋值或再次发起查询后，不继续采信后面的比对。
- `unconfirmed` 表示重载或封装方式需要人工追踪。工具不会执行代码，也不能证明比对失败时业务一定拒绝返回。用不同编号模拟串单，核实调用顺序和拒绝路径。

`gaps.sharingQuery` 汇总已列出的分账查询检查项数量。旧快照缺少该指标时，用同版工具重建该场景基线。

选择“需要分账”并开启 `review` 后，查看下单步骤的 `review.business.sites[].profitSharing`。工具在同一方法内按调用顺序核对 `createOrderV3` 的请求变量、`setSettleInfo` 和 `setProfitSharing`。能定位标记时，`line` 指向设置标记的位置。

- `literalTrue` 表示找到了直接传入的 `true` 或 `Boolean.TRUE`。仍需验证只有服务端核准的订单进入该分支。
- `disabled` 表示找到了显式关闭或清空标记的调用。先区分该入口是否只处理普通订单。
- `unconfirmed` 表示未找到直接设置，或使用了动态渠道、条件表达式、封装方法等写法。保留正确的动态逻辑，用 Mock 捕获实际请求核对。

`gaps.profitSharing` 统计已列出的下单调用中 `disabled` 和 `unconfirmed` 的数量。该指标不证明分账已执行。旧分账方案缺少此指标时重新生成基线。普通收款和复用已有订单的方案不增加该指标。

增量验收的 `gaps.paymentChannel` 统计已列出的未知渠道调用。数量增加会提示回归，需结合业务测试判断。含 JSAPI、Native、APP 或 H5 下单的旧快照缺少该指标时，用同版工具重建基线。

“PC 网站扫码支付”使用 [Native 下单](scenarios/pay-native.md)。已有收款二维码时，查询状态只需 `pay-order-query`。

检查支付调起参数时，若方法只下单一次、用结果的 getter 直接写入并返回同一个 Map，查看 `review.business.sites[]` 中对应渠道的问题列表。按 `line` 定位，核对 `field` 和 `getter`。两种渠道的键名大小写不同。

| 场景 | 问题列表 | 修复示例 | 增量验收 |
|---|---|---|---|
| [小程序或公众号 JSAPI](scenarios/pay-jsapi.md#调起支付的-http-响应) | `jsapiLaunchIssues` | 用 `timeStamp` 接收 `getTimeStamp()`，用 `package` 接收含前缀的 `getPackageValue()` | `gaps.jsapiLaunch` |
| [原生 APP](scenarios/pay-app.md) | `appLaunchIssues` | 用 `timestamp` 接收 `getTimestamp()`，用 `partnerid` 接收 `getPartnerId()` | `gaps.appLaunch` |

`review.jsapiLaunchWarnings`、`review.appLaunchWarnings` 和对应快照指标按已列出的调用位置及字段计数。缺少相应指标的旧快照需用同版工具重建。同一字段的键名或 getter 写错时，按提示修正原有映射，避免重复添加。

如果从空的 `HashMap` 或 `LinkedHashMap` 开始，连续用 `put` 写入已知键和 SDK getter，然后直接返回这个 Map，还可以检查字段是否齐全。缺少字段时，`code=missing` 指向 `return` 所在行，按提示在返回前补上对应字段。发现其他渠道的独有字段时，`code=extra` 指向写入行。例如 JSAPI 响应中多出的 `prepayId` 应从调起参数中移除，服务端仍需记录预支付 ID。

出现动态键、未知键、分支赋值、`putAll` 或委托其他方法填充时，工具不推断完整字段集合。DTO、自定义序列化和最终 HTTP 响应仍需用 [MockMvc 测试](templates/README.md)核实。

境内普通商户 V3 要接入完整收款流程时，可直接说“PC 网站扫码支付，出码、查单和通知”。工具会按下单、只读查单、接收支付通知的顺序返回 `template.scenarios`，可按 [Native 组合示例](templates/README.md#native-扫码支付)一次导出。对应的向导参数是 `{"topic":"payment","answers":{"merchant":"direct","channel":"native-query","refund":"no","sharing":"no"}}`。已有下单系统时改用 `channel=existing`，保留原下单逻辑。

需要退款时，可说“PC 网站扫码支付，出码、查单和通知，普通商户 V3，申请退款、查询退款和退款通知，不分账”。用逗号分隔附加选项。若省略“不分账”，工具会保留渠道和退款范围并询问是否分账。继续使用原需求，合并返回的 `answers` 和新答案。也可用 `payment` 向导明确指定范围。

`refund=yes` 在收款步骤后追加申请退款，`refund=full` 还追加退款查询和退款通知。各步骤的 `template.scenarios` 与核对单的“组合导出”列出同一份完整清单。例如下面的命令规划六个场景。换成 `channel=existing` 时省去下单，沿用原有支付通知地址。缺少模板、账号装配不匹配或接口需要适配时，先看 `notes` 和各步骤的 `compatibility`，逐项核对后再合并。

```sh
python3 -B scripts/ai-docs/wxjava.py plan payment \
  --answers '{"merchant":"direct","channel":"native-query","refund":"full","sharing":"no"}'
python3 -B scripts/ai-docs/wxjava.py template pay-native pay-order-query pay-notify \
  pay-refund pay-refund-query pay-refund-notify --maven-sdk 4.8.7.B --dest target/native-refunds
mvn -f target/native-refunds/pom.xml test
```

“微信内 H5 支付”和“公众号网页支付”使用 [JSAPI 下单](scenarios/pay-jsapi.md)，需有支付 AppID 下的付款人 OpenID。“微信外手机浏览器支付”使用 [H5 下单](scenarios/pay-h5.md)，在浏览器跳转。只说“H5 支付”时工具会列出 H5 示例，接入前确认页面确实在微信外打开。

境内普通商户 V3 要同时接入下单、查单和支付通知时，可按下面的需求调用 `plan_integration`。工具按顺序返回三个场景，直接把 `template.scenarios` 的第一项和其余项分别传给 `get_example` 的 `scenario` 和 `include_scenarios`。

| 需求 | 支付向导 channel | 接入前核对 |
|---|---|---|
| 微信 APP 支付，下单、查单和通知 | `app-query` | 核对[原生 APP 支付](templates/README.md#原生-app-支付)的移动应用 AppID 和商户号，客户端调起结果不能作为入账依据 |
| 微信外 H5 支付，下单、查单和通知 | `h5-query` | [Wap 收银台](templates/README.md#微信外-h5-支付)使用可信终端 IP，浏览器回跳后只查单 |
| 微信内 H5 支付，下单、查单和通知 | `jsapi-query` | 复用已有 OpenID 绑定，若尚未建立，先完成[公众号网页授权](scenarios/mp-oauth.md) |
| 已有微信外 H5 下单，只接查单和回调 | `existing` | 只返回查单与通知两个场景，核对原下单请求中的通知地址 |

同一页面同时支持两种浏览器时，分别按 `payment` 向导的 `wechat` 和 `h5` 渠道核对配置与返回值。已有下单系统时，“微信内 H5 支付回调”只选支付通知，“微信内 H5 支付只查支付状态”只选查单。

### 用户只查支付状态时

“小程序支付订单查询”或“按商户订单号查单”可直接交给 `plan_integration`，选取 [pay-order-query](scenarios/pay-order-query.md)。先检查登录用户对本地订单的读权限，再按商户订单号调用 `queryOrderV3(null, orderNo)`。只要求“查单”时，先确认要查支付、退款还是小店履约。

“小程序支付下单超时，只查支付结果”沿用原单号，不创建新订单。“JSAPI 下单和查询支付状态”包含两个操作，先选择要接入的场景。下单结果不明时保留原单并核实状态，避免重复提交。

“已有 Native 扫码支付，只查订单状态”也只选 `pay-order-query`。若只处理异步通知，可说“扫码支付已下单，只接收回调”。这两种需求都复用已有收款流程，无需再次调用 `createOrderV3`。

### 检查只读查询是否触发写操作

对支付查单、退款查询和分账查询开启 `review`。如果查询方法或其下游方法调用了已识别的下单、关单、撤销、退款、分账或转账写接口，查看 `review.queryWrites.sites` 中的文件、行号和 SDK 方法名。工具分别检查直接注入的服务和通过 `WxPayService` 获取的子服务。每个场景最多展示五处，`count` 和 `gaps.queryWrites` 统计全部命中，多条路径到达同一处写调用只计一次。

工具检查所有已识别的查询方法内的写调用，并从前五个查询位置沿模块内可解析的调用向下追踪两层。间接写调用的 `sites[].calls` 按调用顺序给出一条最短路径的文件和行号。例如，查单失败后调用重试服务，重试服务再调用退款方法，可沿这两个调用位置定位触发条件。只作为上游调用者出现的方法、无法唯一确定的接口实现和更深的封装需要人工核对。

先核实只读入口能否执行到该分支。尤其检查超时和异常处理，避免查单失败后自动重下单或重提退款。用 Mock 验证查询成功、异常和结果不明时均不发起写请求。静态检查无法确认分支是否执行，也不验证数据库操作。旧查询快照缺少该指标时，请重新生成基线。

### 已经下单，只补查单和支付通知

“已完成 Native 下单，查单和通知”和“已有 JSAPI 下单，只接查单和通知”都复用原订单，只导出查单与支付通知。只需要其中一项时，可以说“已有 Native 下单，只查单”或“已有 JSAPI 下单，只接支付回调”。

“已有扫码支付，只接查单和通知”会选择 [pay-order-query](scenarios/pay-order-query.md) 和 [pay-notify](scenarios/pay-notify.md)。“已有扫码支付，查单还是回调”则会让用户选择其中一项。组合方案按境内普通商户 V3 生成，先核对商户模式和协议。服务商、跨境和 V2 场景需另选对应接口。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '已有扫码支付，只接查单和通知' --project /absolute/shop
python3 -B scripts/ai-docs/wxjava.py template pay-order-query pay-notify \
  --maven-sdk 4.8.7.B --dest target/payment-status
mvn -f target/payment-status/pom.xml test
```

[PaymentStatusTest](templates/flows/PaymentStatusTest.java) 用同一笔订单验证查单与通知。先查到 `SUCCESS` 时，账本仍应等待金额匹配的通知。通知先到时，后续查单必须核对已记录的交易号。重复通知只能入账一次，其他用户不能读取已支付订单。测试使用模拟的 SDK 响应和内存账本，联调时另验真实签名、数据库并发去重和通知丢失时的对账流程。

MCP 可直接传这句话，或使用 `{"topic":"payment","answers":{"merchant":"direct","channel":"existing","refund":"no","sharing":"no"}}`。两个步骤共用一个支付 Starter。只读查单先核对当前用户的订单权限，通知通过核验后幂等入账。导出的工程不创建订单，通知 URL 仍由原下单系统指定，需要确认网关能把通知转发到新接口。

### 区分支付回调和用户通知

“公众号接收文本消息并自动回复”会选择 [mp-message](scenarios/mp-message.md)。若后台启用了安全模式，可直接说“公众号安全模式接收文本消息并自动回复”。按 `template.mpEncrypted=true` 导出加密模板，保留 `WX_MP_AES_KEY` 占位符。关键词匹配和回复内容由业务方在 `Inbox.replyOnce` 中处理，同一账号和消息 ID 重投时复用已保存的结果。

“公众号关注后自动回复”使用 [mp-message](scenarios/mp-message.md#关注后回复欢迎语)，在回调里被动回复。若要主动通知粉丝，先确认模板或订阅授权。CLI 和 MCP 的 `plan_integration` 可在原需求上补充 `direction=push` 或 `direction=subscribe`。企业自建应用向单个员工发消息使用 [cp-message](scenarios/cp-message.md)。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '公众号关注后自动回复'
python3 -B scripts/ai-docs/wxjava.py plan '给公众号粉丝发送消息' --answers '{"direction":"subscribe"}'
python3 -B scripts/ai-docs/wxjava.py plan '企业微信给员工推送消息'
```

从原始需求确认通知的发送方和接收方。下列短语可直接传给 `plan` 或 MCP 的 `plan_integration`。

| 需求 | 处理方式 |
| --- | --- |
| 小程序支付回调、微信支付 V3 结果通知、JSAPI 支付成功回调 | 用 [pay-notify](scenarios/pay-notify.md) 和 `parseOrderNotifyV3Result`。已有下单系统只需核对通知 URL 指向新入口，无需重复下单 |
| 小程序支付退款通知 | 用 [pay-refund-notify](scenarios/pay-refund-notify.md) 和 `parseRefundNotifyV3Result` |
| 接收支付回调和退款回调 | 一次导出两个回调入口，复用商户配置，分别核对通知地址 |
| 小程序支付成功后给用户发订阅消息、退款完成后给用户发小程序订阅通知 | 用 [miniapp-subscribe](scenarios/miniapp-subscribe.md)，复用已确认的业务事件和订阅记录 |
| 公众号支付完成后给用户发送模板消息 | 用 [mp-template](scenarios/mp-template.md)，按公众号的模板和用户绑定发送 |
| 支付成功后给用户发公众号订阅消息 | 用 [mp-subscribe](scenarios/mp-subscribe.md)，核对公众号订阅授权并保存消息 ID |
| 前端支付成功回调、支付成功通知用户、退款成功通知用户 | 先确认是客户端结果、商户服务端回调，还是发给用户的消息。客户端回调不能替代服务端支付确认 |

已有下单和退款申请的境内普通商户 V3 项目，可直接说“只接支付和退款回调”或“微信支付和退款的异步回调，验签后处理”，或向 `plan_integration` 传入 `{"topic":"payment","answers":{"merchant":"direct-callbacks"}}`。确认原系统的支付、退款通知地址分别指向对应入口。两步共用同一份导出清单，无需新增下单、退款申请或消息发送服务。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '微信支付和退款的异步回调，验签后处理'
python3 -B scripts/ai-docs/wxjava.py template pay-notify pay-refund-notify --maven-sdk 4.8.7.B --dest target/pay-callbacks
mvn -f target/pay-callbacks/pom.xml test
python3 -B scripts/ai-docs/wxjava.py plan '只接支付和退款回调' --project target/pay-callbacks --review
```

检查支付步骤的 `review.eventIsolationTest`，确认 4 个方法通过。要单独复测这条流程，使用 `python3 -B scripts/ai-docs/check_standalone.py --isolated --flow pay-notify+pay-refund-notify --java-target 8 --test-framework testng`。

只说“订阅消息”时先确认用户在哪个产品订阅。明确要求“处理支付回调后发送小程序订阅消息”时，工具会依次选择商户回调和用户消息。只说“支付成功后发送小程序订阅消息”时，工具复用已确认的业务事件，只选择发送步骤。

如果只缺一个步骤，明确写出已接入或暂不需要的部分。CLI 的 `plan` 和 MCP 的 `plan_integration` 都可以用下列说法。

| 需求 | 接入范围 |
| --- | --- |
| 已有支付回调，只需要发送小程序订阅消息 | 只接入 `miniapp-subscribe`，复用已确认的支付事件 |
| 退款回调已接好，只发公众号模板消息 | 只接入 `mp-template`，仅消费退款成功事件 |
| 支付回调后暂不发企业微信应用消息 | 只接入 `pay-notify` |
| 只接收退款成功通知，不要发送公众号订阅通知 | 只接入 `pay-refund-notify` |
| 已有支付回调，只发企业微信通知 | 先确认发给应用成员还是企业微信群 |

复用已有回调时，先检查服务端是否完成验签、业务核对和幂等处理。只在事务提交后消费已确认的成功事件，按收件应用查找绑定身份。前端支付结果不能触发成功通知。

需要把这些检查写进交付清单时，保留原始需求或使用 `recipient=existing-event`。用 `source=paid` 或 `source=refunded` 标明已有事件来源。只传消息场景 ID 时，工具无法判断触发事件。下面两条命令都只生成公众号模板消息方案，清单还会提示按退款单号去重、排除异常和关闭的退款。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '已有退款回调，只发公众号模板消息' --handoff
python3 -B scripts/ai-docs/wxjava.py plan messaging \
  --answers '{"recipient":"existing-event","source":"refunded","delivery":"mp-template"}' --handoff
```

用 MCP 时，收件方式明确后，将 `search_capability` 返回的 `topic` 和 `answers` 一起传给 `plan_integration`，并设置 `handoff=true`。

#### 补充收件方式

用户只说“已有退款回调，只发订阅消息”时，先用原句获取方案。返回的 `id=delivery` 表示还需选择收件方式，`choices` 列出小程序和公众号的场景 ID。确认用户在公众号订阅后，保留原句，补充本次答案。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '已有退款回调，只发订阅消息'
python3 -B scripts/ai-docs/wxjava.py plan '已有退款回调，只发订阅消息' --answers '{"delivery":"mp-subscribe"}' --handoff
```

MCP 的 `plan_integration` 同样保留原句作为 `topic`。将追问返回的 `answers` 补全为 `{"recipient":"existing-event","source":"refunded","delivery":"mp-subscribe"}` 再调用。只传场景 ID 会丢失退款事件约束。

如果回调也要接入，说明“接收退款成功通知后给用户发订阅通知”。此时追问保留 `recipient=payment-event` 和 `event=refunded`。选定公众号后，检查两步的 `template.scenarios` 都是 `["pay-refund-notify","mp-subscribe"]`，按同一顺序导出。只导出收件场景会漏掉回调和组合测试。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '接收退款成功通知后给用户发订阅通知'
python3 -B scripts/ai-docs/wxjava.py plan '接收退款成功通知后给用户发订阅通知' --answers '{"delivery":"mp-subscribe"}'
python3 -B scripts/ai-docs/wxjava.py template pay-refund-notify mp-subscribe --maven-sdk 4.8.7.B --dest target/refund-subscribe
mvn -f target/refund-subscribe/pom.xml test
```

检查 [RefundMpSubscribeTest](templates/flows/RefundMpSubscribeTest.java) 的执行记录，核对未确认退款、授权变化、重复投递和缺少消息 ID 的处理。支付成功时对应 `event=paid`，回调步骤为 `pay-notify`。

“支付回调后发企业微信通知”会追问收件方式。单个应用成员选 `cp-message`，已授权的内部群选 `cp-robot`。选择群机器人后，按[企业微信群提醒流程](workflows.md#商户回调后的企业微信群提醒)核对群权限、服务端 Webhook 映射和脱敏正文。

### 商户回调后向用户发送消息

先确认是境内普通商户 V3，收件产品和授权方式明确后再组合接入。以下两种方式生成相同的计划。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '处理支付回调后发送小程序订阅消息' --handoff
python3 -B scripts/ai-docs/wxjava.py plan messaging \
  --answers '{"recipient":"payment-event","event":"paid","delivery":"miniapp-subscribe"}' --handoff
```

- `event` 用 `paid` 表示支付成功，用 `refunded` 表示退款成功。两者分别使用 `pay-notify` 和 `pay-refund-notify`，不会新增下单或退款申请。两种回调共用同一种发送方式时选 `both`。
- `delivery` 按实际收件产品选择 `miniapp-subscribe`、`mp-subscribe`、`mp-template`、`cp-message` 或 `cp-robot`。例如“处理退款回调后推送公众号订阅通知”返回 `pay-refund-notify` 和 `mp-subscribe`。
- MCP 用 `plan_integration` 传入自然语言和空 `answers`，或传入 `topic=messaging` 和上面的答案。若返回 `steps[].template.scenarios`，用第一项作为 `get_example` 的 `scenario`，其余项传给 `include_scenarios`，同时指定 `template=all` 和实际 `maven_sdk`。旧版需要适配时，先分别核对签名并重新预检。

#### 支付和退款共用消息服务

例如“支付和退款回调后发订阅消息”。确认收件产品为公众号后，在原需求上补充 `delivery=mp-subscribe`。也可直接向 MCP 的 `plan_integration` 传入 `{"topic":"messaging","answers":{"recipient":"payment-event","event":"both","delivery":"mp-subscribe"}}`。如果两种回调都已接好，使用 `recipient=existing-event` 和 `source=both`，仅接入发送端。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '支付和退款回调后发订阅消息' --answers '{"delivery":"mp-subscribe"}'
python3 -B scripts/ai-docs/wxjava.py template pay-notify pay-refund-notify mp-subscribe --maven-sdk 4.8.7.B --dest target/both-notices
mvn -f target/both-notices/pom.xml test
python3 -B scripts/ai-docs/wxjava.py plan '支付和退款回调后发送公众号订阅通知' --project target/both-notices --review
```

在 `pay-notify`、`pay-refund-notify` 两个步骤分别查看 `review.flowTest`，核对支付和退款各自的 4 个测试方法。另看 `pay-notify` 的 `review.eventIsolationTest`，确认[共享事件表测试](templates/flows/PaymentEventIsolationTest.java)的 4 个方法都通过。两种事件共用发送服务，业务去重键应区分事件类型。用同一订单一次支付、两次部分退款及各自的重复回调做联调，确认产生一个支付任务和两个退款任务。

参照[商户回调与消息发送](workflows.md#商户回调后向用户发送消息)实现事务内写入和提交后消费。将支付回调或退款回调与小程序订阅消息、[公众号消息](workflows.md#支付或退款回调后发送公众号消息)或[企业微信应用消息](workflows.md#支付成功后发送企业微信通知)组合导出时，工程会附带从回调到消息发送的流程测试。仍需在业务项目中验证事务提交和事件传递。

明确要求下单并处理回调时，走 `payment` 向导。服务商、子商户、跨境交易和 V2 先核对商户模式及协议。所选版本缺少通知指南时，核对实际 JAR 中的方法与返回类型。

### 用户提到退款时

用逗号把排除项单独写明。例如“已有扫码支付，只接查单和通知，不需要退款和分账”只生成支付查单与通知两个步骤。“不申请退款，只查询退款状态”则会选择 [退款查询](scenarios/pay-refund-query.md)，不会发起新退款。

先看要处理的单据和动作。搜索和接入方案使用关键词匹配，合并代码前仍须核对用户的原始要求，尤其是已执行或明确禁止的操作。

| 需求示例 | 下一步 |
|---|---|
| 微信退款、部分退款 | 先确认是申请、查单还是接收通知，不直接生成申请代码 |
| 已申请退款，想查下进度、小程序支付退款查询 | 使用 [pay-refund-query](scenarios/pay-refund-query.md)，不重新下单或申请退款 |
| 退款申请超时了，怎么查询结果 | 用原商户退款单号只读查询。需要补记微信退款单号或确认入账时，由[操作员对账](scenarios/pay-refund.md)处理 |
| 已有退款申请，只接回调 | 仅接入[退款结果通知](scenarios/pay-refund-notify.md)，复用原退款记录 |
| 申请退款已实现，现在只接查询和回调 | 组合导出退款查询和通知，不生成新的申请入口 |
| 按商户订单号查询退款 | 先从有权读取的本地退款记录找到对应的商户退款单号 `out_refund_no`。若有多笔退款，确认查询哪一笔 |
| 收到微信退款的回调 | 使用 [pay-refund-notify](scenarios/pay-refund-notify.md)，保留原始报文和四个通知头 |
| 微信小店退款回调 | 确认是[小店售后单](scenarios/store-after-sale.md)还是支付商户退款单。小店指南仅覆盖售后查询 |
| 跨境支付退款查询 | 选择 `merchant=global`，核对实际 SDK 的 `GlobalRefundService`、商户模式和币种。此分支只给核对提示 |

所选旧版指南缺少退款查询或退款通知时，先检查项目实际依赖和服务方法。不要借用申请退款代码来处理已有退款。

## 生成接入方案

可以直接传入简短业务需求，如 `python3 scripts/ai-docs/wxjava.py plan "请接入小程序绑定手机号"`。MCP 的 `plan_integration` 同样支持 `{"topic":"小程序手机号授权","answers":{}}`。工具按本地场景索引匹配，唯一命中时返回标准场景 ID。多渠道付款、服务商或 V2 支付先进入支付向导核实商户模式。含有多个独立需求时逐项确认并生成方案。没有匹配时先用 search 查关键词，不猜测相近接口。

从源码或解压的文档包根目录运行以下命令。将项目目录和导出的依赖清单换成实际路径。

```sh
python3 scripts/ai-docs/wxjava.py plan payment \
  --answers '{"merchant":"direct","channel":"miniapp","refund":"yes","sharing":"no"}' \
  --project /absolute/app \
  --classpath-file /absolute/app/target/wxjava-classpath.txt --verify
```

接入 MCP 时，在服务启动参数中指定 --project 和 --classpath-file，再调用 plan_integration。已知场景可以直接传 `{"topic":"miniapp-login","answers":{},"verify":true}`。仅规划时省略 verify。没有实际依赖时，示例保留 unchecked。

- **question** 表示还缺少业务选择。若 id 为 topic，用选中的场景 ID 替换 topic。若 id 为 build，从 builds 选择业务模块，例如单独传 `"build":"app/pom.xml"` 或命令行 `--build app/pom.xml`，导出的清单也应来自该模块。其他问题将 id 和选项键加入 answers 后再次调用。
- **review** 表示需要逐条核对 notes。未覆盖的业务分支可能只有说明，没有实施步骤。未编译、编译失败、版本冲突时不要直接照搬示例。
- **ready** 表示所列示例编译成功且没有已识别的待确认项。业务实现、测试和真实联调仍需单独完成。CLI 成功输出方案时退出码为 0，自动化请读取 status。

### 如何使用结果

1. 对照 project 的声明和 classpath 的实际版本。dependencies 合并同一产品的依赖建议。reuse 表示发现已有依赖，consider 表示待确认，review 表示装配方式存在歧义。configurationExample 来自配置指南，按业务需要选取占位符，不能推断项目已配齐。
2. 先看步骤中的 [reuseEvidence](#核对已有实现)，再检查 fileChecks 与 reuseCandidates。后者按所选模块内的文件名匹配，每类最多五项。steps 中的 suggestedFiles 只给出建议文件名，遵循已有包结构和测试风格，避免重复创建适配层。
3. 逐项检查 requires、examples 和 preflight。启用 verify 时每个场景单独编译，读取对应版本指南的上下文后再改代码。将 acceptance 转成业务测试，按 checklist 完成联调。该工具不会改写业务项目或执行联调。

报告含项目相对路径、候选业务包名和依赖信息。发给远程模型前请核对数据范围。

### 从启动模块选择 Java 包名

```sh
python3 -B scripts/ai-docs/wxjava.py plan miniapp-login --project /absolute/shop --build app/pom.xml
```

如果启动模块的 `src/main/java` 下只有一个可识别的顶层 `@SpringBootApplication` 类，且使用默认组件扫描，完整方案会在 `packageSelection` 中列出启动类文件、注解行号、基础包 `base` 和候选包 `javaPackage`。例如 `com.shop` 默认建议 `com.shop.wechat`，基础包已以 `wechat` 或 `wxjava` 结尾时直接沿用。测试目录和附加模块不参与选择。

先检查项目已有微信组件和实际扫描范围。确认后将 `steps[].template.javaPackage` 传给[模板导出与编译预检](templates/README.md#使用业务项目包名)的 `--java-package`，或传给 MCP 的 `java_package`。该建议不会改变 `template.status`，不会自动写入业务项目。交付清单只提醒核对，不展示包名。

遇到多个候选（`ambiguous`）、启动类文件内自定义扫描（`customScan`）、无法确认注解或包名（`unconfirmed`）、读取失败（`unreadable`）时不推荐包名。没有识别到启动类时省略 `packageSelection`。其他配置类、组合注解、Kotlin 和非标准源码目录需要手工检查。

### 合并前核对同名文件

运行上面的 `plan` 或 MCP `plan_integration` 后，逐步查看 `steps[].template.mergeChecks`。发现同名文件时，完整方案的 `status` 会提示 `review`。即使 `template.status` 为 `candidate`，也要先核对现有实现。例子中启动模块是 `app`，推荐包名是 `com.shop.wechat`。

| matches[].kind | 命中示例 | 合并方式 |
|---|---|---|
| `targetPath` | `app/src/main/java/com/shop/wechat/MiniappLoginController.java` | 在新目录导出模板，对比后只补缺少的逻辑，保留原有鉴权、路由与异常处理 |
| `sameName` | `lib/src/main/java/com/shared/MiniappLoginService.java` | 核对类声明、依赖关系和 Spring Bean 注册，优先复用。没有候选包名时全部按同名线索处理 |

工具只在选定模块的 `src/main/java` 查找 Controller 和 Service，在 `src/test/java` 查找测试。按实际账号模式匹配模板，每份组合流程测试列在触发该流程的步骤。每个角色的 `count` 是命中总数，`matches` 最多列出 5 个相对路径，推荐路径优先。交付清单只汇总数量。

匹配仅依据文件名和路径。没有 `mergeChecks` 时，仍须[核对已有请求映射](#核对已有请求映射)、非标准源码目录及未扫描的模块。配置文件另看 `fileChecks`。不要直接用独立工程替换业务项目。

### 核对已有请求映射

`plan` 和 MCP `plan_integration` 默认检查所选模块的 `src/main/java`，将已有 Spring MVC 入口与当前版本的 Controller 模板比较。命中时查看 `steps[].template.routeChecks`。即使类名不同，类上的 `@RequestMapping("/wechat/pay")` 和方法上的 `@PostMapping("/notify")` 也会匹配支付回调模板。

```json
{
  "method": "POST",
  "path": "/wechat/pay/notify",
  "count": 1,
  "matches": [{"file": "src/main/java/com/shop/wechat/BillingEvents.java", "line": 21}]
}
```

- 按 `matches` 打开已有方法，核对请求参数、请求头、媒体类型、组件扫描及生效环境。优先复用既有回调的验签、幂等和应答逻辑。仅凭映射重合无法断定应用启动会报错。
- `method` 和 `path` 来自模板。GET 与 POST 分开检查，未限定方法的 `@RequestMapping` 可命中两者。普通路径变量名不同也会匹配，例如 `{id}` 和 `{orderNo}`。每条模板路由的 `count` 统计命中位置，最多列出 5 处。
- 如果 `matches[].constantSources` 有值，按其中的文件和行号核对参与路径拼接的常量声明，最多列出 8 处。这里只返回声明位置。调整共享常量前先查看其他引用，避免意外修改多个入口。

例如，`@RequestMapping(ApiPaths.PAY)` 和 `@PostMapping("/" + CALLBACK)` 可以组合成示例中的支付回调路径。若 `ApiPaths` 来自另一个模块，先在方案中追加该模块的构建文件。

```sh
python3 -B scripts/ai-docs/wxjava.py plan pay-notify --project /absolute/shop \
  --build app/pom.xml --include-build shared/pom.xml
```

检查范围为首个顶层类直接声明的 Spring `@Controller` 或 `@RestController`。支持普通字符串、类的 `static final String` 字段、接口字符串常量及简单的 `+` 拼接，可按同包类型、全限定名、显式导入和显式静态导入定位。每个表达式最多 16 项，每段路径最多展开 64 步。无法解析的引用、循环和超限表达式不会用于推断。

转义字面量、嵌套类型、通配符导入的常量、方法调用、正则变量、通配路径、继承、组合注解及动态注册需人工检查。工具会归一化路径边界的斜线，实际匹配规则以应用配置为准。

### 核对单账号 Starter 的 HTTP 客户端

小程序、公众号和微信小店示例即使通过编译，启动时仍可能缺少 HTTP 客户端类。请提供[启动模块的运行时清单](#核对实际版本)，在 `dependencies[].httpClient` 查看配置键 `key`、来源 `source` 和检查结果 `status`。只检查对应的单账号 Spring Boot Starter。

- `starterDefault` 表示未发现显式设置。工具用 JDK 的 `javap` 读取实际 Starter 无参构造器中的直接枚举赋值，能确认时才返回同名字段 `starterDefault`。不会加载业务类。
- `project` 表示在启动模块找到一个候选设置，`profile` 表示它可能受环境或多文档配置影响。请确认部署时的覆盖顺序。工具只识别常见 YAML 和 properties 写法，不回显项目配置值，不解析外部配置中心、环境变量或自定义 Bean。
- `missingClasses` 会列出清单缺少的关键类。结合 `configurationReview` 和[启动排障](troubleshooting/spring-boot.md)修正依赖或配置。`review` 表示仍需核对，例如有多个候选、占位符或重复类。
- `classesFound` 只表示清单包含所需的关键类。若清单中有测试框架，换用运行时清单复查。仍应实际启动验证版本兼容性、配置绑定及 Bean 装配。

缺类或无法确认客户端时，即使示例通过编译，`steps[].template.status` 仍保持 `review`。可先在独立目录[验证真实 Starter 装配](templates/README.md#验证真实-starter-装配)，再核对实际项目。

使用 `--review` 时，步骤的 `review.httpClient` 同步记录检查结果。[增量验收](#增量验收)的 `gaps.httpClient` 在适用且缺类或无法判断时为 1，其余为 0。两次使用同版工具，依赖变化后重新导出清单。旧快照缺少该指标时，请在改动前的版本重建基线。

### 按实际版本适配

优先使用启动模块的[实际依赖清单](#核对实际版本)。有同版索引时，在 `plan` 后加 `--sdk-version auto`。CLI 只读取当前索引或 `--cache` 指定的本地目录，默认与 MCP 共用 `~/.cache/wxjava-mcp`。未提供 classpath 时，CLI 仅参考选中启动模块的声明，含[本地父 POM](doctor.md#maven-多模块项目)和[Gradle 版本目录](doctor.md#gradle-版本目录)提供的版本。若有 WxJava 坐标版本未知或多个版本并存，auto 会停止，请导出实际依赖。没有同版索引时，可省略该选项并用实际 JAR 编译当前指南。

```sh
python3 scripts/ai-docs/wxjava.py plan miniapp-phone --project /absolute/shop \
  --build app/pom.xml --classpath-file /absolute/shop/app/target/wxjava-classpath.txt --verify
```

在 CLI 或 MCP 中对照 `indexVersion` 与 `steps[].compatibility.sdkVersions`，按 `strategy` 和 `next` 处理。

| strategy | 处理方式 |
|---|---|
| sameVersion | 同版示例编译通过，继续在业务项目核实配置和行为 |
| compiledFallback | 跨版本编译通过，保留实际依赖版本，复核返回值和行为差异 |
| verify / resolveClasspath | 启用预检，或补齐依赖、排除重复类后重新导出 |
| missingModule / alignVersions | 核查启动模块的传递依赖、版本冲突和 BOM |
| adapt | 先看是否有已编译的 `adaptation.examples`，再按诊断行号核实实际类型和业务校验 |
| bindingRequired | 手机号接口只有单参数重载，不能直接去掉 OpenID 来适配 |

预检失败或受阻时，方案保留指南路径与诊断，清空对应的 `examples`。单账号 Starter 的 `resolvedVersion` 来自实际依赖，`unconfirmedKeys` 列出未在对应 Starter 元数据确认的固定键。存在未确认键时先核对属性类，再做配置绑定测试。动态账号 Map 需要另行验证。编译检查不会执行示例或业务项目。

#### 旧版缺少必要接口时

提供实际 classpath 后，`plan` 和 MCP 的 `plan_integration` 会按所选指南检查以下签名。已确认缺少接口时，工具隐藏对应示例，在 `compatibility.next` 给出原因。未启用 `verify` 时预检仍为 `unchecked`。若无法读取签名，请配置 JDK 并运行编译预检。

| 场景 | 旧版项目需要确认的能力 |
|---|---|
| [小程序码](scenarios/miniapp-code.md)、[第三方平台代小程序生成码](scenarios/open-miniapp.md) | 核对实际引入的 `weixin-java-miniapp` 是否提供支持 `checkPath` 和 `envVersion` 的八参数 `createWxaCodeUnlimitBytes`。使用短重载前核实页面校验和发布环境 |
| [文本审核](scenarios/miniapp-content.md) | `getSecurityService().checkMessage(request)` 接收 OpenID 和场景，返回审核建议。布尔结果无法区分复核和风险 |
| [新版商家转账](scenarios/pay-transfer.md) | `transferBills` 和 `getBillsByOutBillNo` 分别负责提交和按商户单号查询。旧版企业付款和批量转账使用不同流程 |
| [V3 交易账单](scenarios/pay-bill.md) | `applyTradeBill` 申请下载地址，`downloadBill(String)` 用该地址获取文件流。按日期下载的旧重载不能直接使用下载地址 |

#### 小程序登录与旧版手机号接口

提供实际 classpath 后，即使未启用 `--verify`，工具也会用 JDK 的 `javap` 核对手机号接口。4.1.0 缺少 `getPhoneNumber`，4.8.0 只有单参数方法。在“小程序登录并绑定手机号”方案中，这两版都会保留登录示例，隐藏不兼容的手机号示例，并在该步骤的 `compatibility.next` 中说明原因。不要删除 OpenID 参数来绕过检查。

此时 `preflight.status` 仍为 `unchecked`。若未提供实际依赖或无法读取方法签名，先补齐 JDK 和依赖，再用 `--verify` 编译两个步骤。签名存在时还要[检查实际实现](scenarios/miniapp-phone.md)是否发送了 `openid`。

#### 旧版公众号订阅通知

从启动模块导出实际依赖后，运行以下命令。MCP 使用 `plan_integration` 并传入 `{"topic":"mp-subscribe","answers":{},"verify":true}`。

```sh
python3 -B scripts/ai-docs/wxjava.py plan mp-subscribe \
  --classpath-file /absolute/shop/app/target/wxjava-classpath.txt --verify
```

WxJava 4.1.0 的 `WxMpSubscribeMsgService.send(WxMpSubscribeMessage)` 返回 `void`，4.8.0 返回 `String`。提供实际 classpath 后，工具会检查 JAR 中的方法签名。若返回 `void`，未开启预检时就会隐藏依赖消息 ID 的示例。开启 `--verify` 后，原指南编译失败时会将示例方法改为无返回值，保留原发送调用并重新编译。仅当 `steps[].compatibility.adaptation.status` 为 `compiled` 时才提供适配代码。原预检仍保留失败记录，方案需要复核。

旧接口正常返回时，只按本地事件登记受理。若业务必须使用微信消息 ID 关联送达结果，先核对支持该返回值的版本，不要用业务事件编号充当消息 ID。

#### 旧版支付和退款通知

例如项目使用 WxJava 4.1.0，只有当前版本的指南时，可以用实际 JAR 试编译通知代码。

```sh
python3 -B scripts/ai-docs/wxjava.py plan pay-refund-notify \
  --classpath-file /absolute/shop/app/target/wxjava-classpath.txt --verify
```

MCP 使用 `plan_integration` 并传入 `{"topic":"pay-refund-notify","answers":{},"verify":true}`。服务启动时须指定实际 classpath。

1. 先看 `steps[].preflight`。原指南不兼容时仍显示 `failed`，方案保留 `review`。
2. 当实际方法返回旧版支付通知类型，或退款通知的 `getRefund()` 返回 String 时，工具会用同一份依赖重新编译调整后的指南。只有 `steps[].compatibility.adaptation.status` 为 `compiled` 时才提供同级的 `examples`。其余情况按 `compatibility.next` 核查。
3. 适配范围仅限指南中的 Java 片段。仍需在业务模块验证原始正文、签名头、订单归属、金额和幂等处理。模板须单独预检。不要将这种类型适配套用于缺少 OpenID 校验的手机号接口。

### 跨模块检查

先用 `doctor` 或 `diagnose_project` 确认构建文件。默认只分析启动模块。若控制器、支付封装和订单服务分在不同模块，显式追加相关模块。以下命令中路径均相对于项目根目录。

```sh
python3 scripts/ai-docs/wxjava.py plan pay-refund --project /absolute/shop \
  --build web/pom.xml --include-build payments/pom.xml --include-build orders/build.gradle.kts --review
```

MCP 的 `plan_integration` 传入 `{"topic":"pay-refund","answers":{},"build":"web/pom.xml","include_builds":["payments/pom.xml","orders/build.gradle.kts"],"review":true}`。查询注入详情时保持模块及顺序一致。

- `project`、依赖建议与导出的 classpath 均面向启动模块。核对 `includedProjects` 中其他模块的声明、版本及诊断提示。只选择实际参与该业务的模块，工具不会执行构建脚本或推断运行时模块依赖。
- 如果只有附加模块声明了相关依赖，`dependencies[].action` 为 `review`，`includedDeclarations` 列出待核对的坐标。先确认启动模块能否使用已有服务实例，再决定是否补依赖。此时工具不会建议新建单账号 Starter 配置。
- 调用路径、装配候选和配置位置来自所选模块，配置键优先展示启动模块的首个命中。仅在附加模块找到的必需示例键会列入[配置核对项](#核对配置来源与绑定)。核对最终打包内容和生效的 profile。未选的子模块、符号链接与重复目录不会纳入扫描。
- 工厂类、实现类和测试报告按源码所在模块定位。用 `testCandidates[].build` 区分同名测试类。所选构建文件或已识别的本地父 POM 晚于报告时，报告会标记为过期。各模块共享扫描及读取上限，遇到截断时缩小范围重查。

### 增量验收

改动前保存一次完整审查快照。改动后重新编译、运行隔离测试，并在相同范围比较。使用 `--verify` 时，两次均要导出当时的启动模块依赖，并使用相同的检查选项。

```sh
python3 scripts/ai-docs/wxjava.py plan miniapp-login --project /absolute/shop \
  --build app/pom.xml --review --save-snapshot /tmp/login-before.json

python3 scripts/ai-docs/wxjava.py plan miniapp-login --project /absolute/shop \
  --build app/pom.xml --review --baseline /tmp/login-before.json \
  --save-snapshot /tmp/login-after.json --fail-on-regression
```

快照只能写入新文件，包含选择范围、版本和分场景计数，不含业务源码、断言内容或测试名称。MCP 保持只读。首次以 `review=true` 和 `with_snapshot=true` 获取 `snapshot`，下次将该对象作为 `baseline` 传入。不能与注入摘要或单项详情混用。

1. 先看 `incremental.regressions`，按 `at` 回到当前审查结果。新增空 catch、预检失败、测试失效、断言线索减少或扫描范围截断等都会触发提示。显式启用 `--fail-on-regression` 后，发现指标退步返回 1，参数或快照无效返回 2。
2. 查看 `improvements` 和 `remaining`，区分已经改善的指标与仍待核对的问题。版本变化见 `sdkChanges` 和 `indexChanged`，需另行复核。场景、答案、构建模块及顺序、预检和限定值选项要一致。
3. 公众号打标签、授权小程序选择、企微客户关系和部门同步会识别对应 SDK 调用的 Mockito `verify` 交互。请复核参数是否精确，使用 `any()` 也可能产生交互线索。
4. 指标按场景计数。同一场景内增减可能抵消，封装、重构和测试展示名变化可能改变计数。仅比较同一项目和可信快照，`noRegression` 只表示已比较的指标没有退步。仍需核实关键断言及实际执行记录。

### 生成交付清单

接入后让 Agent 用相同的场景和模块重新生成方案，并加上 `--handoff`。命令将 Markdown 输出到终端，适合整理到项目交付说明。

```sh
python3 scripts/ai-docs/wxjava.py plan payment --project /absolute/shop --build app/pom.xml \
  --answers '{"merchant":"direct","channel":"miniapp","refund":"yes","sharing":"no"}' \
  --classpath-file /absolute/shop/app/target/wxjava-classpath.txt --verify --review --handoff
```

MCP 的 `plan_integration` 设置 `handoff=true`，读取返回的 `markdown`。遇到未决问题时继续按 JSON 的选项补齐答案。交付清单可汇总增量指标，不能与注入摘要、注入详情一起使用。MCP 获取快照时需单独调用。

启用 `--review` 时，交付清单按场景分别列出已定位测试方法的执行情况。全部跳过、部分跳过、未匹配、冲突和过期的方法均不计为通过。即使目标方法通过，也要检查候选测试类的其他失败。若未指定[本次构建起点](#核对测试执行记录)，清单会标明数据来自历史报告。多个场景可能引用同一方法，请勿跨场景累加。

需要交给部署人员的环境变量对照表时，在上面的命令末尾追加 `--env-checklist`，或在 MCP 中同时设置 `handoff=true` 和 `env_checklist=true`。例如在采用微信支付单账号 Starter 的项目中，直接查看退款场景的清单。

```shell
python3 -B scripts/ai-docs/wxjava.py plan pay-refund --project /absolute/shop/app --handoff --env-checklist
```

| 配置键（节选） | 示例变量 | 使用示例时 |
|---|---|---|
| `wx.pay.private-key-path` | `WX_PAY_PRIVATE_KEY_PATH` | 需提供 |
| `wx.pay.refund-notify-url` | `WX_PAY_REFUND_NOTIFY_URL` | 可省略 |

单账号小程序登录或公众号网页授权与 JSAPI 下单一起接入时，若两个配置示例都有 AppID 占位符，清单会标出需要一致的变量。启动后用当前登录应用的 `WxMaService.getWxMaConfig().getAppid()` 或 `WxMpService.getWxMpConfigStorage().getAppId()` 与 `WxPayService.getConfig().getAppId()` 比较。确认两者非空且一致，只报告核对结果。不要根据变量名不同判断实际值不同。

对照表只取当前方案 `configurationExample` 中的 `${WX_...}` 和 `${WX_...:}`。后者有空默认值。网站扫码登录的配置来自 `steps[].template.configurationExample`，仅在采用该模板时使用。沿用项目已有变量名，单独确认部署系统注入和配置是否生效。多账号请为每个账号分别映射。固定值、项目自定义占位符和未提供配置示例的依赖不生成变量行。清单不会显示变量值。

清单区分项目声明和实际解析版本，列出配置键、场景前提、预检结果、待联调项及上线回退注意事项。执行过审查时还会统计方法级测试报告。补充实际修改文件、执行过的构建和测试、环境及联调结果后再交付。工具没有运行的检查应保留待办状态。

看到“模板待核对”时，先看当前模块的装配方式。多账号项目保留账号映射和服务选择逻辑，原生 SDK 项目复用现有初始化，Solon 项目沿用插件和路由。只有匹配实际 Starter 且指南预检通过的候选模板才会在清单中列出模板专用的业务接口。仍需确认 Spring MVC 环境，分别预检主代码和测试代码。

### 核对已有实现

指定 --project 后，plan 和 plan_integration 会按当前版本的示例，在选中模块的 Java 文件内查找可复用位置。无需导出 classpath。每个步骤的 reuseEvidence 最多列出五个文件，每个文件保留一处，按以下顺序优先展示。

| kind | 匹配依据 | 下一步 |
|---|---|---|
| call | 找到 SDK 类型声明和调用链，参数及局部变量只匹配所在方法，字段可跨方法使用 | 查看调用上下文、参数、身份归属与异常处理 |
| returnType | 方法返回对应 SDK 类型 | 检查是否为已有工厂或 Bean，确认账号选择方式 |
| declaration | 字段、参数或局部变量使用该 SDK 类型 | 检查初始化与注入方式，判断能否复用 |

例如小程序登录步骤可能返回以下记录。

```json
{"file":"src/main/java/shop/Gateway.java","line":42,"kind":"call","type":"cn.binarywang.wx.miniapp.api.WxMaService","method":"getUserService.getSessionInfo"}
```

先读 Gateway.java 第 42 行附近的实现，检查是否能复用登录逻辑。多个支付渠道都可能调用 createOrderV3，需要另查交易类型。证据只含相对路径、行号、匹配类型和方法名，不回传业务源码、变量名或参数值。

如果业务代码把调用拆成两行，例如先声明 `WxMpSubscribeMsgService subscriptions = mp.getSubscribeMsgService()`，再调用 `subscriptions.send(message)`，工具会核对同版 API 索引中无参方法的返回类型和子服务声明的操作。匹配时直接定位到第二行。接入审查和 Mockito 验证也使用同一规则，企业微信的 `WxCpMessageService.send` 不计入公众号订阅通知。

子服务要有明确的 Java 类型，使用完整类名或显式导入。缺少索引、版本不一致或无法确认返回类型时，只按指南原有的调用链查找。若方法参数和字段同名，注意区分 `sender.send(...)` 与 `this.sender.send(...)`。方法内多个代码块的同名变量、`var`、通配符导入和自定义包装类仍需人工跟踪。

匹配依赖显式 import 或全限定类型名。它不解析完整 Java 作用域、重载、通配符导入或间接封装。同名变量可能误匹配，空列表也不能证明项目中没有实现。复用判断与示例编译状态相互独立。

## 接入完整性检查

完成接入后，在源码或解压的文档包根目录执行以下命令。多模块项目用 --build 选择诊断返回的构建文件。已有可信依赖清单时可加 --classpath-file。

```sh
python3 scripts/ai-docs/wxjava.py plan miniapp-login --project /absolute/app --review
```

MCP 启动时指定 --project，调用 plan_integration 并传入 `{"topic":"miniapp-login","answers":{},"review":true}`。该选项与 verify 独立。review 不运行项目代码，verify 只编译指南示例。

逐个查看 steps 中的 review 对象。报告保留 review 状态，不自动判定验收通过。

| 字段 | 如何判断 |
|---|---|
| dependency | resolved 表示在导出清单发现建议依赖，declared 仅发现声明，unconfirmed 需核实装配方式。版本差异另见 notes |
| configuration | 列出单账号 Starter 示例键及首次出现位置。缺少键时核实是否选用该功能、激活的 profile 和外部配置。动态多账号及原生初始化需人工检查 |
| configurationChecks | 按[配置核对项](#核对配置来源与绑定)检查附加模块、数字类型和示例变量映射 |
| starterTest | 在独立的 Maven 示例工程中，单独[核对真实 Starter 启动结果](#核对测试执行记录) |
| calls | 来自复用候选的直接调用。未匹配时继续追踪封装 |
| business | 在适用场景按[微信业务专项审查](#微信业务专项审查)定位调用和回归用例 |
| injectionChecks | 启用限定值比对后，按[注入核对清单](#注入核对清单)优先检查字段与参数不一致、匹配多个候选及证据不足的情况 |
| exceptionMarkers | 同文件中首次出现的 catch、emptyCatch 和 throws 位置。需检查是否属于目标调用及异常传播路径 |
| testCandidates | test 目录中有测试方法调用目标接口的 Java 文件，最多五个。按 [methods](#核对测试方法和业务断言) 定位断言并单独运行测试 |
| unreadableFiles | 无法读取的 Java 或配置文件数量 |
| pending | 结合场景 acceptance 逐项核实。静态线索不能证明异常处理正确或测试覆盖充分 |

### 核对配置来源与绑定

即使 `missingKeys` 为 0，也要核对配置是否在启动模块生效。对照 `review.configurationChecks[]` 的 `key`、`file`、`line` 和 `next` 处理。每个键只列第一个可疑位置，报告不展示配置值。没有发现时省略此列表。

| code | 如何核对 |
|---|---|
| includedOnly | 只在附加模块找到该键。检查启动模块是否导入这份配置、使用外部配置中心或由部署环境注入，避免重复配置 |
| emptySetting | 示例所需的变量对应键已声明，但本地值为空，例如 `wx.miniapp.secret=`。此时 `missingKeys` 不增加。核对生效的 profile 和外部覆盖，使用假凭据运行绑定测试 |
| invalidMpAesKey | [公众号加密回调](scenarios/mp-message.md#安全模式与兼容模式)的 `wx.mp.aes-key` 字面量格式异常。核对后台 EncodingAESKey，勿填入 AppSecret 或 token。占位符和外部配置需在部署时验证 |
| invalidAgentId | 排查企业微信单账号 Starter 的 `wx.cp.agent-id` 中的普通文本和超出绑定类型范围的十进制整数。环境占位符需在启动时验证 |
| checkoutAppIdMismatch | [小程序登录后支付](workflows.md#小程序登录后支付)或[公众号网页授权后支付](workflows.md#公众号网页授权后支付)时，`pay-jsapi` 步骤发现启动模块同一文档内的支付和登录 AppID 字面量不同。按 `file` 中的 `line` 和 `relatedLine` 核对 `wx.pay.app-id` 与 `relatedKey`。不同文件、不同 YAML 文档、重复键和环境变量不作推断。联调前核对两个 Starter 实际绑定的 AppID 和对应用户身份 |
| duplicateTenantAppId | [公众号](scenarios/multi-account.md)或[小程序](scenarios/multi-tenant.md)多账号 Starter 和 Solon 插件中，同一产品、同一配置文档的两个账号使用了相同的 AppID 字面量或简单占位符。对照 `file` 内的 `line` 和 `relatedLine` 核实两处配置，报告使用 `{account}` 隐藏租户键 |
| placeholderMismatch | 当前键使用了同一产品另一键的示例变量，例如 `wx.mp.secret` 引用了 `${WX_MP_TOKEN}`。对照[示例环境变量表](#生成交付清单)和部署配置，检查是否误填。变量名由项目自定，核实后可保留有意的映射 |
| websiteAccountMismatch | 网站 AppID 或密钥引用公众号示例变量或公众号属性。确认部署映射指向网站应用自己的凭据 |
| invalidWebsiteCallback | 网站回调地址使用相对路径、非 HTTPS 协议、缺少主机名或含用户信息、片段。核对固定回调地址与网站应用回调域 |
| sharedCallbackTarget | 同时下单和申请退款时，启动模块同一配置文档的两个通知地址使用相同 HTTP(S) 字面量或同名简单占位符（含空默认值）。按 `pay-refund` 步骤的 `line` 和 `relatedLine` 核对退款与支付地址。模板分别接收 `/wechat/pay/refunds/notify` 和 `/wechat/pay/notify`。共用网关入口时，分别投递两类通知验证分发。不同文档、重复键、非空默认值和请求级覆盖需另行核实 |
| callbackRouteMismatch | 下单或申请退款时，启动模块中的 HTTP(S) 通知地址以另一类通知模板的 POST 路径结尾。按 `file` 和 `line` 核对两个地址是否填反。检查使用所选版本的 Controller 路径，忽略查询串和末尾斜杠。自定义网关改写、环境变量和请求内覆盖的地址需另验实际转发 |
| callbackPlaceholderMismatch | 支付与退款的通知地址使用了对方的示例变量。检查下单的 `wx.pay.notify-url` 和申请退款的 `wx.pay.refund-notify-url`。自定义变量名可以保留，后者按[实际退款配置](configuration.md#pay)选填 |

配置正确时也要核对请求上的 `setNotifyUrl`。普通商户 V3 下单和申请退款在请求地址为空时才使用 SDK 配置。下单使用 `getNotifyUrl()`，退款使用 `getRefundNotifyUrl()`。如果请求取了另一类地址，`review.business.sites[].callbackSourceMismatch` 的 `getterLine` 标出取值行，`line` 标出赋值行。用 Mock 捕获 `createOrderV3` 的第二个参数或 `refundV3` 的请求，分别核对支付和退款入口。

审查跟踪同一方法内传给 SDK 的简单请求变量。支持直接从同一服务的无参 `getConfig()` 取值，也支持先用 `WxPayConfig config = pay.getConfig()` 保存配置，再经局部变量传递地址。后一种写法会用 `configLine` 标出最初取得配置的位置。配置或地址变量被重新赋值后，按新来源检查。指定商户的 `getConfig(mchId)` 和 `getConfig(mchId, appId)` 不作默认账号推断。下单需能识别交易类型。自定义构造器、跨方法赋值和分支实际执行情况需另验。每个步骤的 `gaps.callbackSource` 统计已列出的可疑调用，旧快照缺少该指标时需重新生成。

[网站扫码登录模板](scenarios/website-login.md#website)仅核对启动模块中与 `buildQrConnectUrl` 同文件、由 `@Value` 直接引用的模板键。未找到的键计入 `missingKeys`，请核对外部配置。自定义绑定、含占位符的回调地址和生效后的 URI 仍需启动验证。

空值检查覆盖 properties 空值、YAML 空白字符串、空节点和未加引号的 `null` 或 `~`。多行内容和 `${NAME:}` 等占位符需要在运行时核实。可选的退款通知地址允许留空。

企业微信项目提供启动模块的 `--classpath-file` 后，查看 `dependencies[].agentIdType`。工具从实际单账号 Starter 的配置元数据读取 `Integer` 或 `Long`。例如同一应用 ID `2147483648` 超出 4.8.0 的 `Integer` 范围，但可绑定为 4.8.7.B 的 `Long`。缺少依赖、类型不明或存在冲突时省略该字段，数值只检查是否超出 `Long` 范围。请另行确认应用 ID 有效且与当前企业匹配。

变量名与指南的比对只检查单账号 Starter 的简单占位符。支付复用小程序或公众号 AppID 等跨产品映射、自定义变量和嵌套占位符需另行核对。

多账号 AppID 查重限定在启动模块的同一文件、同一配置文档中，支持简单字面量和 `${NAME}`。工具不会读取环境变量值。不同变量指向同一 AppID、带默认值的占位符、跨文件覆盖和动态绑定需在启动时核实。

`scope` 为 `project` 表示在启动模块发现候选，`profile` 表示它可能只在特定环境生效，`included` 表示仅见于附加模块。工具不执行 Spring 配置解析，无法判断运行时覆盖顺序。修正后重跑启动测试、更新依赖清单并在相同范围复查。`gaps.configurationChecks` 记录待核对项数，缺少新指标的旧快照需要用同版工具重建。

### 微信业务专项审查

例如，核查商城支付通知是否会重复入账。先选定业务模块，使用以下命令或向 plan_integration 传入 `{"topic":"pay-notify","answers":{},"review":true}`。

```sh
python3 scripts/ai-docs/wxjava.py plan pay-notify --project /absolute/app --review
```

查看 `steps[].review.business`。多步骤方案按场景分别审查。当前 42 个场景均有专项检查，旧版或自定义指南缺少规则时依照通用检查和场景验收项复核。

| 场景 ID | 核查重点 |
|---|---|
| pay-notify | 原始通知与请求头、交易归属、整数分金额与币种、通知和查单的入账幂等 |
| pay-jsapi、pay-app、pay-native、pay-h5 | 本地订单金额、渠道、回调地址，JSAPI 还需核实付款人绑定 |
| pay-order-query | 订单读权限、应用与商户、订单号、已知交易号、原单总额及只读状态 |
| pay-refund | 原订单总额、可退余额、退款单号复用和成功状态 |
| pay-refund-query | 操作人权限、退款单归属、交易号、金额及只读状态 |
| pay-refund-notify | 退款通知验签、事件类型与状态对应、金额核对、持久化和去重 |
| miniapp-login、miniapp-phone | 应用与用户绑定、登录与手机号授权的区别 |
| mp-oauth、website-login、cp-oauth | state 消费、应用或企业内的账号归属。网站和公众号共用兑换方法，须核对实际服务实例和授权入口 |
| multi-account、multi-tenant | 账号选择失败、线程复用和异常清理 |
| miniapp-code、miniapp-logistics | 小程序码的环境与页面隔离、物流订单归属与多包裹运单 |
| miniapp-content、miniapp-subscribe | 内容审核结果、用户订阅授权、模板字段和事件去重 |
| mp-message | 明文验签和收发方、安全模式的解密与加密回复、缺少密钥时拒绝处理 |
| mp-js-sdk | 页面域名与签名 URL |
| mp-menu、mp-tags、mp-template、mp-subscribe | 菜单发布审批、标签分批失败、订阅授权与消息送达状态 |
| cp-directory、cp-customers | 企业可见范围、部门增量同步和多成员客户关系 |
| cp-message、cp-robot | 应用可见成员、无效收件人和机器人目标群 |
| open-authorize、open-miniapp、open-mp | 租户授权绑定、授权方服务选择及撤权后缓存失效 |
| pay-bill、pay-transfer | 账单原始文件校验、转账审批、超时查单和终态记账 |
| store-product、store-order | 店铺权限、草稿与线上快照、订单状态更新顺序 |
| store-delivery、store-after-sale | 分包发货数量、售后单归属和重复事件 |
| http-proxy、shared-redis | 代理配置来源与端口、跨节点令牌共享及应用隔离 |

1. 按 anchor 找到 SDK 方法。sites 按相对路径及行号最多列出五处调用，truncated 表示还有其他位置。没有匹配时检查业务封装、实际依赖和调用方式。
2. 逐项读取 checks 的 verify 和 regression。signals 是建议查找的标记。每处调用的 observed 给出同一方法体内匹配到的标记及其首次出现行号。支付渠道按每次 `createOrderV3` 的首参区分。工具能识别 `TradeTypeEnum.NATIVE` 和从 SDK 枚举静态导入的 `NATIVE`，也会检查 Mockito 的 `eq(NATIVE)`。遇到动态参数或同名变量时，需人工核对参数来源。
3. 以 notify_amount 为例，即使看到 getTotal 和 getCurrency，也要确认数值确实与本地订单比较，并验证不一致时没有写入。对 notify_once，沿调用链查看条件更新、唯一约束和事务提交，模拟通知与查单同时到达，确认只入账一次。

审查[公众号多账号](scenarios/multi-account.md)时，多账号组件的 `services.getWxMpService(account)` 返回 `null` 或原生 SDK 的 `mp.switchover(account)` 返回 `false` 时，应停止处理。单独成句且丢弃返回值的调用会标记 `switchResultIgnored`。交付清单和快照按已列出的调用统计忽略返回值（`gaps.mpSwitchIgnored`）和未在对应的普通 `try/finally` 中发现 `WxMpConfigStorageHolder.remove()`（`gaps.mpCleanup`）的次数。赋值、返回或条件表达式仍需核对失败分支，封装清理和嵌套恢复需人工确认。旧版多账号快照请用同版工具重建。

审查[多租户登录](scenarios/multi-tenant.md)时，Spring Boot 和 Solon 多账号组件以 `getWxMaService` 定位服务选择。原生 SDK 以 `getSessionInfo` 定位登录调用，另查 `serviceMapLookup`。普通登录也可能命中该调用，需核对租户来源与未知租户处理。

交付清单和验收快照分别统计原生登录缺少直接映射线索的调用数（`gaps.tenantLookup`）和多租户调用缺少对应清理线索的调用数（`gaps.tenantCleanup`）。只统计 `business.sites` 列出的调用。多租户场景的 `cleanupInFinally` 要求调用位于普通 `try` 块中，且对应 `finally` 中出现 `WxMaConfigHolder.remove()`。外层过滤器、带资源的 try 或封装方法需要人工核对，仍要验证异常和嵌套路径。旧版多租户快照缺少这些指标时，请用同版工具重建基线。

审查[公众号](scenarios/mp-oauth.md)、[网站扫码](scenarios/website-login.md)或[企业微信](scenarios/cp-oauth.md)网页登录，以及[第三方平台授权](scenarios/open-authorize.md)时，分两处核对。

1. `business.authorization` 列出授权入口的方法名和最多 5 处生产代码位置。第三方平台使用 `getPreAuthUrl`，网站使用 `buildQrConnectUrl`，公众号和企业微信各自的授权服务使用 `buildAuthorizationUrl`。找不到对应调用时，交付清单提示复核，快照的 `gaps.missingAuthorizationUrl` 为 1。若由网关或其他模块生成地址，沿实际调用链核对。
2. `business.sites` 列出授权码兑换调用。核实它与入口使用相同的应用、回调地址和状态存储。即使项目同时命中两种方法，也需确认两处属于同一业务流程。入口和兑换各自的 `truncated` 表示还有其他位置未列出。

`observed.state` 可能只命中了判空代码。逐处查看 `business.sites[].oauthState`，对照授权码兑换行 `line` 和消费调用行 `oauthStateLine`。

| oauthState | 如何复核 |
|---|---|
| before | 消费调用写在兑换前。检查所有执行分支是否都要求消费成功，失败时是否立即返回 |
| after | 只在兑换后看到消费调用。检查是否已提前请求微信，用过期和重复回调验证请求次数为零 |
| unknown | 同一方法中未识别到直接消费。沿调用链检查拦截器、业务封装和会话存储 |

工具按源码顺序定位同一方法内首次直接传入 `state` 的 `consumeState`、`states.consume`、`approvals.consume` 或 `sessions.consume` 调用，只识别不含嵌套调用的简单参数。实际会话归属、有效期和原子性仍需验证。

兑换前单独成句的消费调用（如 `states.consume(appId, browser, state);`）标记为 `oauthStateStandalone: true`。布尔接口应在返回 false 时立即停止兑换。若接口以异常表示失败，核实异常会中断回调。赋值给局部变量时仍需人工确认后续判断。交付清单和增量验收的 `gaps.oauthState` 统计已列出的 `after`、`unknown` 以及上述单独成句的 `before`。含 `open-authorize`、`mp-oauth`、`website-login` 或 `cp-oauth` 的旧快照缺少上述指标时，用同版工具重建基线。

审查[公众号订阅通知](scenarios/mp-subscribe.md)、[公众号模板消息](scenarios/mp-template.md)和[小程序订阅消息](scenarios/miniapp-subscribe.md)时，对照每处发送的 `line`、`notificationClaim` 和可选的 `notificationClaimLine`。即使 `observed.conditionalWrite` 有值，条件写入也可能发生在发送之后。

| notificationClaim | 如何复核 |
|---|---|
| before | 发送前看到领取调用。确认占用的是当前事件，领取失败会停止发送，且领取事务在请求微信前已提交 |
| after | 只在本次发送之后看到领取调用。检查是否先发后占，或领取的是下一条事件 |
| unknown | 未识别到对应领取。沿调用链检查其他命名、上游队列和存储层，复核并发去重 |

工具按同一方法内的源码顺序匹配 `claimIfPending(...)`、`outbox.claim(...)` 和 `queue.reserve(...)` 的简单参数。连续发送时只使用上次已识别的通知发送之后、当前发送之前最近的一次领取作为前置证据。工具无法证明分支执行顺序、授权有效性或事务原子性。用同一事件重复提交和发送后写库失败的用例检查实际调用次数。

交付清单和增量验收的 `gaps.notificationClaim` 统计已列出的 `after` 和 `unknown`。包含这三个场景的旧快照缺少该指标时，使用同版工具重建基线。

对公众号模板消息和公众号订阅通知，再查看 `business.sites[].messageIdUse`。小程序订阅消息不参与此项检查。

| messageIdUse | 代码形态 | 如何复核 |
|---|---|---|
| standalone | 单独执行发送语句 | 先核对 SDK 签名。如果返回消息 ID，按字符串原样保存并关联业务事件，避免丢失前导零。不要据此判定送达 |
| assigned | 直接赋给变量或字段 | 追踪非空校验和写回失败路径，验证消息 ID 与对应事件一起保存 |
| returned | 直接返回给调用方 | 沿调用链检查调用方是否保存了结果 |
| unknown | 传给其他函数、链式处理、表达式复杂或超过扫描范围 | 打开对应源码行人工核实，不能据此判断消息 ID 是否已保存 |

普通情况下，交付清单和增量验收的 `gaps.messageIdUse` 统计已列出的单独发送语句。若实际 JAR 确认[旧版公众号订阅通知](#旧版公众号订阅通知)的 `send` 返回 `void`，`compatibility.subscriptionSendReturn` 为 `void`，此时只统计无法编译的直接赋值或直接返回。未提供有效 classpath 时请先核对签名。此项检查只识别语句写法，不能证明结果已落库。旧快照缺少该指标时请重建基线。

审查[小程序手机号绑定](scenarios/miniapp-phone.md)时，即使同一方法出现 `openId`，也要逐处看 `business.sites[].phoneOpenId`。例如先查出绑定，再调用 `getPhoneNumber(code)` 仍会标为 `omitted`。

| phoneOpenId | 处理方式 |
|---|---|
| omitted、null | 省略第二个参数或直接传入 `null`。核对 SDK 版本，使用能传递当前绑定 OpenID 的实现 |
| unknown | 字面量被遮蔽、表达式复杂或参数超过扫描范围，回到对应行检查 |
| argument | 看到第二个参数表达式，仍要确认它非空、来自当前应用的登录绑定，且实际请求携带 `openid` |

`omitted`、`null` 和 `unknown` 会计入交付清单和增量验收的 `gaps.phoneOpenId`。只统计已列出的调用，遇到截断需继续检查。含 `miniapp-phone` 的旧快照缺少该项时，用同版工具重建基线。

| 组合标记 | 代码线索 | 仍需核对 |
|---|---|---|
| totalComparison | getTotal 附近出现比较运算或 equals 等调用 | 比较的是本地订单金额还是其他数值，是否使用正确的数值比较 |
| conditionalWrite | 出现 putIfAbsent 等常见方法名 | 数据库事务、唯一约束和失败重试 |
| identityPair | AppID 和 OpenID 按此顺序相邻传递 | 两者来源、持久化键和唯一约束 |
| serviceMapLookup | 同一方法中局部 `WxMaService` 直接取自声明为 `Map<String, WxMaService>` 的映射，再用该服务登录 | 租户键是否可信、未知租户是否被拒绝。字段、工厂或跨方法选取服务时需手动追踪 |
| cleanupInFinally | 对应的配置持有类在 finally 块内调用 remove | 该块是否覆盖目标调用及嵌套恢复路径 |

工具扫描 Java 文本，忽略注释和字符串，不跟踪跨方法数据流、对象归属或事务。未发现标记时，先查看[跨方法调用路径](#跨方法调用路径)，再查找其他层的实现。测试类报告不能证明某一条回归用例已运行。

### 跨方法调用路径

对上述场景，使用同一条 `plan --review` 命令或 `plan_integration` 的 `review=true`。在 `steps[].review.business.traces.paths` 中，工具从每个已定位的 SDK 调用方法向上查调用方（caller），向下查辅助方法（callee），每个方向最多两层。只列出包含该场景标记的方法。

例如，支付通知入口调用订单服务，订单服务再调用入账方法。下面是一条示意记录。

```json
{
  "siteIndex": 0,
  "direction": "callee",
  "calls": [
    {"file": "Entry.java", "line": 11},
    {"file": "Book.java", "line": 3}
  ],
  "file": "Book.java",
  "line": 4,
  "observed": {"getTransactionId": 5, "conditionalWrite": 6}
}
```

1. 用从 0 开始的 siteIndex 找到 business.sites 中的 SDK 调用。直接方法的 observed 和关联方法的 observed 分开记录。
2. 按 calls 的实际调用顺序逐个打开文件。外层 file 和 line 是命中标记的方法声明，observed 指向该方法体中的行号。示例中应从 Entry.java 第 11 行追踪到 Book.java 第 3 行，再看第 4 行声明的方法。
3. 对照实际参数、返回值和事务边界，确认第 5 行的交易号是否参与了第 6 行的条件写入，并补充重复通知与查单并发到达的回归测试。路径仅说明存在候选调用关系，不能证明某次请求经过了这些方法。

范围限于所选模块的 Java 业务文件。支持同类直接调用、this 调用和能按声明类型定位的跨类调用。同名重载、重复类型和单文件多类型不做推断。接口类型的调用可继续[核对实现候选](#核对接口实现候选)。通配符导入、反射、复杂嵌套及异步任务需要手工跟踪。同一方向通常只保留一条到达目标方法的路径。不同注入点调用同一方法时会分别保留这些调用。

每次检查总共最多索引 4,194,304 个清理后的源码字符和 25,000 个调用候选，每个起点每个方向最多访问 64 个方法，每个场景最多返回 5 条路径。traces.truncated 表示触及容量或结果上限。即使未截断，空列表也不能证明没有关联实现。输出只包含位置、方向和预定义标记，不回传业务代码和参数值。

### 定位 Spring 注入点

例如，项目给两个商户各注册了一个 `WxPayService`，需要核对支付通知实际使用哪个商户的服务。运行上面的 `plan pay-notify --project /absolute/app --review`，或在 MCP 的 `plan_integration` 启用 `review=true`。先看 `business.sites[]` 中的 `sdk` 和 `injection`。下面摘取一处调用的部分字段。

```json
{
  "file": "src/main/java/shop/Notify.java",
  "line": 16,
  "sdk": "com.github.binarywang.wxpay.service.WxPayService",
  "injection": {
    "kind": "constructor",
    "line": 12,
    "parameterLine": 12,
    "parameterAnnotations": {"Qualifier": 12},
    "assignmentLine": 13
  },
  "factoryCount": 2
}
```

1. 从 Notify.java 第 16 行的 SDK 调用回查第 13 行的字段赋值，再查看第 12 行的构造器参数及限定注解。注入记录的行号都属于当前调用文件。
2. 对照同一条记录的 `factories`，打开两个[工厂方法](#核对-spring-工厂方法)，检查限定条件、配置来源及对应的商户。候选按类型匹配。可[在本地比较限定值](#比较限定值和候选工厂)，再补充两个商户的隔离测试，验证通知不能串用服务。
3. 继续检查业务服务时，查看 `traces.paths[].calls[]` 和 `traces.unresolved[].calls[]` 中的 `injection`。分别核对各个注入点，即使它们调用相同的实现方法。

| kind | 核对位置 |
|---|---|
| field | line 指向字段声明，annotations 给出 Autowired、Resource、Inject 等注解的行号 |
| constructor | line 指向构造器，parameterLine 指向参数。也会检查已识别 Spring 组件的单一显式构造器 |
| lombokConstructor | line 指向字段声明，annotations 指向[生成构造器的 Lombok 注解](#核对-lombok-构造器)，fieldAnnotations 只记录字段注解 |
| method | 检查带注入注解的方法或 Bean 工厂方法的参数。若经 `this.字段 = 参数` 赋值，assignmentLine 指向该语句 |

仅记录可识别的单一注入来源，注解需要显式导入或使用全限定名。不会输出字段名、参数名或注解值。遇到多个赋值来源、复杂泛型或间接赋值时可能没有记录。没有匹配的工厂方法时，继续检查 Starter 自动配置和其他模块。

### 核对 Lombok 构造器

使用 `plan --review` 或 MCP 的 `review=true` 检查用 Lombok 简化构造器的 Spring 组件。若退款入口通过字段调用 `WxPayService`，可从 `business.sites[].injection` 读取下面的字段。业务服务调用路径的 `calls[].injection` 采用相同格式。

```json
{
  "kind": "lombokConstructor",
  "line": 14,
  "annotations": {"RequiredArgsConstructor": 11},
  "fieldAnnotations": {"Qualifier": 13},
  "configFiles": ["lombok.config"]
}
```

1. 读第 11 行的 Lombok 注解和第 14 行的字段声明。`@RequiredArgsConstructor` 追踪未初始化的 `final` 或 `@lombok.NonNull` 字段。`@AllArgsConstructor` 也追踪普通可变字段。两者都跳过静态字段和已初始化的 `final` 字段。
2. 第 13 行的 `@Qualifier` 只说明字段带有限定注解。先[核对编译后的参数注解](#核对编译后的参数注解)，再对照同类型的工厂方法核实商户。若限定条件没有传递到参数，可改用显式构造器并直接标注参数。用两个商户验证退款服务的选择。
3. `configFiles` 按由近到远列出所选模块内源码目录及其祖先目录中的 `lombok.config`，最多五个，超限时 `traces.truncated` 为 true。工具只记录路径，不读取配置值、跟随导入或判断继承是否生效。还需核对模块外的父级配置和 `config.stopBubbling`。

工具不会运行注解处理器。仅在识别出 Spring 组件、未发现显式构造器且上述构造器注解唯一时提示生成候选。遇到 `@NoArgsConstructor` 并存、仅有 `@Data`、组合注解等情况，请检查实际编译结果。字段注解不会填入 `parameterAnnotations`。

### 核对编译后的参数注解

当 `lombokConstructor` 的字段带有 Spring `@Qualifier` 或 `javax.inject.Named`、`jakarta.inject.Named` 时，查看 `injection.compiled`。例如支付模块的构造器有两个参数，第二个参数是退款服务，检查结果可能如下。

```json
{
  "file": "payments/target/classes/shop/Entry.class",
  "status": "present",
  "parameterIndex": 1,
  "annotations": ["Qualifier"]
}
```

`parameterIndex` 从 0 开始。`annotations` 只列出字段和参数共有的、运行时可见的限定注解类型。默认跳过注解值，不输出字段名或参数名。即使类型相同，也需核实限定值、实际装配和商户隔离。

| status | 如何处理 |
|---|---|
| present | 参数上找到了对应的限定注解类型，继续核实实际注入的服务 |
| missing | 参数缺少至少一种字段上的限定注解，检查 lombok.copyableAnnotations、编译配置或显式构造器 |
| ambiguous | 存在多个构造器、同类型参数无法按名称区分或源码位置不唯一，手工核对生成的构造器 |
| stale | 编译产物早于源码、模块构建文件或关联的 lombok.config，请重新编译后再检查 |
| notFound | 标准位置没有对应的编译产物，确认模块和输出目录 |
| mismatch | 编译类、字段、限定注解或参数与源码无法对应，核实构建版本 |
| unreadable | 文件无法解析、受大小限制或路径含符号链接，无法据此判断注解是否存在 |

工具只读所选模块的 Maven `target/classes` 或 Gradle `build/classes/java/main`，按包名及类名定位文件。只匹配单个构造器中的对应参数。多个参数类型相同时，需有可唯一匹配字段名的 `MethodParameters` 元数据，例如使用 `-parameters` 编译。不会按字段顺序猜测。单个文件上限 1 MiB，每次方案最多读取 8 MiB。检查不加载业务类、不执行构建脚本。时间戳只能提示可能过期，无法确认线上运行版本。

### 跨场景注入摘要

同时审查小程序登录、下单、回调和退款时，可先取一份按优先级排列的清单，省去各步骤的 Java 示例、配置样例和完整调用路径。在业务模块已编译后运行以下命令。

```sh
python3 scripts/ai-docs/wxjava.py plan payment \
  --answers '{"merchant":"direct","channel":"miniapp","refund":"yes","sharing":"no"}' \
  --project /absolute/app --build payments/pom.xml \
  --review --compare-qualifiers --injection-summary
```

MCP 的 `plan_integration` 使用以下参数。摘要要求显式开启审查和限定值比对。向导缺少答案或需要选择模块时，先回答返回的 `question`。

```json
{
  "topic": "payment",
  "answers": {"merchant": "direct", "channel": "miniapp", "refund": "yes", "sharing": "no"},
  "build": "payments/pom.xml",
  "review": true,
  "compare_qualifiers": true,
  "injection_summary": true
}
```

1. 读顶层 `injectionChecks`，按[核对优先级](#注入核对清单)处理。同一优先级保留场景顺序，同一注入点跨场景分别列出。每项的 `scenario` 标明业务场景。工厂和实现各有自己的 `candidates`，可直接用 `nameMatches`、`qualifierMatches`、`unknownIndexes` 中的序号查该项的候选源码文件和行号。
2. 核对 `coverage`。每个场景的 `status` 分为已列出核对项（`listed`）、找到调用但没有可比对的注入点（`noChecks`）、未定位到调用（`noSites`）和暂无专项规则（`unsupported`）。`preflight` 保留示例预检结果。遇到 `truncated=true` 或顶层 `unreadableFiles` 非零时补查遗漏，空清单不能证明账号隔离正确。
3. 只想核对一个注入点时，用该项的 `detailRef` [回查单个注入点](#回查单个注入点)。需要完整调用路径或测试报告时，保持代码、编译产物和其他参数不变，去掉摘要选项后重跑。摘要的 `at` 从**完整方案根节点**开始，例如 `/steps/3/review/business/traces/unresolved/0/calls/0/injection`。完整方案各步骤内的 `at` 仍相对于该步骤的 `review`。

### 回查单个注入点

沿用上面的支付向导参数，把 `--injection-summary` 换成 `--injection-detail`，将选中项的 `detailRef` 赋给 `DETAIL_REF`。例如要排查退款路径中名称和限定注解指向不同实现的情况，选取 `scenario=pay-refund`、`reason=splitMatches` 的条目。

```sh
python3 scripts/ai-docs/wxjava.py plan payment \
  --answers '{"merchant":"direct","channel":"miniapp","refund":"yes","sharing":"no"}' \
  --project /absolute/app --build payments/pom.xml \
  --review --compare-qualifiers --injection-detail "$DETAIL_REF"
```

使用 MCP 时，保留 `plan_integration` 的其他参数，移除 `injection_summary`，把选中的 `detailRef` 字符串传给 `injection_detail`。同一场景同一注入点的工厂和实现共用一个引用，只需查询一次。

读返回的 `injectionDetail`，按下列顺序定位。

1. `file` 和 `line` 指向注入声明，`anchor` 和 `site` 指向 SDK 方法与调用位置。经过其他方法时，`call` 标出使用该注入对象的调用位置。
2. 查看 `injection.compiled` 的编译产物状态和比对结果。按 `checks[].group` 分别核对 `context.factories`、已定位的 `context.implementation` 或未确定的 `context.candidates`。若有 `context.reason`，用它判断为什么未能定位唯一实现。
3. 按 `checks[].next` 验证实际装配和账号隔离。`coverage` 只列出该场景，仍要留意截断和未读文件。

每次回查都会重新扫描。引用由主题、构建文件相对路径和该注入点的脱敏证据生成。位置、候选或比对结果变化导致引用失效时，重新获取摘要。引用不含限定值原文，也不能用来证明源码或账号未变化。

### 注入核对清单

核对多个账号时，在 [CLI 或 MCP 中启用限定值比对](#比较限定值和候选工厂)。先读每个场景的 `steps[].review.injectionChecks`。工具按下表顺序排列核对项。默认关闭比对，未识别到可检查的注入点时也会省略清单。

| reason | 如何核对 |
|---|---|
| valueMismatch | Lombok 字段和生成参数的限定值不同，检查实际构造器及编译版本 |
| missingAnnotation | 生成的参数缺少字段上的限定注解，检查复制配置 |
| splitMatches | 名称和限定注解各有匹配，两组序号没有交集，分别核实注册条件 |
| multipleMatches | 其他有多个候选匹配的情况，检查优先级及账号隔离 |
| incomplete | 编译产物、扫描范围或候选列表不完整，或存在无法静态比较的值 |
| noMatch | 当前组已比较的值均未匹配，继续核对其他别名与外部注册 |
| noCandidates | 注入点有可比对的值，但当前调用没有列出候选，检查自动配置和其他模块 |
| singleMatch | 当前组只有一个候选匹配，仍需验证运行时注入结果 |

例如，[两个订单服务实现](#比较接口实现的限定值)对应的核对项如下。

```json
{
  "at": "/business/traces/unresolved/0/calls/0/injection",
  "file": "payments/src/main/java/shop/Entry.java",
  "line": 8,
  "group": "implementations",
  "reason": "splitMatches",
  "nameMatches": [0],
  "qualifierMatches": [1],
  "unknownIndexes": [],
  "omitted": 0,
  "next": "分别核对名称和限定注解指向的候选，检查注册条件和实际注入对象"
}
```

1. 打开 Entry.java 第 8 行。以当前步骤的 `review` 为根，沿 JSON Pointer `at` 找到 `injection`。同一个注入点被多次调用时，清单只保留首次出现的位置，完整调用记录仍在 `business` 中。
2. 按 `group` 分组核对。`implementations` 用 `candidateIndex` 查实现，`factories` 用 `factoryIndex` 查工厂，两个组的序号独立且从 0 开始。`injection` 表示先核对注入点本身，此时没有候选序号。
3. 本例名称匹配候选 0，限定注解匹配候选 1。按 `next` 分别核实，不能据此选择一个商户。同一候选同时匹配两项只计一次。
4. `unknownIndexes` 列出无法比对或部分值未知的候选，`omitted` 是因列表上限未展示的数量。`scanIncomplete=true` 表示索引受限或有文件未读取。已有多项匹配时仍显示 `splitMatches` 或 `multipleMatches`，也要补查缺失的证据。

### 比较限定值和候选工厂

例如两个商户各有一个 `WxPayService`。要核对退款服务的注入点与候选工厂，在业务模块已经编译后运行以下命令。

```shell
python3 scripts/ai-docs/wxjava.py plan pay-refund --project /absolute/app --build payments/pom.xml --review --compare-qualifiers
```

也可在 MCP 的 `plan_integration` 传入 `{"topic":"pay-refund","answers":{},"build":"payments/pom.xml","review":true,"compare_qualifiers":true}`。两种方式都只在本地比较现有编译产物，不返回限定值、Bean 名、别名或工厂方法名。默认关闭，需配合接入检查使用。

先看 `injection.kind`。对于[手写注入点](#核对手写注入点)，查看 `compiled.valueStatus`。对于 Lombok 生成的构造器，只有 `injection.compiled.status` 为 `present` 时才会给出 `valueComparison`，表示同一编译类中字段和对应构造器参数的限定值是否相同。若业务调用经过接口，还可[比较实现类的组件名和限定注解](#比较接口实现的限定值)。

| valueComparison | 下一步 |
|---|---|
| same | 查看 `factoryComparisons`，逐个核对当前注入点的候选工厂 |
| different | 核对生成代码、实际构造器及所用模块版本，确认参数为何使用了不同的限定值 |
| unknown | 缺少显式非空字符串、出现占位符或表达式、存在多个限定注解时，需手动核对 |

发现候选工厂且手写注入点有可比较的固定值，或 Lombok 字段和参数限定值相同时，可查看 `factoryComparisons`。下面是其中的一条记录。

```json
{
  "factoryIndex": 0,
  "file": "payments/target/classes/shop/Config.class",
  "status": "compared",
  "beanName": "same",
  "qualifier": "same"
}
```

1. 用从 0 开始的 `factoryIndex` 找到当前调用的 `factories`。示例中应打开第一个工厂方法的源码。若注入点在 `traces.unresolved[].calls` 最后一步，使用该条未解析记录上的 `factories`。
2. `qualifier` 比较方法上同类型限定注解的值，缺少对应注解时省略。`beanName` 比较显式 `@Bean` 名称及别名。名称和别名都是固定字符串时，任一相同即记为 `same`，全部不同时记为 `different`。含有占位符、表达式或空值时记为 `unknown`。未指定名称时用 `methodName` 比较方法名。
3. `compared` 表示已定位编译后的工厂方法。重载或同一行存在多个工厂时返回 `ambiguous`，其余不可用状态见[编译产物检查](#核对编译后的参数注解)。工厂编译类更新后，也要重新核实已有测试报告的时效。
4. 工具保留全部已列出的候选，不执行工厂或解析配置表达式。即使只有一项相同，也需核实注册条件、实际生效的 Bean 和商户隔离。名称与限定注解给出不同线索时，优先检查该工厂和调用点。

### 核对手写注入点

使用上面的 `--review --compare-qualifiers` 或 MCP 的 `review=true` 和 `compare_qualifiers=true`。只传 `review` 时，手写注入点沿用源码定位结果，不读取相应编译类做比对。

| injection.kind | 从编译类核对的位置 |
|---|---|
| field | 检查注入字段的 `@Qualifier`、`@Named` 或 `@Resource(name = ...)`。Resource 只比较 Bean 名称、别名或默认方法名 |
| constructor | 检查手写构造器参数上的 `@Qualifier` 或 `@Named`。遇到 `this.service = selected` 时按参数 selected 查找 |
| method | 检查带注入注解的方法或 `@Bean` 方法的参数，支持直接使用参数和赋值给字段后再调用 |

例如退款入口给两个同类型参数标注了不同的 `@Qualifier`，实际调用来自第二个参数。下面是该调用的 `injection.compiled`。

```json
{
  "file": "payments/target/classes/shop/Entry.class",
  "status": "present",
  "parameterIndex": 1,
  "annotations": ["Qualifier"],
  "valueStatus": "literal",
  "factoryComparisons": [
    {"factoryIndex": 0, "file": "payments/target/classes/shop/Config.class", "status": "compared", "beanName": "same", "qualifier": "different"},
    {"factoryIndex": 1, "file": "payments/target/classes/shop/Config.class", "status": "compared", "beanName": "different", "qualifier": "same"}
  ]
}
```

`literal` 表示注入点有一个可比较的固定字符串。例中第一个工厂的名称或别名与它相同，第二个工厂的限定注解与它相同。应检查两处工厂的注册条件及返回对象，再用两个商户验证实际装配。工具不从中选定一个商户。

`unknown` 表示缺少固定值、存在多个限定注解、使用动态表达式或涉及外部资源查找。工具不会用字段名代替缺失的 Resource 名称。参数类型重复时需用 `-parameters` 保留参数名。多个构造器、方法重载或源码位置不唯一时返回 `ambiguous`。编译产物过期或无法对应时，按[编译产物检查](#核对编译后的参数注解)处理，不推断限定值。

### 核对接口实现候选

当支付入口持有一个接口类型的订单服务时，继续使用 `plan pay-notify --project /absolute/app --review` 或 MCP 的 `review=true`。针对所选模块内可定位的接口，工具按包名和显式 import 查找直接声明 implements 的非抽象类。上游和下游都可追踪。仅当索引内有一个明确候选、接口方法和实现方法均无同名歧义时，工具才尝试沿接口继续查找业务标记。

例如在 `business.traces.paths[].calls` 中看到下面的一步。

```json
{
  "file": "Entry.java",
  "line": 9,
  "interface": {"file": "Book.java", "line": 2},
  "implementation": {"file": "BookImpl.java", "line": 5}
}
```

先读 Entry.java 第 9 行及注入点，再核对接口声明和实现方法。实现候选仍需结合构造器、Bean 定义、@Qualifier、@Primary 和生效的 profile 判断。工具不启动 Spring，不输出注解值，也不会根据类名后缀选择实现。

下游遇到已识别的接口方法但无法确定目标时，查看 `business.traces.unresolved`。按 siteIndex 和 calls 找到调用位置，再根据 reason 核实。

| reason | 建议操作 |
|---|---|
| multipleImplementations | 根据 candidates 中的类声明位置[比较接口实现的限定值](#比较接口实现的限定值)，检查实际装配，不能合并多个实现的业务线索 |
| factoryMethod | 查看[返回接口的 Spring 工厂方法](#核对-spring-工厂方法)，核实最终返回的对象 |
| noImplementation | 查找其他模块、外部依赖、代理或工厂方法 |
| unresolvedMethod | 检查实现方法是否重载、继承或缺少可定位的方法体 |
| incompleteIndex | 已触及索引容量限制，缩小模块范围并核对遗漏文件 |

每个场景最多列出五处未解析调用，每处最多列出五个实现类，candidateCount 表示已索引的候选总数。列表截断时 traces.truncated 为 true。工具只追踪可静态识别的直接声明，接口继承、默认方法、复杂泛型和动态代理等情况可能没有记录。空列表不能证明依赖已正确注入。

### 比较接口实现的限定值

退款入口通过同一个接口调用两个商户各自的订单服务时，可以用 [`--review --compare-qualifiers`](#比较限定值和候选工厂) 或 MCP 的 `review=true` 和 `compare_qualifiers=true` 逐个核对实现类。比对默认关闭，只读所选模块已有的编译产物。

在当前调用的 `injection.compiled` 中，手写注入点的 `valueStatus` 为 `literal` 或 Lombok 的 `valueComparison` 为 `same` 时，按下表查找 `implementationComparisons`。

| 调用位置 | 如何对应源码 |
|---|---|
| `traces.unresolved[]` | 看最后一步 `calls` 的注入点。用从 0 开始的 `candidateIndex` 查同一条未解析记录的 `candidates` |
| `traces.paths[].calls[]` | 看包含 `implementation` 的那一步。序号 0 对应该实现，按其文件和行号核对方法 |

例如，两个候选实现的 `implementationComparisons` 如下。

```json
[
  {"candidateIndex": 0, "file": "payments/target/classes/shop/Ledger0.class", "status": "compared", "componentName": "same", "qualifier": "different"},
  {"candidateIndex": 1, "file": "payments/target/classes/shop/Ledger1.class", "status": "compared", "componentName": "different", "qualifier": "same"}
]
```

第一个实现的组件名与注入点的限定值相同，第二个实现的类级限定注解与它相同。应分别核对两处注册条件、实际注入对象及商户隔离测试。工具保留 `multipleImplementations`，不会选择其中一个实现或合并两条路径。若还有 `factoryComparisons`，用各自的 `factoryIndex` 单独核对工厂方法。

- `componentName` 比较 Spring 的 `@Service`、`@Component`、`@Repository`、`@Controller`、`@RestController` 或 `@Configuration` 显式名称。未指定名称、使用表达式或存在多个组件注解时返回 `unknown`，不推算默认名称。
- `qualifier` 只比较与注入点同类型的类级 `@Qualifier` 或 `@Named`。字段 `@Resource(name = ...)` 只比对组件名。结果不包含注解原值。
- `noMarkers` 表示未找到适用于该注入点的类级注解。`mismatch` 可能表示编译类与源码不对应，或没有直接实现目标接口。其余不可用状态见[编译产物检查](#核对编译后的参数注解)，不能据此排除候选。

每处只比对已列出的候选，最多五个。若 `traces.truncated` 为 true，需继续核查遗漏的实现。更新已参与比对的实现类编译产物后，应重新核对测试报告的时效。

### 核对 Spring 工厂方法

支付通知入口调用订单服务时，即使当前模块只有一个实现类，配置中的 `@Bean` 方法也可能返回另一个模块的对象或代理。使用同一条 `plan --review` 命令，在已定位注入点的 `business.sites[]`、`traces.unresolved[]` 或调用路径的 `calls[]` 中查看 `factories`。下面是未解析记录中的部分字段。

```json
{
  "reason": "factoryMethod",
  "candidateCount": 0,
  "factoryCount": 1,
  "factories": [{
    "file": "Config.java",
    "line": 10,
    "returnType": "interface",
    "classAnnotations": {"Profile": 6},
    "methodAnnotations": {"Bean": 8, "ConditionalOnMissingBean": 9}
  }]
}
```

1. 打开 Config.java 第 10 行，核实工厂方法的返回分支。再看第 6、8、9 行，结合启动环境核对配置类、Bean 名称和注册条件。
2. `returnType=interface` 表示方法声明返回该接口。工具停止沿这一跳推断，即使只找到一个直接实现。遇到多个实现或索引截断时，仍优先报告 multipleImplementations 或 incompleteIndex，同时保留工厂线索。
3. `returnType=implementation` 表示方法声明返回某个直接实现类，`implementation` 指向类声明。若仍满足唯一实现条件，沿原路径检查业务标记。结合注入点核实 `@Qualifier`、`@Primary` 和生效的 profile，不能仅凭注解出现就认定注入结果。

只检查所选模块中显式导入或使用全限定名的 Spring 注解，以及可识别的非泛型返回类型。每处最多列出五个工厂方法，优先展示返回接口的方法，`factoryCount` 为已索引的总数。超限时 `traces.truncated` 为 true。只返回位置和预定义标记，不输出注解参数，不执行工厂方法。通配符导入、组合注解、动态注册和外部配置需要手工检查。

### 核对测试方法和业务断言

`testCandidates[].methods` 按方法声明行定位。只收录在 `@Test` 或 `@ParameterizedTest` 方法体内直接找到当前场景 SDK 调用的测试。每个文件最多展示 8 个方法，每个方法最多展示 8 处调用、16 处断言。超限时检查文件的 `truncated` 和步骤的 `pending`。

1. 看 `calls[].kind`。常见的 `when`、`given` 标为 `stub`，`verify(mock).方法(...)` 标为 `verify`，`verify(mock, never())` 和 `times(0)` 标为 `never`，其余识别到的调用标为 `direct`。同一文件只有禁止调用的断言时，不计为该操作的测试覆盖。例如查询测试禁止发起退款，不会单凭这条断言将其算作退款申请测试。
   对返回 `void` 的 SDK 方法，可以用 `verify(wx.getSubscribeService()).sendSubscribeMsg(captor.capture())` 核对实际参数。工具会按声明的 SDK 类型和指南里的无参调用链匹配此类验证，仍需检查捕获值和业务结果断言。
2. 看 `assertions[]` 的行号和类型。工具识别常见相等、条件、异常、Mock 交互、MockMvc 响应和匹配器断言。用 `checks` 里的 ID 对照 `business.checks[].regression`。例如 `assertEquals(1000, result.getAmount().getTotal())` 可定位到 `notify_amount`，仍要确认金额不符时未入账。只在准备数据时调用 `getTotal()` 不会产生这个断言线索。
3. 看 `methods[].execution`。在所选类级报告中，仅精确匹配唯一的方法名或其无参形式 `方法名()`。参数化展示名、重载、同一行多方法和未执行的方法可能为 `unknown`。类级通过时也要核对目标方法。

静态扫描无法确定实际分支、参数来源或断言是否足够。通过自定义断言、辅助方法、间接调用或其他测试注解覆盖的场景需另行跟踪。报告不回传源码、断言参数或方法名。

### 核对启动配置和 Spring 上下文

在业务项目测试前记录时间，测试失败时也运行接入检查。下面的命令在 WxJava 根目录运行，适用于已确认可信的 Maven 工程。最后保留测试命令的退出状态。

```shell
(
  app=/absolute/path/to/shop
  started=$(python3 -c 'import time; print(time.time_ns() // 1000000)')
  status=0
  mvn -f "$app/pom.xml" test || status=$?
  python3 -B scripts/ai-docs/wxjava.py plan "小程序登录后绑定手机号" \
    --project "$app" --review --reports-after-ms "$started" || exit $?
  exit "$status"
)
```

完整审查结果的 `startupReview` 汇总所选场景。MCP 使用 `plan_integration` 的 `review=true` 和 `reports_after_ms`。加 `--handoff` 可查看中文建议。

- `missingKeys` 列出未定位的必需固定键，`configurationIssues` 列出已有检查提示的键。到每步的 `review.configurationChecks` 查看来源和修复建议。外部配置中心、动态账号和原生 SDK 的自定义配置需另行核实。
- `conditionalKeys` 表示启动模块仅在条件配置文件中发现这些键。按文件名、Profile 声明或多文档分隔符保守判断，不推断运行时激活结果，不单独阻断验收。
- `reportsScanned` 统计启动模块内符合本次时间窗口和共享输入时效的可解析报告。未传时间时为 0。即使 `failures` 为空，也不能据此判定启动成功。
- `failures` 仅对含 `Failed to load ApplicationContext` 的失败记录给出分类。识别缺少 Bean、多个候选 Bean、未解析占位符、配置绑定失败及其他上下文失败。按模块提示，可能涉及其他业务组件。出现时 `--fail-on-gaps` 会要求复查。报告不返回异常原文或配置值。

例如出现 `missingBean` 时，先核对服务与控制器的 Profile，再检查业务接口实现。手机号绑定的完整上下文测试需提供 `MiniappPhoneService.Phones` 实现或 Mock。修复后重新记录起点并运行测试。

### 核对测试执行记录

使用 --review 或 review=true 后，查看每个测试候选的 execution。工具仅在测试源码所属模块内查找 Maven 的 target/surefire-reports、target/failsafe-reports 或 Gradle 的 build/test-results/test 下的 TEST-*.xml。按 Java 包名和同文件名的类名匹配 testcase 的 classname，支持多个类合并在同一份报告中。文件中有内部辅助类时，仅匹配唯一顶层类直接声明的测试方法。内部类方法和包含多个顶层类型的文件需要人工核对。

只验收本次构建时，在启动测试前记录同一台机器的 Unix 毫秒时间戳。以下示例从 WxJava 源码目录运行，`app` 指向已导出的 JSAPI 示例工程。

```shell
app=/absolute/path/to/checkout
started=$(python3 -c 'import time; print(time.time_ns() // 1000000)')
mvn -f "$app/pom.xml" test &&
  python3 -B scripts/ai-docs/wxjava.py plan pay-jsapi --project "$app" --review --reports-after-ms "$started"
```

MCP 的 `plan_integration` 可传 `review=true` 和整数 `reports_after_ms`。完整方案的 `reportsAfterMs` 回显起点。测试类、已匹配方法、参考流程和 Starter 报告须晚于该毫秒，并满足下面的文件时效检查。未传时继续审查历史记录。增量比较时两次都启用此选项，每次测试前重新取值。快照只记录是否启用，不保存具体时间。

审查[企业微信网页登录后发送应用消息](workflows.md#企业微信网页授权后发送应用消息)、[多租户登录后绑定手机号](templates/README.md#多租户登录后绑定手机号)、[单账号小程序登录后绑定手机号](workflows.md#小程序登录后绑定手机号)、[支付或退款回调后通知企业成员](workflows.md#支付成功后发送企业微信通知)、[支付或退款回调后发送公众号消息](workflows.md#支付或退款回调后发送公众号消息)或[支付或退款回调后发送小程序订阅消息](workflows.md#商户回调后向用户发送消息)时，在各自的触发步骤查看 `review.flowTest`。该字段只核对启动模块中当前版本导出的参考流程，仍需另验实际鉴权、数据库事务或后台消费者。

- `fixture` 为 `matched` 时，测试文件与 TestNG 或 JUnit 5 模板一致。支持[自定义业务包名](templates/README.md#使用业务项目包名)，按源码目录与实际全限定类名匹配。启动模块内存在多份同名流程测试时，`fixture` 为 `ambiguous`，需人工确认。`modified` 或 `missing` 时结果为 `unknown`，应检查业务工程自己的测试，保留已有改动。
- `expectedMethods` 是预期方法数，`matchedMethods` 按不同方法名计数，`passedMethods` 只计可确认通过的方法。最新同一份类报告必须覆盖全部方法且全部通过。重复运行一个方法不能替代其他方法。流程涉及的 Controller、Service 更新后都要重新测试。两种回调共用发送服务时，修改发送服务会使两份报告同时过期。
- 增量快照在每个触发步骤分别记录 `gaps.flowTest` 和 `evidence.flowMethodsPassed`。同时接入支付和退款回调时，支付步骤还记录 `gaps.eventIsolationTest` 和 `evidence.eventIsolationMethodsPassed`。旧版组合快照缺少这些指标，比较前需用同版工具重新生成基线。

即使构建成功，Maven 的 `-DskipTests` 或 Gradle 的 `-x test` 也可能留下旧报告。以 `execution.status` 为准，`counts` 可能来自历史记录。若 Gradle 复用上次结果，可按项目实际任务执行 `./gradlew :app:test --rerun-tasks`。文件时间无法区分新跑出的报告和刚复制或从缓存恢复的旧报告，仍要核对构建日志。

| status | 如何处理 |
|---|---|
| passed | 该报告中匹配的测试用例均通过，仍需确认实际运行范围和断言 |
| failed / flaky | 检查失败、执行错误或重试记录，修复后重跑 |
| skipped / partial | 全部或部分用例被跳过，核实测试条件 |
| stale | 报告未晚于指定起点，或构建、配置、测试源码及相关调用文件在报告生成后有更新。请重新运行测试 |
| ambiguous | 同一测试类有多份最新报告且修改时间相同，需人工确认 |
| unknown | 没有可确认的执行记录，不能据此断言测试未运行 |

有多份报告时选修改时间最新的一份，matchedReports 表示匹配份数。counts 为该类的历史计数。报告过期时，已匹配的方法也标为 `stale`，快照将其计入 `unverifiedMethods`，交付清单会提示重跑。

检查报告时效时，工具会核对以下文件的修改时间。

- 启动模块和指定附加模块的构建文件、已识别的本地父 POM 和实际引用的 Gradle 版本目录 `gradle/libs.versions.toml`。引用的版本目录缺失或通过符号链接提供时，已匹配的执行记录标为 `unknown`。
- Maven 按每个选中 POM 向上查找项目范围内最近的 `.mvn` 目录，比较 `maven.config`、`jvm.config`、`extensions.xml` 和 `wrapper/maven-wrapper.properties` 的修改时间，不读取文件内容。遇到配置文件或目录的符号链接时，报告标记为 `unknown`。例如新增 `-DskipTests` 后即使 Maven 构建成功，先前的测试和 Starter 报告仍为 `stale`。恢复测试后重新运行，确认 Surefire 生成了新报告。
- Gradle 项目还检查从所选模块到最近的 `settings.gradle` 或 `settings.gradle.kts` 所在目录，最远到传入的项目根目录。沿途已有的设置脚本、`build.gradle`、`build.gradle.kts`、`gradle.properties` 和 `gradle.lockfile` 更新后，旧报告标记为 `stale`。例如根项目修改了统一管理的 SDK 版本，要重新运行子模块测试。时效检查只比较文件时间，不读取属性值。遇到这些文件的符号链接时，报告标记为 `unknown`。
- 这些模块中的 `application`、`app` 及其带 profile 的 properties、yml 和 yaml 文件。测试资源也参与时间比较，但不能补齐生产配置。因为无法静态确认激活的 profile，未启用的配置更新也可能触发重跑提示。
- 测试源码、直接调用文件和返回的调用线索涉及的文件，包括接口、实现候选、工厂方法、Lombok 配置和已定位的编译类。
- [匹配到的 Controller 和路径常量](#核对已有请求映射)，包括超过报告展示数量的命中项。即使改动后路径不再匹配，仍会通过 Controller 类名或声明的模板 Service 类型跟踪相关文件。修改支付回调路径后，支付测试、关联流程和共享装配的旧报告都可能标为 `stale`，请重新执行测试。只修改其他场景的独立路由不会让当前单场景测试过期。

时间戳无法识别所有文件删除、外部配置、依赖或分支变化。如果通过命令行临时跳过测试，或从不同的聚合项目启动 Maven，请核对实际执行命令和报告生成时间。测试类可能只运行了部分方法，报告不能证明场景覆盖率。

对[独立工程的启动测试](templates/README.md#验证真实-starter-装配)，另看 `review.starterTest.execution`。工具按导出路径、类、方法和 Controller 断言识别所选启动模块的 `WxJavaStarterTest`，只读取该方法的报告。附加模块的同名报告不算。导出的 YAML、Controller 或 Service 更新后需重跑。移动、重命名或改写测试后可能无法识别，请直接核对构建结果。

快照中 `gaps.starterTest` 为 1 表示识别了启动测试但无法确认通过，`evidence.starterTestPassed` 为 1 表示有通过记录。移除已通过的启动测试会使后者下降。启动结果不计入业务测试方法和业务断言数。

不返回测试名称、参数、输出或异常原文。单个 XML 上限 8 MiB，每次检查读取的报告总量上限 32 MiB。超限、格式不支持、含 DTD、符号链接或无法读取的报告会跳过，检查 ignoredReports 了解跳过情况。不识别自定义输出目录及嵌套测试类时，请检查实际构建结果。

## 独立启动

需要 Python 3.10+。从可信构建产物取得 wxjava_mcp 开头的 wheel，将下列路径替换为实际文件名。无需克隆 SDK。当前不依赖 PyPI 上已有同名发布。首次安装可能联网解析 MCP 依赖。

```sh
uvx --from /absolute/path/to/package.whl wxjava-mcp
```

长期使用可以将 wheel 安装到独立虚拟环境。离线安装需提前准备包含全部依赖的本地目录。

```sh
python3 -m venv /absolute/venv
/absolute/venv/bin/python -m pip install /absolute/path/to/package.whl
```

Codex 的 TOML 配置示例

```toml
[mcp_servers.wxjava]
command = "/absolute/venv/bin/wxjava-mcp"
args = ["--project", "/absolute/app"]
```

Claude Code 或 Cursor 的项目 MCP JSON 配置示例

```json
{
  "mcpServers": {
    "wxjava": {
      "command": "/absolute/venv/bin/wxjava-mcp",
      "args": ["--project", "/absolute/app"]
    }
  }
}
```

## 核对实际版本

在可信的 Maven 业务启动模块中导出依赖，沿用业务构建的 profile。多模块项目应先准备好内部依赖。

```sh
mvn dependency:build-classpath -DincludeScope=runtime -Dmdep.outputFile=target/wxjava-classpath.txt
```

Gradle Java 项目可在启动模块的 build.gradle 注册任务，再运行 `./gradlew -q printWxClasspath`。

```groovy
tasks.register("printWxClasspath") {
  doLast {
    file("wxjava-classpath.txt").text = configurations.runtimeClasspath.asPath
  }
}
```

在客户端 args 中追加 `"--classpath-file", "/absolute/app/target/wxjava-classpath.txt", "--sdk-version", "auto"`，Gradle 请换成实际导出路径。依赖变更后重新导出并重启。服务不会执行项目构建脚本。仅检查原始 WxJava JAR，使用 PATH 中的 javap 读取方法。先查 resolve_project_dependencies 的缺失和重复项，再核对重载。未收录的配置键仍需检查动态绑定。最终用业务项目编译和测试验证。

默认使用内置索引。auto 优先读取导出的依赖，没有导出文件时参考项目声明，无法确定唯一版本时停止。也可指定 `--sdk-version 4.8.7`。缺少对应索引时可显式加 `--fetch`，仅尝试从 GitHub Release 下载该正式版本的 AI 文档包，缓存数据到 `~/.cache/wxjava-mcp`，可用 --cache 更换目录。早期版本可能没有文档包，开发版需从同版源码生成。仅核对 JAR 时可省略 --sdk-version，注意区分 indexVersion 和实际依赖版本。

## 场景编译预检

若步骤含 `template`，可以[独立预检模板及测试](templates/README.md#用业务项目的依赖预检)。下述默认检查只覆盖场景指南。

导出可信业务模块的完整依赖后，让 Agent 调用 `preflight_scenario({"scenario":"miniapp-phone"})`。也可在源码或解压后的 AI 文档包根目录执行以下命令。

```sh
python3 scripts/ai-docs/wxjava.py preflight miniapp-phone --classpath-file /absolute/app/target/wxjava-classpath.txt
```

| status | 退出码 | 下一步 |
|---|---|---|
| compiled | 0 | 示例可编译，继续在业务模块构建并测试 |
| failed | 1 | 根据 diagnostics 的指南行号、列号和编译器错误码检查依赖和 API |
| blocked | 2 | 先修复缺失的 JAR、重复的 SDK 类或 JDK 环境。参数错误也退出 2 |

例如用 4.8.0 的小程序和公共模块预检 4.8.7.B 的 [手机号示例](scenarios/miniapp-phone.md)，双参数 getPhoneNumber 调用会编译失败。先核对目标重载及 OpenID 校验需求，不能直接删掉第二个参数。未导出某个依赖也可能导致编译失败，需结合 dependencies 判断。

预检只接受已有场景 ID，在临时目录使用 PATH 中的 javac 编译该指南的 Java 代码块，禁用注解处理，不运行示例。仅使用导出列表中的 JAR，忽略类目录，不复现项目编译插件或 Java 目标版本。报告不含源码、原始编译器输出或本地路径。每次编译限时 20 秒。

## 维护者构建

在仓库根目录执行 scripts/ai-docs/check.sh 后，安装 setuptools 和 wheel，再运行 `python3 -B scripts/ai-docs/build_wheel.py`。产物位于 target。开发版的 Python 包版本使用 b0 和提交标识，SDK 版本以 api/version.txt 为准。

## 按本次结果验收

完整 `plan --review` 和 MCP 的 `review=true` 返回 `acceptance`。按 `issues[].scope` 定位模块或场景，逐项检查 `checks` 和修复建议 `action`。需要自动阻止验收缺项时，在业务测试前记录毫秒时间戳，运行测试后从工具根目录执行以下命令。

```shell
python3 -B scripts/ai-docs/wxjava.py plan "小程序登录" --project /path/to/app --review --verify \
  --classpath-file /path/to/classpath.txt --reports-after-ms "$started_ms" --fail-on-gaps
```

退出码 1 表示仍有待确认项或未完成场景选择，参数错误返回 2。缺少本次报告时间范围、未编译预检、缺失测试或存在诊断提示时均需复核。通过仅表示所选范围内的离线检查未发现缺项，仍需人工确认现有路由、真实业务断言及联调结果。
