package me.chanjar.weixin.common.test;

import java.lang.reflect.Field;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.*;

public final class RouterPoolAssertions {
  private RouterPoolAssertions() {
  }

  public static void assertIdleRecovery(Object router) throws Exception {
    Field field = router.getClass().getDeclaredField("executorService");
    field.setAccessible(true);
    ThreadPoolExecutor pool = (ThreadPoolExecutor) field.get(router);
    try {
      assertTrue(pool.allowsCoreThreadTimeOut());
      assertEquals(pool.getKeepAliveTime(TimeUnit.SECONDS), 60L);
      pool.setKeepAliveTime(20, TimeUnit.MILLISECONDS);
      Thread worker = pool.submit(Thread::currentThread).get(5, TimeUnit.SECONDS);
      worker.join(5000);
      assertFalse(worker.isAlive());
      assertNotSame(pool.submit(Thread::currentThread).get(5, TimeUnit.SECONDS), worker);
    } finally {
      pool.shutdownNow();
    }
  }
}
