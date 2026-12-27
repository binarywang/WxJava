package me.chanjar.weixin.cp.tp.message;

import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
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

public class WxCpTpMessageRouterAsyncTest {
  @Test
  public void testAsyncSessionEndsWithoutWaitTask() throws InterruptedException {
    ThreadPoolExecutor worker = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
    try {
      StandardSessionManager sessions = org.mockito.Mockito.spy(new StandardSessionManager());
      InternalSession session = mock(InternalSession.class);
      when(session.isValid()).thenReturn(true);
      when(sessions.findSession("async-CpTp")).thenReturn(session);
      WxCpTpService service = mock(WxCpTpService.class);
      when(service.getSessionManager()).thenReturn(sessions);
      WxCpTpMessageRouter router = new WxCpTpMessageRouter(service, worker);
      router.rule().async(true).handler((input, context, api, manager) -> {
        manager.getSession("async-CpTp");
        throw new IllegalStateException("模拟异常");
      }).end();
      WxCpTpXmlMessage message = new WxCpTpXmlMessage();
      message.setSuiteId("async-CpTp");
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
