package me.chanjar.weixin.cp.message;

import me.chanjar.weixin.cp.api.WxCpService;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static me.chanjar.weixin.common.test.RouterPoolAssertions.assertIdleRecovery;

public class WxCpMessageRouterIdleTest {
  @Test
  public void testDefaultWorkerRetiresAndRestarts() throws Exception {
    WxCpMessageRouter router = new WxCpMessageRouter(mock(WxCpService.class));
    assertIdleRecovery(router);
  }
}
