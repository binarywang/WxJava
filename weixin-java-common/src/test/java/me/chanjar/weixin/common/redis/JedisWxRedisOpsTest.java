package me.chanjar.weixin.common.redis;

import me.chanjar.weixin.common.test.MockRedisSupport;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import redis.clients.jedis.JedisPool;

public class JedisWxRedisOpsTest extends CommonWxRedisOpsTest {

  JedisPool jedisPool;

  @BeforeClass
  public void init() {
    this.jedisPool = MockRedisSupport.mockJedisPool();
    this.wxRedisOps = new JedisWxRedisOps(jedisPool);
  }

  @AfterClass(alwaysRun = true)
  public void destroy() {
    if (this.jedisPool != null) {
      this.jedisPool.close();
    }
  }
}
