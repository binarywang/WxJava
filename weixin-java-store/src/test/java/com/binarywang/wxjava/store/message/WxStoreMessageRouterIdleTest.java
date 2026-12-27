package com.binarywang.wxjava.store.message;

import org.testng.annotations.Test;

import java.lang.reflect.Field;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.*;

public class WxStoreMessageRouterIdleTest {
  @Test
  public void testDefaultWorkerRetiresAndRestarts() throws Exception {
    WxStoreMessageRouter router = new WxStoreMessageRouter();
    Field field = WxStoreMessageRouter.class.getDeclaredField("executorService");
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

  @Test
  public void testExternalPoolKeepsItsPolicy() {
    ThreadPoolExecutor external = new ThreadPoolExecutor(1, 2, 7, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
    try {
      new WxStoreMessageRouter(external);
      assertFalse(external.allowsCoreThreadTimeOut());
      assertEquals(external.getKeepAliveTime(TimeUnit.SECONDS), 7L);
    } finally {
      external.shutdownNow();
    }
  }
}
