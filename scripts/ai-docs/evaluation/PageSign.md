为公众号 H5 页面提供 JS-SDK 初始化参数。实现 `public static PageConfig sign(WxMpService mp, String pageUrl) throws WxErrorException`，服务由调用方按可信账号选择。

1. 从当前配置读取 AppID，用 PageConfig.hostFor 取得该账号允许的域名。未配置、地址为空或格式不合法时返回 null，不调用签名方法。
2. 先去掉首个字面量 # 及之后的全部内容，再用 URI 校验剩余地址。只接受绝对 HTTPS 地址，域名完全匹配，不区分协议和域名大小写。只允许省略端口或显式 :443，不接受用户信息、空端口或其他写法。
3. 用去片段后的原字符串调用一次 SDK 的 JS-SDK 签名方法。保留域名大小写、端口、路径、查询参数顺序、重复参数、加号和百分号编码。不要自行获取票据。SDK 异常原样抛出，不重试。
4. 返回结果为 null、AppID 或 URL 与本次请求不完全一致、时间戳非正、随机串或签名缺失（null、空串、纯空白）时返回 null。否则原样映射四个字段到 PageConfig，时间戳保持秒单位。不要记录地址、票据或签名。
