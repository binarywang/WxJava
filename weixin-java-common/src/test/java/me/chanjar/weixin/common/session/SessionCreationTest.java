package me.chanjar.weixin.common.session;

import org.testng.annotations.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.*;

public class SessionCreationTest {
  @Test
  public void testSimultaneousMisses() throws Exception {
    CountDownLatch misses = new CountDownLatch(2);
    StandardSessionManager manager = new StandardSessionManager() {
      @Override
      public InternalSession findSession(String id) {
        InternalSession session = super.findSession(id);
        if (session == null && misses.getCount() > 0) {
          misses.countDown();
          try {
            assertTrue(misses.await(5, TimeUnit.SECONDS));
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
          }
        }
        return session;
      }
    };
    ExecutorService pool = Executors.newFixedThreadPool(2);
    try {
      Future<WxSession> first = pool.submit(() -> manager.getSession("same"));
      Future<WxSession> second = pool.submit(() -> manager.getSession("same"));
      WxSession session = first.get(10, TimeUnit.SECONDS);
      assertSame(second.get(10, TimeUnit.SECONDS), session);
      assertSame(manager.getSession("same", false), session);
      assertEquals(manager.sessionCounter, 1L);
    } finally {
      pool.shutdownNow();
    }
  }

  @Test
  public void testStaleRemoval() {
    StandardSessionManager manager = new StandardSessionManager();
    InternalSession previous = manager.createSession("same");
    InternalSession current = manager.createSession("same");
    manager.remove(previous, true);
    assertTrue(manager.findSession("same") == current, "旧会话清理不应删除新实例");
    manager.remove(current);
    assertNull(manager.getSession("same", false));
  }
}
