package me.chanjar.weixin.cp.config.impl;

import me.chanjar.weixin.common.redis.WxRedisOps;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class WxCpCorpGroupRedissonConfigImplTest {

  @Test
  public void testDefaultKeyPrefix() {
    WxRedisOps redis = mock(WxRedisOps.class);
    WxCpCorpGroupRedissonConfigImpl config = WxCpCorpGroupRedissonConfigImpl.builder()
      .wxRedisOps(redis).build();

    config.getCorpAccessToken("corp", 1L);
    verify(redis).getValue(":" + WxCpCorpGroupRedissonConfigImpl.CG_ACCESS_TOKEN_KEY + ":corp:1");
  }
}
