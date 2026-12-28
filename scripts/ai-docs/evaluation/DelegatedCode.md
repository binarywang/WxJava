为多租户平台代小程序生成正式版小程序码。实现 `public static byte[] generate(WxOpenService open, CodeGrants grants, String tenant, String link) throws WxErrorException`。服务和租户来自可信上下文，link 是本地业务链接编号。

1. 从平台配置读取第三方平台 AppID。平台 AppID、tenant 或 link 缺失时抛 IllegalArgumentException，不访问存储。缺失包括 null、空串或纯空白。
2. 每次调用一次 grants.resolve(平台 AppID, tenant, link)，无授权抛 SecurityException。授权方 appId 缺失、scene 不符合 [A-Za-z0-9_-]{1,32} 或 page 不是由一个或多个 [A-Za-z0-9_-]+ 段以 / 连接的路径时抛 IllegalArgumentException，不访问缓存。这是本系统的链接格式约定。
3. 调用一次 grants.cached(原路由)，命中直接返回，不获取授权方服务。未命中时按路由 appId 从当前平台取得授权小程序服务，用原 scene 和 page 调用一次不限量码字节接口，检查页面，环境 release，宽 430，自动配色，线条颜色 null，背景不透明。
4. null 或零长度结果抛 IllegalStateException，不缓存。否则调用一次 grants.publish(原路由, 图片)，返回 false 表示生成期间授权或链接发生变化，抛 SecurityException。成功才返回图片。SDK 与存储异常原样抛出，不重试、不回退，不另建缓存。
