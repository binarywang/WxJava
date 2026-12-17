package me.chanjar.weixin.common.api;

import me.chanjar.weixin.common.test.MockRedisSupport;
import org.redisson.api.RedissonClient;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.concurrent.TimeUnit;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Test
public class WxMessageInRedisDuplicateCheckerTest {

  private RedissonClient redissonClient;
  private WxMessageInRedisDuplicateChecker checker;

  @BeforeClass
  public void init() {
    this.redissonClient = MockRedisSupport.mockRedissonClient();
    this.checker = new WxMessageInRedisDuplicateChecker(this.redissonClient);
    this.checker.setExpire(1);
  }

  @AfterClass(alwaysRun = true)
  public void destroy() {
    if (this.redissonClient != null) {
      this.redissonClient.shutdown();
    }
  }

  public void test() throws InterruptedException {
    Long[] msgIds = new Long[]{1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L};

    // 第一次检查
    for (Long msgId : msgIds) {
      boolean result = checker.isDuplicate(String.valueOf(msgId));
      assertFalse(result);
    }

    // 过 200ms 再检查（仍在 1s 过期窗口内）
    TimeUnit.MILLISECONDS.sleep(200L);
    for (Long msgId : msgIds) {
      boolean result = checker.isDuplicate(String.valueOf(msgId));
      assertTrue(result);
    }

    // 再过 1100ms 检查（已过期）
    TimeUnit.MILLISECONDS.sleep(1100L);
    for (Long msgId : msgIds) {
      boolean result = checker.isDuplicate(String.valueOf(msgId));
      assertFalse(result);
    }
  }
}
