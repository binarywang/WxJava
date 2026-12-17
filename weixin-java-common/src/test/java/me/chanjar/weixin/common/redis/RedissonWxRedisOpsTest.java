package me.chanjar.weixin.common.redis;

import me.chanjar.weixin.common.test.MockRedisSupport;
import org.redisson.api.RedissonClient;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public class RedissonWxRedisOpsTest extends CommonWxRedisOpsTest {

  RedissonClient redissonClient;

  @BeforeClass
  public void init() {
    this.redissonClient = MockRedisSupport.mockRedissonClient();
    this.wxRedisOps = new RedissonWxRedisOps(this.redissonClient);
  }

  @AfterClass(alwaysRun = true)
  public void destroy() {
    if (this.redissonClient != null) {
      this.redissonClient.shutdown();
    }
  }
}
