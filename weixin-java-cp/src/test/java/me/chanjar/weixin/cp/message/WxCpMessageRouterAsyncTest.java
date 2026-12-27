package me.chanjar.weixin.cp.message;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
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

public class WxCpMessageRouterAsyncTest {
  @Test
  public void testAsyncSessionEndsWithoutWaitTask() throws InterruptedException {
    ThreadPoolExecutor worker = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
    try {
      StandardSessionManager sessions = org.mockito.Mockito.spy(new StandardSessionManager());
      InternalSession session = mock(InternalSession.class);
      when(session.isValid()).thenReturn(true);
      when(sessions.findSession("async-Cp")).thenReturn(session);
      WxCpService service = mock(WxCpService.class);
      when(service.getSessionManager()).thenReturn(sessions);
      WxCpMessageRouter router = new WxCpMessageRouter(service, worker);
      router.rule().async(true).handler((input, context, api, manager) -> {
        manager.getSession("async-Cp");
        throw new IllegalStateException("模拟异常");
      }).end();
      WxCpXmlMessage message = new WxCpXmlMessage();
      message.setFromUserName("async-Cp");
      router.route(message);
      worker.shutdown();
      Assert.assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS));
      Assert.assertEquals(worker.getCompletedTaskCount(), 1L);
      verify(session).endAccess();
    } finally {
      worker.shutdownNow();
    }
  }
}
