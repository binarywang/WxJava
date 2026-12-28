# Redis 共享公众号令牌

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

多节点部署时，同一环境的同一公众号使用同一个 Redis 数据库和前缀，例如 `wx:prod`。测试环境另用 `wx:test`。前缀不需要重复追加 AppID。[WxMpRedisConfigImpl](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/config/impl/WxMpRedisConfigImpl.java) 在 `setAppId` 时生成令牌键并向 `WxRedisOps` 获取刷新锁，票据键还会区分票据类型。

原生 Java 应用为每个账号创建独立配置，注入应用管理的 Redis 适配器。自定义适配器应继承 [BaseWxRedisOps](../../../weixin-java-common/src/main/java/me/chanjar/weixin/common/redis/BaseWxRedisOps.java)，实现跨节点锁、读写及过期操作。初始化失败时停止启动，避免各节点独立刷新。

```java
import me.chanjar.weixin.common.redis.WxRedisOps;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.impl.WxMpRedisConfigImpl;

class SharedRedis {
  static void install(WxMpService mp, WxRedisOps redis, String redisPrefix, String appId, String secret) {
    if (redis == null || blank(redisPrefix) || blank(appId) || blank(secret)) {
      throw new IllegalArgumentException();
    }
    WxMpRedisConfigImpl config = new WxMpRedisConfigImpl(redis, redisPrefix);
    config.setAppId(appId);
    config.setSecret(secret);
    mp.setWxMpConfigStorage(config);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

使用公众号单账号 [Starter](../../../spring-boot-starters/wx-java-mp-spring-boot-starter/README.md) 且已有 JedisPool 时，在账号配置基础上增加以下属性。省略 `wx.mp.config-storage.redis.host` 以复用容器中的连接池，无需手工安装配置。

```properties
wx.mp.config-storage.type=Jedis
wx.mp.config-storage.key-prefix=wx:prod
```

## 验收

按[共享 Redis 离线评测](../evaluation.md#共享-redis-公众号令牌)验证同一账号跨节点可读、失效同步，其他账号和环境读不到。联调时再用两个独立进程验证实际锁竞争与 TTL，避免输出令牌、票据或完整配置。详见[令牌排查](../troubleshooting/access-token.md)。
