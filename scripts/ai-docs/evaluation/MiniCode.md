为已发布的小程序页面生成正式版无限量小程序码。实现 `public static byte[] generate(WxMaService wx, CodeStore store, String user, String linkId) throws WxErrorException`。调用方已选择可信服务并传入当前用户和业务链接编号。

1. 从服务配置读取 AppID。AppID、user 或 linkId 为 null、空串或全空白时抛 IllegalArgumentException，不访问存储。每次先调用一次 store.resolve(user, appId, linkId) 校验权限并取得页面和场景，即使图片已缓存也必须校验。无权访问时返回 null，不读写缓存或请求微信。
2. 本业务的 scene 是 1 到 32 位英文字母、数字、下划线或短横线。page 是一个或多个同样字符集的非空路径段，以单个斜杠分隔。任一字段缺失或不合规时抛 IllegalArgumentException，不访问缓存或微信。禁止修改原值。
3. 用 AppID、环境 release、page 和 scene 查询一次 store.get。命中直接返回。未命中时仅调用一次 SDK 的无限量小程序码字节接口，检查已发布路径，使用正式版、宽度 430、自动配色、无线条颜色参数、不透明背景。不要把 scene 拼进 page。
4. 将非空字节原样写入 store.put 一次并返回。SDK 返回 null 或零长度时抛 IllegalStateException。SDK 异常原样抛出，不自动重试，失败不得写缓存。
