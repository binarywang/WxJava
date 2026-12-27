package me.chanjar.weixin.channel.message;

import org.testng.annotations.Test;

import static me.chanjar.weixin.common.test.RouterPoolAssertions.assertIdleRecovery;

public class WxChannelMessageRouterIdleTest {
  @Test
  public void testDefaultWorkerRetiresAndRestarts() throws Exception {
    WxChannelMessageRouter router = new WxChannelMessageRouter();
    assertIdleRecovery(router);
  }
}
