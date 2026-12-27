package me.chanjar.weixin.common.api;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.testng.Assert.assertTrue;

public final class SaturatedRouterPool {
  private SaturatedRouterPool() {
  }

  /** 保留默认队列和拒绝策略，只阻塞一个工作线程即可触发调用线程回退。 */
  public static void run(Consumer<ThreadPoolExecutor> test) throws InterruptedException {
    ThreadPoolExecutor pool = MessageRouterExecutors.newFixedPool("TestRouter");
    CountDownLatch release = new CountDownLatch(1);
    try {
      pool.setCorePoolSize(1);
      pool.setMaximumPoolSize(1);
      pool.submit(() -> {
        release.await();
        return null;
      });
      int capacity = pool.getQueue().remainingCapacity();
      for (int i = 0; i < capacity; i++) {
        pool.execute(() -> { });
      }
      test.accept(pool);
    } finally {
      release.countDown();
      pool.shutdownNow();
      assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
    }
  }
}
