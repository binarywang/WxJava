package example;

import me.chanjar.weixin.common.redis.WxRedisOps;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.impl.WxMpRedisConfigImpl;

public final class SharedTokensAdapter {
  public static void install(WxMpService mp, WxRedisOps redis, MpAccount account) {
    if (redis == null || account == null || blank(account.redisPrefix)
        || blank(account.appId) || blank(account.secret)) {
      throw new IllegalArgumentException();
    }
    WxMpRedisConfigImpl config = new WxMpRedisConfigImpl(redis, account.redisPrefix);
    config.setAppId(account.appId);
    config.setSecret(account.secret);
    mp.setWxMpConfigStorage(config);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
