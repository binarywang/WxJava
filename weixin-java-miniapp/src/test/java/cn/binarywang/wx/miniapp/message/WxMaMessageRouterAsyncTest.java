package cn.binarywang.wx.miniapp.message;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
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

public class WxMaMessageRouterAsyncTest {
  @Test
  public void testAsyncSessionEndsWithoutWaitTask() throws Exception {
    ThreadPoolExecutor worker = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
    try {
      StandardSessionManager sessions = org.mockito.Mockito.spy(new StandardSessionManager());
      InternalSession session = mock(InternalSession.class);
      when(session.isValid()).thenReturn(true);
      when(sessions.findSession("async-Ma")).thenReturn(session);
      WxMaService service = mock(WxMaService.class);
      WxMaConfig config = mock(WxMaConfig.class);
      when(service.getWxMaConfig()).thenReturn(config);
      when(config.getAppid()).thenReturn("test-app");
      when(service.switchoverTo("test-app")).thenAnswer(invocation -> {
        WxMaConfigHolder.set("test-app");
        return service;
      });
      WxMaMessageRouter router = new WxMaMessageRouter(service, worker);
      router.setSessionManager(sessions);
      router.rule().async(true).handler((input, context, api, manager) -> {
        manager.getSession("async-Ma");
        throw new IllegalStateException("模拟异常");
      }).end();
      WxMaMessage message = new WxMaMessage();
      message.setFromUser("async-Ma");
      router.route(message);
      java.util.concurrent.Future<String> account = worker.submit(WxMaConfigHolder::get);
      worker.shutdown();
      Assert.assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS));
      Assert.assertEquals(worker.getCompletedTaskCount(), 2L);
      Assert.assertEquals(account.get(), "default");
      verify(service).switchoverTo("test-app");
      verify(session).endAccess();
    } finally {
      worker.shutdownNow();
    }
  }
}
