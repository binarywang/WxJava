package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.api.WxOpenMaTcbService;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUseCloudAccessTokenResult;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * 开放平台代授权小程序云开发接口单元测试.
 */
public class WxOpenMaTcbServiceImplTest {
  private static final String USE_TOKEN_URL = "https://api.weixin.qq.com/tcb/usecloudaccesstoken";

  @Test
  public void testGetAndSetCloudAccessTokenConfig() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"open\":true,\"api_whitelist\":[\"/*\"],\"version\":2}")
      .when(maService).post(USE_TOKEN_URL, "{\"action\":\"get\",\"env\":\"myttest-8gu57so0bd9f9e8a\"}");
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"open\":false}")
      .when(maService).post(USE_TOKEN_URL,
        "{\"action\":\"set\",\"open\":false,\"env\":\"myttest-8gu57so0bd9f9e8a\",\"api_whitelist\":[\"/*\"],\"version\":6}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenMaTcbUseCloudAccessTokenResult getResult = tcbService.getCloudAccessTokenConfig("myttest-8gu57so0bd9f9e8a");
    assertTrue(getResult.isSuccess());
    assertEquals(getResult.getOpen(), Boolean.TRUE);
    assertEquals(getResult.getApiWhitelist(), Collections.singletonList("/*"));
    assertEquals(getResult.getVersion(), Long.valueOf(2L));

    WxOpenMaTcbUseCloudAccessTokenResult setResult = tcbService.setCloudAccessTokenConfig(
      "myttest-8gu57so0bd9f9e8a", false, Collections.singletonList("/*"), 6L);
    assertTrue(setResult.isSuccess());
    assertFalse(setResult.getOpen());

    verify(maService).post(USE_TOKEN_URL, "{\"action\":\"get\",\"env\":\"myttest-8gu57so0bd9f9e8a\"}");
    verify(maService).post(USE_TOKEN_URL,
      "{\"action\":\"set\",\"open\":false,\"env\":\"myttest-8gu57so0bd9f9e8a\",\"api_whitelist\":[\"/*\"],\"version\":6}");
    assertTrue(WxOpenMaService.class.getMethod("getTcbService").isDefault());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetRejectsBlankEnv() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class)).getCloudAccessTokenConfig(" ");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSetRejectsBlankWhitelistItem() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class))
      .setCloudAccessTokenConfig("env-1", true, Collections.singletonList(" "), 1L);
  }
}
