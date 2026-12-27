package me.chanjar.weixin.mp.api;

import org.testng.annotations.Test;

import static me.chanjar.weixin.common.test.RouterPoolAssertions.assertIdleRecovery;

public class WxMpMessageRouterIdleTest {
  @Test
  public void testDefaultWorkerRetiresAndRestarts() throws Exception {
    WxMpMessageRouter router = new WxMpMessageRouter(null);
    assertIdleRecovery(router);
  }
}
