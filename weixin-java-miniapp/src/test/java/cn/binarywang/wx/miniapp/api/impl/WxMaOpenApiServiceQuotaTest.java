package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxMaOpenApiServiceQuotaTest {
  @Test
  public void postsCgiPathAndChecksErrorCode() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.post("https://api.weixin.qq.com/cgi-bin/openapi/quota/clear",
      "{\"cgi_path\":\"/channels/ec/basics/info/get\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}", "{\"errcode\":45009,\"errmsg\":\"limit\"}");
    WxMaOpenApiServiceImpl api = new WxMaOpenApiServiceImpl(client);
    assertTrue(api.clearApiQuota("/channels/ec/basics/info/get"));
    try {
      api.clearApiQuota("/channels/ec/basics/info/get");
      fail("Expected quota error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 45009);
    }
  }
}
