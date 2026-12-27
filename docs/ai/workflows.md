# 组合多个微信能力

按[场景表](business.md)和[配置](configuration.md)装配服务。下列流程共用同一业务系统中的账号、订单和权限记录。各阶段通过持久化业务 ID 关联，避免在浏览器或队列中传递微信凭据。

## 小程序登录后支付

使用 Spring MVC 单账号 Starter 的项目可[一次导出登录、下单、通知和退款模板](templates/README.md#组合导出)。先核实哪些业务组件已经存在，再迁移需要的部分。

1. [登录](scenarios/miniapp-login.md)时按小程序 AppID 和 OpenID 建立会话。客户端提交订单号，服务端按会话校验订单归属。
2. [JSAPI 下单](scenarios/pay-jsapi.md)使用与登录小程序相同且已与商户绑定的 AppID，从该应用的绑定读取付款人 OpenID。金额取自本地订单。
3. 前端调起后等待[支付通知](scenarios/pay-notify.md)或主动查单。用另一小程序的绑定测试，确认不能跨应用下单。

## 公众号网页授权后支付

[网页授权](scenarios/mp-oauth.md)先完成 state 校验。用公众号身份匹配业务订单，并按该公众号选择支付配置。按[JSAPI 下单](scenarios/pay-jsapi.md)返回的支付参数调起，不能用[页面 JS-SDK 签名](scenarios/mp-js-sdk.md)替代支付参数。模拟同一用户同时绑定公众号和小程序，核对付款人属于本次公众号。

## 第三方平台服务多个租户

从[授权入口](scenarios/open-authorize.md)为当前租户生成一次性关联标识，回调后持久化平台、租户、授权方及权限。后台任务以租户和授权方为输入，执行时校验有效绑定，再[代公众号调用](scenarios/open-mp.md)或[代小程序调用](scenarios/open-miniapp.md)。撤销授权后使队列中的旧任务失效。用两个租户交换授权方 ID，断言调用前拒绝。

## 支付成功后发送企业微信通知

[支付回调](scenarios/pay-notify.md)和查单共用状态转换，在同一事务保存入账记录与待通知任务。以商户、订单和事件类型强制唯一。提交后由后台任务按职责映射企业成员，发送[应用消息](scenarios/cp-message.md)。通知失败只重试消息，不回滚支付。模拟回调重投和通知超时，断言一条入账记录、一条逻辑通知任务，并核对外部发送可能重复的处理策略。

## 多小程序统一用户体系

使用[租户服务](scenarios/multi-tenant.md)选择当前小程序。先匹配租户、AppID、OpenID，再根据业务授权及同一开放平台下可用的 UnionID 查关联。身份冲突要求已验证的绑定流程。不同平台或缺失 UnionID 时不能自动合并。测试同一人在两个应用、两个不同用户均缺失 UnionID、已有绑定冲突三种情况。
