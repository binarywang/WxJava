package me.chanjar.weixin.channel.message;

import me.chanjar.weixin.channel.api.WxChannelService;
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

public class WxChannelMessageRouterAsyncTest {
  @Test
  public void testAsyncSessionEndsWithoutWaitTask() throws InterruptedException {
    ThreadPoolExecutor worker = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
    try {
      StandardSessionManager sessions = org.mockito.Mockito.spy(new StandardSessionManager());
      InternalSession session = mock(InternalSession.class);
      when(session.isValid()).thenReturn(true);
      when(sessions.findSession("async-Channel")).thenReturn(session);
      WxChannelMessageRouter router = new WxChannelMessageRouter(worker);
      WxChannelMessageRouterRule<WxChannelMessage> rule = new WxChannelMessageRouterRule<>();
      rule.setMessageClass(WxChannelMessage.class);
      java.util.concurrent.atomic.AtomicBoolean handled = new java.util.concurrent.atomic.AtomicBoolean();
      rule.getHandlers().add((input, content, appId, context, manager) -> {
        manager.getSession("async-Channel");
        handled.set(true);
        return null;
      });
      router.getRules().add(rule);
      WxChannelService service = mock(WxChannelService.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
      when(service.getConfig().getMsgDataFormat()).thenReturn("JSON");
      WxChannelMessage message = new WxChannelMessage();
      message.setFromUser("async-Channel");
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
