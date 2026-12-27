package me.chanjar.weixin.common.session;

import org.testng.annotations.Test;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.*;

public class SessionCleanerTest {
  @Test
  public void testIdleExitAndRestart() throws Exception {
    BlockingQueue<Thread> passes = new LinkedBlockingQueue<>();
    StandardSessionManager manager = new StandardSessionManager() {
      @Override
      public void backgroundProcess() {
        passes.offer(Thread.currentThread());
      }
    };
    manager.setBackgroundProcessorDelay(1);
    manager.getSession("one").invalidate();
    Thread first = passes.poll(5, TimeUnit.SECONDS);
    assertNotNull(first);
    first.join(3000);
    assertFalse(first.isAlive());
    manager.getSession("two").invalidate();
    Thread second = passes.poll(5, TimeUnit.SECONDS);
    assertNotNull(second);
    assertNotSame(second, first);
    second.join(3000);
    assertFalse(second.isAlive());
  }

  @Test
  public void testInterruptStopsCleaner() throws Exception {
    BlockingQueue<Thread> passes = new LinkedBlockingQueue<>();
    StandardSessionManager manager = new StandardSessionManager() {
      @Override
      public void backgroundProcess() {
        passes.offer(Thread.currentThread());
      }
    };
    manager.setBackgroundProcessorDelay(1);
    manager.getSession("active");
    Thread worker = passes.poll(5, TimeUnit.SECONDS);
    assertNotNull(worker);
    worker.interrupt();
    worker.join(3000);
    assertFalse(worker.isAlive());
    assertNotNull(manager.getSession("active", false));
  }

  @Test
  public void testAddWhileInterruptedCleanerIsExiting() throws Exception {
    BlockingQueue<Thread> passes = new LinkedBlockingQueue<>();
    CountDownLatch added = new CountDownLatch(1);
    StandardSessionManager manager = new StandardSessionManager() {
      @Override
      public void backgroundProcess() {
        passes.offer(Thread.currentThread());
        try {
          added.await();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
    };
    manager.setBackgroundProcessorDelay(1);
    manager.getSession("first");
    Thread first = passes.poll(5, TimeUnit.SECONDS);
    assertNotNull(first);
    manager.getSession("second");
    first.interrupt();
    added.countDown();
    first.join(3000);
    Thread replacement = passes.poll(5, TimeUnit.SECONDS);
    manager.getSession("first").invalidate();
    manager.getSession("second").invalidate();
    assertNotNull(replacement);
    assertNotSame(replacement, first);
  }
}
