package me.chanjar.weixin.cp.tp.message;

import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static me.chanjar.weixin.common.test.RouterPoolAssertions.assertIdleRecovery;

public class WxCpTpMessageRouterIdleTest {
  @Test
  public void testDefaultWorkerRetiresAndRestarts() throws Exception {
    WxCpTpMessageRouter router = new WxCpTpMessageRouter(mock(WxCpTpService.class));
    assertIdleRecovery(router);
  }
}
