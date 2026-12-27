package me.chanjar.weixin.common.api;

import org.testng.annotations.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

public class MessageRouterExecutorsTest {
  @Test
  public void testBoundedQueueAndShutdown() throws Exception {
    ThreadPoolExecutor pool = MessageRouterExecutors.newFixedPool("TestRouter");
    CountDownLatch release = new CountDownLatch(1);
    try {
      assertEquals(pool.getCorePoolSize(), 100);
      assertEquals(pool.getMaximumPoolSize(), 100);
      assertEquals(pool.getQueue().remainingCapacity(), 1000);
      pool.setCorePoolSize(1);
      pool.setMaximumPoolSize(1);
      assertEquals(pool.submit(() -> Thread.currentThread().getName()).get(5, TimeUnit.SECONDS), "TestRouter-pool-0");
      CountDownLatch started = new CountDownLatch(1);
      pool.submit(() -> {
        started.countDown();
        release.await();
        return null;
      });
      assertTrue(started.await(5, TimeUnit.SECONDS));
      for (int i = 0; i < 1000; i++) {
        pool.execute(() -> { });
      }
      AtomicReference<Thread> actual = new AtomicReference<>();
      pool.execute(() -> actual.set(Thread.currentThread()));
      assertSame(actual.get(), Thread.currentThread());
    } finally {
      release.countDown();
      pool.shutdownNow();
      assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
    }
    try {
      pool.execute(() -> fail("关闭后不得执行"));
      fail("关闭后必须拒绝任务");
    } catch (RejectedExecutionException expected) {
      assertTrue(pool.isShutdown());
    }
  }
}
