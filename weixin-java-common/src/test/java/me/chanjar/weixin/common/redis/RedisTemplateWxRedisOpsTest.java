package me.chanjar.weixin.common.redis;

import me.chanjar.weixin.common.test.MockRedisSupport;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public class RedisTemplateWxRedisOpsTest extends CommonWxRedisOpsTest {

  StringRedisTemplate redisTemplate;

  @BeforeClass
  public void init() {
    this.redisTemplate = MockRedisSupport.mockStringRedisTemplate();
    this.wxRedisOps = new RedisTemplateWxRedisOps(this.redisTemplate);
  }

  @AfterClass(alwaysRun = true)
  public void destroy() {
  }
}
