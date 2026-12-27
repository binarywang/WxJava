package me.chanjar.weixin.open.api.impl;

import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaLogisticsOpeningTest {
  @Test
  public void openLogisticsMessagePostsEmptyObject() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0}").when(api)
      .post("https://api.weixin.qq.com/cgi-bin/express/delivery/open_msg/open_openmsg", "{}");
    assertTrue(api.openLogisticsMessage().isSuccess());
  }

  @Test
  public void openLogisticsReturnPostsEmptyObject() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0}").when(api)
      .post("https://api.weixin.qq.com/cgi-bin/express/delivery/return/open_return", "{}");
    assertTrue(api.openLogisticsReturn().isSuccess());
  }

  @Test
  public void openLogisticsQueryPluginPostsEmptyObject() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0}").when(api)
      .post("https://api.weixin.qq.com/cgi-bin/express/delivery/open_msg/open_query_plugin", "{}");
    assertTrue(api.openLogisticsQueryPlugin().isSuccess());
  }
}
