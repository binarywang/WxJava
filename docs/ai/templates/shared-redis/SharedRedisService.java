package example.wxjava;

import me.chanjar.weixin.common.redis.WxRedisOps;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.impl.WxMpRedisConfigImpl;

public final class SharedRedisService {
  private SharedRedisService() {
  }

  public static void install(WxMpService mp, WxRedisOps redis, String redisPrefix, String appId, String secret) {
    if (mp == null || redis == null || blank(redisPrefix) || blank(appId) || blank(secret)) {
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
