package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

import java.util.Arrays;
import com.binarywang.wxjava.store.bean.base.ApiDomainIpResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import org.testng.annotations.Test;

public class WxStoreBasicServiceIpTest {
  @Test
  public void shouldGetIpListWithoutRequestBody() throws WxErrorException {
    WxStoreServiceImpl storeService = new WxStoreServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimpleGetRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/get_api_domain_ip");
        assertNull(data);
        return (T) "{\"ip_list\":[\"192.0.2.1\",\"198.51.100.0/24\"]}";
      }
    };

    ApiDomainIpResponse response = storeService.getBasicService().getApiDomainIp();

    assertTrue(response.isSuccess());
    assertEquals(response.getIpList(), Arrays.asList("192.0.2.1", "198.51.100.0/24"));
  }
}
