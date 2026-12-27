package me.chanjar.weixin.common.util.http.apache;

import org.apache.http.conn.HttpClientConnectionManager;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.lang.ref.Reference;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class IdleConnectionMonitorTest {
  @DataProvider
  public Object[][] monitors() {
    return new Object[][]{{false}, {true}};
  }

  @Test(dataProvider = "monitors")
  public void testShutdownDoesNotCleanAgain(boolean dns) throws Exception {
    HttpClientConnectionManager manager = mock(HttpClientConnectionManager.class);
    Thread monitor = monitor(dns, manager);
    monitor.start();
    try {
      awaitWaiting(monitor);
      monitor.getClass().getMethod("shutdown").invoke(monitor);
      monitor.join(3000);
      assertFalse(monitor.isAlive());
      verify(manager, never()).closeExpiredConnections();
    } finally {
      monitor.interrupt();
    }
  }

  @Test(dataProvider = "monitors")
  public void testReleasedPoolStopsMonitor(boolean dns) throws Exception {
    HttpClientConnectionManager manager = mock(HttpClientConnectionManager.class);
    Thread monitor = monitor(dns, manager);
    monitor.start();
    try {
      awaitWaiting(monitor);
      monitor.getClass().getMethod("trigger").invoke(monitor);
      verify(manager, timeout(3000)).closeIdleConnections(1000, TimeUnit.MILLISECONDS);
      awaitWaiting(monitor);
      Field field = monitor.getClass().getDeclaredField("connMgr");
      field.setAccessible(true);
      ((Reference<?>) field.get(monitor)).clear();
      monitor.getClass().getMethod("trigger").invoke(monitor);
      monitor.join(3000);
      assertFalse(monitor.isAlive());
      verify(manager, never()).shutdown();
    } finally {
      monitor.interrupt();
    }
  }

  private Thread monitor(boolean dns, HttpClientConnectionManager manager) {
    return dns ? new ApacheHttpDnsClientBuilder.IdleConnectionMonitorThread(manager, 1000, 60000)
      : new DefaultApacheHttpClientBuilder.IdleConnectionMonitorThread(manager, 1000, 60000);
  }

  private void awaitWaiting(Thread thread) throws InterruptedException {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
    while (thread.getState() != Thread.State.TIMED_WAITING && System.nanoTime() < deadline) {
      Thread.sleep(5);
    }
    assertEquals(thread.getState(), Thread.State.TIMED_WAITING);
  }
}
