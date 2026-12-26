package me.chanjar.weixin.common.redis;

import redis.clients.jedis.JedisPoolConfig;

/** Spring Boot 和 Solon 集成共用的 Jedis 连接池配置。 */
public final class JedisPoolConfigFactory {
  private JedisPoolConfigFactory() {
  }

  /**
   * 创建独立的连接池配置，未指定的容量和等待时间沿用 Jedis 默认值。
   *
   * @param maxActive 最大连接数，可为 null
   * @param maxIdle 最大空闲连接数，可为 null
   * @param minIdle 最小空闲连接数，可为 null
   * @param maxWaitMillis 获取连接的最大等待毫秒数，可为 null
   * @return 开启借用检测和空闲检测的新配置
   */
  public static JedisPoolConfig create(Integer maxActive, Integer maxIdle, Integer minIdle, Integer maxWaitMillis) {
    JedisPoolConfig config = new JedisPoolConfig();
    if (maxActive != null) {
      config.setMaxTotal(maxActive);
    }
    if (maxIdle != null) {
      config.setMaxIdle(maxIdle);
    }
    if (minIdle != null) {
      config.setMinIdle(minIdle);
    }
    if (maxWaitMillis != null) {
      config.setMaxWaitMillis(maxWaitMillis);
    }
    config.setTestOnBorrow(true);
    config.setTestWhileIdle(true);
    return config;
  }
}
