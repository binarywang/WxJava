package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPluginOpenPidResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxMaUserIdentityTest {

  @Test
  public void exchangesPluginLoginCodeOnce() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/getpluginopenpid";
    when(service.post(url, "{\"code\":\"plugin-code\"}"))
      .thenReturn("{\"errcode\":0,\"openpid\":\"plugin-user\"}")
      .thenReturn("{\"errcode\":40029,\"errmsg\":\"invalid code\"}");
    WxMaUserServiceImpl users = new WxMaUserServiceImpl(service);
    WxMaPluginOpenPidResult result = users.getPluginOpenPid("plugin-code");
    assertEquals(result.getOpenPid(), "plugin-user");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
    try {
      users.getPluginOpenPid("plugin-code");
      fail("Expected expired code");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40029);
    }
  }
}
