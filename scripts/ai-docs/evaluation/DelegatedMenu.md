为多租户管理后台代公众号读取菜单。实现 `public static WxMpMenu read(WxOpenService open, MenuAccess access, String tenant) throws WxErrorException`。服务和登录租户均由服务端选择。每次读取按以下流程执行，不缓存结果。

1. 从开放平台配置获取第三方平台 AppID。平台 AppID 或 tenant 缺失时抛 SecurityException，不查询绑定。缺失包括 null、空串和纯空白。
2. 仅调用一次 access.find(平台 AppID, tenant)。绑定不存在、未生效、无菜单读取权限或授权方 appId 缺失时抛 SecurityException，不获取授权方服务。
3. 通过当前平台组件和绑定中的授权方 appId 取得授权公众号服务，调用一次菜单查询。不得回退到其他账号。SDK 异常原样抛出，不重试。
4. 查询正常结束后（包括返回 null），调用一次 access.isCurrent(原绑定) 复核权限。如果授权已撤销或绑定被替换，抛 SecurityException。否则原样返回菜单，保留个性化菜单和 SDK 表示无菜单的 null。
