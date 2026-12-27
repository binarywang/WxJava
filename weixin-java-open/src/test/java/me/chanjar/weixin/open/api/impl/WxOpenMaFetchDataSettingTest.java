package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.bean.ma.WxOpenMaFetchSource;
import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaFetchDataSettingTest {
  private static final String URL = "https://api.weixin.qq.com/wxa/fetchdatasetting";

  @Test
  public void readsBothSources() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"is_pre_fetch_open\":true,\"pre_fetch_type\":1,\"pre_env\":\"env\","
      + "\"pre_function_name\":\"login\",\"is_period_fetch_open\":false,\"period_fetch_type\":0,"
      + "\"period_fetch_url\":\"https://example.org\"}").when(api).post(URL, "{\"action\":\"get\"}");
    WxOpenMaFetchDataSettingResult data = api.getFetchDataSetting();
    assertEquals(data.getIsPreFetchOpen(), Boolean.TRUE);
    assertEquals(data.getPreEnv(), "env");
    assertEquals(data.getPreFunctionName(), "login");
    assertEquals(data.getIsPeriodFetchOpen(), Boolean.FALSE);
    assertEquals(data.getPeriodFetchType(), Integer.valueOf(0));
    assertEquals(data.getPeriodFetchUrl(), "https://example.org");
    assertTrue(api.isSensitiveRequest(URL));
  }

  @Test
  public void sendsOnlyFieldsForChosenSourceAndMode() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0}").when(api).post(URL, "{\"action\":\"set_pre_fetch\","
      + "\"is_pre_fetch_open\":false,\"pre_fetch_type\":0,\"pre_fetch_url\":\"https://example.org\"}");
    doReturn("{\"errcode\":0}").when(api).post(URL, "{\"action\":\"set_period_fetch\","
      + "\"is_period_fetch_open\":true,\"period_fetch_type\":1,\"period_env\":\"env\",\"period_function_name\":\"login\"}");
    assertTrue(api.setPreFetch(false, WxOpenMaFetchSource.server("https://example.org")).isSuccess());
    assertTrue(api.setPeriodFetch(true, WxOpenMaFetchSource.cloudFunction("env", "login")).isSuccess());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresCloudFunctionName() {
    WxOpenMaFetchSource.cloudFunction("env", " ");
  }
}
