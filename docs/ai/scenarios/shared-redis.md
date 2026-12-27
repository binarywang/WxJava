# Redis 共享公众号令牌

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

原生 Java 初始化示例。注入由应用管理的 WxRedisOps，所有同一环境、同一应用的节点使用同一存储与前缀。Starter 用户直接选[存储配置](../../../spring-boot-starters/wx-java-mp-spring-boot-starter/README.md)，不要额外创建 Bean。

```java
import me.chanjar.weixin.common.redis.WxRedisOps;
import me.chanjar.weixin.mp.config.impl.WxMpRedisConfigImpl;

class SharedRedis {
  static WxMpRedisConfigImpl configure(WxRedisOps redis, String prefix, String appId, String secret) {
    WxMpRedisConfigImpl config = new WxMpRedisConfigImpl(redis, prefix);
    config.setAppId(appId);
    config.setSecret(secret);
    return config;
  }
}
```

在服务初始化时调用 setWxMpConfigStorage 传入该实例。不同环境分配不同前缀，核对所用实现的锁与过期行为。

## 验收

用共享测试存储创建两个实例，一端写入合成令牌后另一端可读；另一应用读不到。详见[令牌排查](../troubleshooting/access-token.md)。
