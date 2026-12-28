给多租户平台接入第三方平台授权。服务和登录租户来自服务端，复用 TenantApprovals。实现两个公开静态方法，均声明 throws WxErrorException。缺失指 null、空串或纯空白。

1. `String start(WxOpenService open, TenantApprovals approvals, String tenant)`。从配置读取平台 AppID。平台 AppID、tenant 或 component_verify_ticket 缺失时返回 null，不创建记录。否则用平台 AppID 和租户调用一次 begin，将原始回调地址交给 SDK 的单参数 getPreAuthUrl 并原样返回结果。
2. `boolean complete(WxOpenService open, TenantApprovals approvals, String tenant, String state, String code)`。平台 AppID、tenant、state 或 code 缺失时返回 false，不消费记录。否则先用平台 AppID、租户和 state 调用一次 consume。失败时返回 false。仅在消费成功后用原始 code 调用一次 getQueryAuth，任何失败都不恢复 state。
3. 结果或授权信息为空、授权方 AppID 缺失、权限列表为空、含 null 或非正编号、缺少 Claim.requiredScope 时返回 false，不尝试绑定。权限编号是本练习的测试数据。
4. 用原 Claim、授权方 AppID 及实际返回的全部去重权限调用一次 bind，原样返回结果。凭据由 SDK 配置存储管理。不要记录回调地址、授权码或响应。异常原样抛出，不重试。
