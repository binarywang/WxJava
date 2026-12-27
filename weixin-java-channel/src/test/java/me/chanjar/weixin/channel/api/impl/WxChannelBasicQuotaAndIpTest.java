package me.chanjar.weixin.channel.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

import java.util.Arrays;
import me.chanjar.weixin.channel.bean.base.ApiDomainIpResponse;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.testng.annotations.Test;

public class WxChannelBasicQuotaAndIpTest {
  @Test
  public void shouldPostCgiPathWhenClearingQuota() throws WxErrorException {
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimplePostRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/openapi/quota/clear");
        assertEquals(data, "{\"cgi_path\":\"/channels/ec/basics/info/get\"}");
        return (T) "{\"errcode\":0,\"errmsg\":\"ok\"}";
      }
    };

    WxChannelBaseResponse response = channelService.getBasicService().clearApiQuota("/channels/ec/basics/info/get");

    assertTrue(response.isSuccess());
    assertEquals(response.getErrMsg(), "ok");
  }

  @Test
  public void shouldGetIpListWithoutRequestBody() throws WxErrorException {
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimpleGetRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/get_api_domain_ip");
        assertNull(data);
        return (T) "{\"ip_list\":[\"192.0.2.1\",\"198.51.100.0/24\"]}";
      }
    };

    ApiDomainIpResponse response = channelService.getBasicService().getApiDomainIp();

    assertTrue(response.isSuccess());
    assertEquals(response.getIpList(), Arrays.asList("192.0.2.1", "198.51.100.0/24"));
  }
}
