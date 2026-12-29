# 按业务选择微信接口

下表列出小店和通用配置的补充场景。开放平台的[管理员授权](scenarios/open-authorize.md)、[代公众号读取菜单](scenarios/open-mp.md)和[代小程序生成码](scenarios/open-miniapp.md)可组合导出。企业微信的[部门同步](scenarios/cp-directory.md)、[客户联系](scenarios/cp-customers.md)和[群机器人](scenarios/cp-robot.md)已提供完整模板。公众号普通菜单发布、用户标签、小程序登录和支付回调等带有完整模板的流程见[基础场景](README.md)。先[核对版本](compatibility.md)，根据[配置页](configuration.md)选择服务。表中列出业务入口，指南中的代码均由仓库脚本提取编译。涉及资金、发布、群发、标签和发货的操作先用模拟服务验证。

| 场景 | 配置 | 调用入口 |
|---|---|---|
| [微信小店商品管理](scenarios/store-product.md) | [store](configuration.md#store) | `getProductService().getProduct` |
| [微信小店订单查询](scenarios/store-order.md) | [store](configuration.md#store) | `getOrderService().getOrder` |
| [微信小店订单发货](scenarios/store-delivery.md) | [store](configuration.md#store) | `getOrderService().deliveryOrder` |
| [微信小店售后查询](scenarios/store-after-sale.md) | [store](configuration.md#store) | `getAfterSaleService().get` |
| [Redis 共享公众号令牌](scenarios/shared-redis.md) | [mp](configuration.md#mp) | `WxMpRedisConfigImpl` |
| [公众号多账号选择](scenarios/multi-account.md) | [mp](configuration.md#mp) | `setMultiConfigStorages / switchover` |
| [公众号 HTTP 正向代理](scenarios/http-proxy.md) | [mp](configuration.md#mp) | `setHttpProxyHost / setHttpProxyPort` |

[首批场景](README.md) · [组合流程](workflows.md) · [本地运行](examples/README.md)
