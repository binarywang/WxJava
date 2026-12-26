package me.chanjar.weixin.common.redis;

import org.testng.annotations.Test;
import redis.clients.jedis.JedisPoolConfig;

import static org.testng.Assert.*;

public class JedisPoolConfigFactoryTest {
  @Test
  public void testDefaultsAndIndependentInstances() {
    JedisPoolConfig defaults = new JedisPoolConfig();
    JedisPoolConfig pool = JedisPoolConfigFactory.create(null, null, null, null);
    assertEquals(pool.getMaxTotal(), defaults.getMaxTotal());
    assertEquals(pool.getMaxIdle(), defaults.getMaxIdle());
    assertEquals(pool.getMinIdle(), defaults.getMinIdle());
    assertEquals(pool.getMaxWaitMillis(), defaults.getMaxWaitMillis());
    assertTrue(pool.getTestOnBorrow());
    assertTrue(pool.getTestWhileIdle());
    assertNotSame(pool, JedisPoolConfigFactory.create(null, null, null, null));
  }

  @Test
  public void testExplicitLimits() {
    JedisPoolConfig pool = JedisPoolConfigFactory.create(23, 8, 2, 1750);
    assertEquals(pool.getMaxTotal(), 23);
    assertEquals(pool.getMaxIdle(), 8);
    assertEquals(pool.getMinIdle(), 2);
    assertEquals(pool.getMaxWaitMillis(), 1750L);
    assertEquals(JedisPoolConfigFactory.create(null, null, null, -1).getMaxWaitMillis(), -1L);
  }
}
