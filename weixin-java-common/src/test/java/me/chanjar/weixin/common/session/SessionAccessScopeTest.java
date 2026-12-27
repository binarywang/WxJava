package me.chanjar.weixin.common.session;

import org.testng.annotations.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.*;

public class SessionAccessScopeTest {
  @Test
  public void testFailureBeforeAccessDoesNotReleaseAnotherTask() throws Exception {
    StandardSessionManager manager = new StandardSessionManager();
    manager.getSession("user");
    StandardSession active = (StandardSession) manager.findSession("user");
    ExecutorService worker = Executors.newSingleThreadExecutor();
    try {
      worker.submit(() -> {
        try (SessionAccessScope ignored = SessionAccessScope.open(manager, "user")) {
          throw new IllegalStateException("模拟访问会话前失败");
        } catch (IllegalStateException expected) {
          assertEquals(expected.getMessage(), "模拟访问会话前失败");
        }
      }).get(5, TimeUnit.SECONDS);
      assertEquals(active.accessCount.get(), 1);
    } finally {
      active.endAccess();
      worker.shutdownNow();
    }
  }

  @Test
  public void testNestedAndReplacedSessions() {
    StandardSessionManager manager = new StandardSessionManager();
    StandardSession original;
    StandardSession replacement;
    try (SessionAccessScope outer = SessionAccessScope.open(manager, "user")) {
      manager.getSession("user");
      original = (StandardSession) manager.findSession("user");
      try (SessionAccessScope inner = SessionAccessScope.open(manager, "user")) {
        manager.getSession("user");
        assertEquals(original.accessCount.get(), 2);
      }
      assertEquals(original.accessCount.get(), 1);
      manager.getSession("user");
      replacement = (StandardSession) manager.createSession("user");
    }
    assertEquals(original.accessCount.get(), 0);
    assertEquals(replacement.accessCount.get(), 0);
  }
}
