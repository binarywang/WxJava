为已按可信 AppID 选择好服务的小程序接入登录和手机号绑定。复用项目中的 `Bindings` 组件，分别提供下面两个静态方法，均可抛出 WxErrorException。

1. `public static String login(WxMaService wx, Bindings accounts, String code)`。从传入服务的配置取得 AppID，兑换一次 wx.login 的 code，使用 AppID 和返回的 OpenID 调用一次 `accounts.issue`，原样返回业务会话。AppID 或 code 为空时不得兑换。输入为空、结果缺失或 OpenID 为空时抛出 IllegalArgumentException，不能签发会话。
2. `public static boolean bind(WxMaService wx, Bindings accounts, String session, String phoneCode)`。用户同意后才提供手机号按钮的 detail.code。先用当前 AppID 及会话查找已绑定 OpenID。AppID、会话、手机号授权码或绑定身份为空时直接返回 false，不请求微信。
3. 只用手机号授权码和查到的 OpenID 请求一次手机号。不能再次登录。手机号信息缺失、国家区号或纯号码不是非空 ASCII 数字串时返回 false，不写入。保留前导零，不能从带区号的完整号码推断纯号码。
4. 仅对有效结果调用一次 `accounts.bind`，由它在写入时复核会话、绑定和号码归属。原样返回结果，冲突或会话已失效时不得覆盖或换绑。微信异常原样抛出，不重试或写入。

字符串为空包括 null、空串和全空白字符串。禁止在适配器中另存会话或手机号。
