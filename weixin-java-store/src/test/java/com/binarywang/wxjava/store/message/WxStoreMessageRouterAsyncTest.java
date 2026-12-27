package com.binarywang.wxjava.store.message;

import com.binarywang.wxjava.store.api.WxStoreService;
import me.chanjar.weixin.common.session.InternalSession;
import me.chanjar.weixin.common.session.StandardSessionManager;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WxStoreMessageRouterAsyncTest {
  @Test
  public void testAsyncSessionEndsWithoutWaitTask() throws InterruptedException {
    ThreadPoolExecutor worker = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
    try {
      StandardSessionManager sessions = org.mockito.Mockito.spy(new StandardSessionManager());
      InternalSession session = mock(InternalSession.class);
      when(session.isValid()).thenReturn(true);
      when(sessions.findSession("async-Store")).thenReturn(session);
      WxStoreMessageRouter router = new WxStoreMessageRouter(worker);
      WxStoreMessageRouterRule<WxStoreMessage> rule = new WxStoreMessageRouterRule<>();
      rule.setMessageClass(WxStoreMessage.class);
      java.util.concurrent.atomic.AtomicBoolean handled = new java.util.concurrent.atomic.AtomicBoolean();
      rule.getHandlers().add((input, content, appId, context, manager) -> {
        manager.getSession("async-Store");
        handled.set(true);
        return null;
      });
      router.getRules().add(rule);
      WxStoreService service = mock(WxStoreService.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
      when(service.getConfig().getMsgDataFormat()).thenReturn("JSON");
      WxStoreMessage message = new WxStoreMessage();
      message.setFromUser("async-Store");
      router.route(message, "{}", "app", new java.util.HashMap<>(), service, sessions);
      worker.shutdown();
      Assert.assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS));
      Assert.assertEquals(worker.getCompletedTaskCount(), 1L);
      Assert.assertTrue(handled.get());
      verify(session).endAccess();
    } finally {
      worker.shutdownNow();
    }
  }
}
