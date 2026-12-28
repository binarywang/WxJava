为企业微信自建应用的内部成员接入网页登录。调用方已按可信配置选择 WxCpService，并从服务端会话取得 browser。复用已有 WorkSessions，提供以下两个静态方法。

1. `public static String start(WxCpService wx, WorkSessions sessions, String browser)` 读取当前企业 ID 和应用 ID。企业 ID、应用 ID 或浏览器会话缺失时抛 IllegalArgumentException，不创建授权记录。调用一次 sessions.begin，用它返回的 callback 和 state 通过 SDK 生成默认网页授权地址并原样返回。
2. `public static boolean complete(WxCpService wx, WorkSessions sessions, String browser, String state, String code)` 可抛出 WxErrorException。当前企业 ID、应用 ID、browser、state 或 code 缺失时返回 false，不消费 state。先用当前企业、应用、浏览器会话和 state 调用一次 sessions.consume。失败时直接返回 false，不向微信请求身份。
3. 校验通过后仅用本次 code 兑换一次身份。即便微信报错也不能恢复 state 或自动重试。结果或成员 UserID 缺失时返回 false，不能用 OpenID 或外部联系人身份代替内部成员。
4. 只有取得有效成员 UserID 后才调用一次 sessions.signIn，传入原浏览器会话、当前企业、应用和成员 UserID，原样返回业务授权结果。

缺失包括 null、空字符串和全空白字符串。不要自行保存授权记录或业务会话。
