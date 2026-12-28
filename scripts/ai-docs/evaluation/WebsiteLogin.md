为电脑网站接入微信扫码登录。调用方已选择专供开放平台网站应用的 WxMpService，不能修改公众号配置或切换账号，browser 来自服务端会话。复用已有的 BrowserSessions，实现两个公开静态方法。

1. `String start(WxMpService wx, BrowserSessions sessions, String browser)`。当前 AppID 或 browser 缺失时抛 IllegalArgumentException，不创建记录。调用一次 sessions.begin 取得本次回调地址和 state，用 SDK 生成 snsapi_login 网站扫码授权地址并原样返回。回调地址已配置好，交给 SDK 编码。
2. `boolean complete(WxMpService wx, BrowserSessions sessions, String browser, String state, String code) throws WxErrorException`。当前 AppID、browser、state 或 code 缺失时返回 false，不消费记录。否则先调用一次 sessions.consume 校验当前网站应用和原浏览器，失败时立即返回 false。
3. 仅在消费成功后用本次 code 兑换一次网页授权令牌。原样抛出 WxErrorException，不重试或恢复 state。令牌对象或 OpenID 缺失时返回 false。不能用 UnionID 代替 OpenID，也不请求用户资料。
4. 用原浏览器、当前 AppID 和 OpenID 调用一次 sessions.signIn，原样返回业务授权结果。

缺失包括 null、空字符串和全空白字符串。不要自行保存授权状态或令牌。
