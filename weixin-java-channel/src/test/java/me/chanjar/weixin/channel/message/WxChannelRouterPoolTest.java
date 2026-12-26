package me.chanjar.weixin.channel.message;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.testng.Assert;
import org.testng.annotations.Test;

public class WxChannelRouterPoolTest {
  @Test
  public void testBoundedPoolExpandsAndAppliesBackpressure() throws InterruptedException {
    ThreadPoolExecutor pool = (ThreadPoolExecutor) new WxChannelMessageRouter().getExecutorService();
    CountDownLatch release = new CountDownLatch(1);
    try {
      Assert.assertEquals(pool.getQueue().remainingCapacity(), 1000);
      pool.setMaximumPoolSize(3);
      Runnable block = () -> {
        try {
          release.await();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      };
      pool.execute(block);
      pool.execute(block);
      for (int i = 0; i < 1000; i++) {
        pool.execute(() -> { });
      }
      pool.execute(block);
      Assert.assertEquals(pool.getPoolSize(), 3);
      Thread caller = Thread.currentThread();
      java.util.concurrent.atomic.AtomicReference<Thread> actual = new java.util.concurrent.atomic.AtomicReference<>();
      pool.execute(() -> actual.set(Thread.currentThread()));
      Assert.assertSame(actual.get(), caller);
    } finally {
      release.countDown();
      pool.shutdownNow();
      Assert.assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
    }
  }
}
