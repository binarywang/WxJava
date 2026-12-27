package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

public class WxMpServiceIpTest {
  @Test
  public void domainIpIsDistinctFromCallbackIp() throws Exception {
    WxMpServiceImpl service = new WxMpServiceImpl() {
      @Override
      public String get(WxMpApiUrl url, String queryParam) {
        assertEquals(url.getUrl(null), "https://api.weixin.qq.com/cgi-bin/get_api_domain_ip");
        assertNull(queryParam);
        return "{\"ip_list\":[\"192.0.2.1\",\"198.51.100.0/24\"]}";
      }
    };
    assertEquals(service.getApiDomainIp(), new String[]{"192.0.2.1", "198.51.100.0/24"});
  }
}
