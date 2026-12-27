package cn.binarywang.wx.miniapp.message;

import org.testng.annotations.Test;

import static me.chanjar.weixin.common.test.RouterPoolAssertions.assertIdleRecovery;

public class WxMaMessageRouterIdleTest {
  @Test
  public void testDefaultWorkerRetiresAndRestarts() throws Exception {
    WxMaMessageRouter router = new WxMaMessageRouter(null);
    assertIdleRecovery(router);
  }
}
