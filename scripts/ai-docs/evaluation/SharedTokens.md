为部署在多个节点的公众号服务安装共享 Redis 配置。实现 `public static void install(WxMpService mp, WxRedisOps redis, MpAccount account)`。mp 是尚未初始化的服务，应用已提供支持锁和过期时间的 redis。

1. redis、account、redisPrefix、appId 或 secret 缺失时抛 IllegalArgumentException，不访问存储或服务。字符串缺失包括空串和全空白。异常不得包含配置值。
2. 每次新建一个 WxMpRedisConfigImpl，使用传入的 redis 和原始 redisPrefix。前缀已包含环境，不再追加 AppID、节点或其他后缀。设置原始 AppID 和 secret 后调用一次 mp.setWxMpConfigStorage 安装。
3. 只做初始化，不读写令牌或票据，不请求微信，不记录配置。存储或服务异常原样抛出，不重试或切换到内存存储。
