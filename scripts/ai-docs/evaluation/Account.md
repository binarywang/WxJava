为已配置多账号的公众号服务实现 `public static WxMpMenu read(WxMpService mp, String account) throws WxErrorException`。

- 使用调用方已授权的账号标识，通过 mp.switchover 选择账号。空白、null 或未配置账号抛 IllegalArgumentException，不允许沿用上次账号。
- 成功选择后调用一次菜单查询，返回 SDK 的菜单对象。无论成功、账号未知还是 SDK 抛出异常，都要清除 WxMpConfigStorageHolder 的当前线程账号。
