package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.testng.annotations.Test;

public class WxStoreBasicServiceQuotaTest {
  @Test
  public void shouldPostCgiPathWhenClearingQuota() throws WxErrorException {
    WxStoreServiceImpl storeService = new WxStoreServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimplePostRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/openapi/quota/clear");
        assertEquals(data, "{\"cgi_path\":\"/channels/ec/basics/info/get\"}");
        return (T) "{\"errcode\":0,\"errmsg\":\"ok\"}";
      }
    };

    WxStoreBaseResponse response = storeService.getBasicService().clearApiQuota("/channels/ec/basics/info/get");

    assertTrue(response.isSuccess());
    assertEquals(response.getErrMsg(), "ok");
  }
}
