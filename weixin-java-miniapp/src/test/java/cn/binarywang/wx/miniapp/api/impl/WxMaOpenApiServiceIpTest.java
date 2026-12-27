package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaOpenApiServiceIpTest {
  private static final String URL = "https://api.weixin.qq.com/cgi-bin/get_api_domain_ip";

  @Test
  public void acceptsIpListWithAndWithoutErrorCode() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.get(URL, null)).thenReturn("{\"ip_list\":[\"192.0.2.1\",\"198.51.100.0/24\"]}",
      "{\"errcode\":0,\"ip_list\":[]}");
    WxMaOpenApiServiceImpl api = new WxMaOpenApiServiceImpl(client);
    assertEquals(api.getApiDomainIp(), new String[]{"192.0.2.1", "198.51.100.0/24"});
    assertEquals(api.getApiDomainIp().length, 0);
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void rejectsErrorResponse() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.get(URL, null)).thenReturn("{\"errcode\":40013,\"errmsg\":\"test\"}");
    new WxMaOpenApiServiceImpl(client).getApiDomainIp();
  }
}
