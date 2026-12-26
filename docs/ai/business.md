# 按业务选择微信接口

下表按小程序、公众号、企业微信、支付、开放平台、小店和通用配置排列。登录与支付回调等基础接口见[首批场景](README.md)。先[核对版本](compatibility.md)，根据[配置页](configuration.md)选择服务。表中列出业务入口，指南中的代码均由仓库脚本提取编译。涉及资金、发布、群发、标签和发货的操作先用模拟服务验证。

| 场景 | 配置 | 调用入口 |
|---|---|---|
| [小程序订阅消息](scenarios/miniapp-subscribe.md) | [miniapp](configuration.md#miniapp) | `getSubscribeService().sendSubscribeMsg` |
| [生成小程序码](scenarios/miniapp-code.md) | [miniapp](configuration.md#miniapp) | `getQrcodeService().createWxaCodeUnlimitBytes` |
| [小程序文本内容安全](scenarios/miniapp-content.md) | [miniapp](configuration.md#miniapp) | `getSecurityService().checkMessage` |
| [小程序物流助手查轨迹](scenarios/miniapp-logistics.md) | [miniapp](configuration.md#miniapp) | `getExpressService().getPath` |
| [公众号模板消息](scenarios/mp-template.md) | [mp](configuration.md#mp) | `getTemplateMsgService().sendTemplateMsg` |
| [公众号菜单管理](scenarios/mp-menu.md) | [mp](configuration.md#mp) | `getMenuService().menuGet / menuCreate` |
| [公众号用户标签](scenarios/mp-tags.md) | [mp](configuration.md#mp) | `getUserTagService().batchTagging` |
| [公众号 JS-SDK 签名](scenarios/mp-js-sdk.md) | [mp](configuration.md#mp) | `createJsapiSignature` |
| [企业微信通讯录同步](scenarios/cp-directory.md) | [cp](configuration.md#cp) | `getDepartmentService().list` |
| [企业微信客户联系](scenarios/cp-customers.md) | [cp](configuration.md#cp) | `getExternalContactService().listExternalContacts` |
| [企业微信网页授权](scenarios/cp-oauth.md) | [cp](configuration.md#cp) | `getOauth2Service().buildAuthorizationUrl / getUserInfo` |
| [企业微信群机器人](scenarios/cp-robot.md) | [cp](configuration.md#cp) | `getGroupRobotService().sendText` |
| [普通商户 V3 Native 扫码支付](scenarios/pay-native.md) | [pay](configuration.md#pay) | `createOrderV3(NATIVE)` |
| [普通商户 V3 APP 支付](scenarios/pay-app.md) | [pay](configuration.md#pay) | `createOrderV3(APP)` |
| [普通商户 V3 H5 支付](scenarios/pay-h5.md) | [pay](configuration.md#pay) | `createOrderV3(H5)` |
| [新版商家转账](scenarios/pay-transfer.md) | [pay](configuration.md#pay) | `getTransferService().transferBills / getBillsByOutBillNo` |
| [V3 交易账单下载](scenarios/pay-bill.md) | [pay](configuration.md#pay) | `applyTradeBill / downloadBill` |
| [第三方平台授权](scenarios/open-authorize.md) | [open](configuration.md#open) | `getPreAuthUrl / getQueryAuth` |
| [代公众号读取菜单](scenarios/open-mp.md) | [open](configuration.md#open) | `getWxMpServiceByAppid` |
| [代小程序生成小程序码](scenarios/open-miniapp.md) | [open](configuration.md#open) | `getWxMaServiceByAppid` |
| [微信小店商品管理](scenarios/store-product.md) | [store](configuration.md#store) | `getProductService().getProduct` |
| [微信小店订单查询](scenarios/store-order.md) | [store](configuration.md#store) | `getOrderService().getOrder` |
| [微信小店订单发货](scenarios/store-delivery.md) | [store](configuration.md#store) | `getOrderService().deliveryOrder` |
| [微信小店售后查询](scenarios/store-after-sale.md) | [store](configuration.md#store) | `getAfterSaleService().get` |
| [Redis 共享公众号令牌](scenarios/shared-redis.md) | [mp](configuration.md#mp) | `WxMpRedisConfigImpl` |
| [公众号多账号选择](scenarios/multi-account.md) | [mp](configuration.md#mp) | `setMultiConfigStorages / switchover` |
| [小程序多租户](scenarios/multi-tenant.md) | [ma](configuration.md#ma) | `WxMaMultiServices.getWxMaService` |
| [公众号 HTTP 正向代理](scenarios/http-proxy.md) | [mp](configuration.md#mp) | `setHttpProxyHost / setHttpProxyPort` |

[首批场景](README.md) · [组合流程](workflows.md) · [本地运行](examples/README.md)
