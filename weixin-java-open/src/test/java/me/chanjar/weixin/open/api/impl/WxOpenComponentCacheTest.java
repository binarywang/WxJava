package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenService;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertNotSame;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;

public class WxOpenComponentCacheTest {
  private WxOpenComponentServiceImpl component() {
    WxOpenService service = mock(WxOpenService.class);
    when(service.getWxOpenConfigStorage()).thenReturn(new WxOpenInMemoryConfigStorage());
    return new WxOpenComponentServiceImpl(service);
  }

  @Test
  public void testComponentIsolation() {
    WxOpenComponentServiceImpl first = component();
    WxOpenComponentServiceImpl second = component();
    List<BiFunction<WxOpenComponentServiceImpl, String, Object>> getters = Arrays.asList(
      WxOpenComponentServiceImpl::getWxMpServiceByAppid,
      WxOpenComponentServiceImpl::getWxMaServiceByAppid,
      WxOpenComponentServiceImpl::getWxFastMaServiceByAppid,
      WxOpenComponentServiceImpl::getWxMinishopServiceByAppid);
    for (BiFunction<WxOpenComponentServiceImpl, String, Object> getter : getters) {
      Object service = getter.apply(first, "shared-app");
      assertSame(getter.apply(first, "shared-app"), service);
      assertNotSame(getter.apply(first, "other-app"), service);
      assertNotSame(getter.apply(second, "shared-app"), service);
    }
  }

  @Test
  public void testConcurrentFirstAccess() throws Exception {
    WxOpenComponentServiceImpl component = component();
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(2);
    try {
      Callable<Object> lookup = () -> {
        start.countDown();
        assertTrue(start.await(5, TimeUnit.SECONDS));
        return component.getWxMaServiceByAppid("concurrent-app");
      };
      Future<Object> first = pool.submit(lookup);
      Future<Object> second = pool.submit(lookup);
      assertSame(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
    } finally {
      pool.shutdownNow();
    }
  }
}
