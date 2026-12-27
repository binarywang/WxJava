package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenWeDataLoginConfigTest {
  private static final String BASE = "https://api.weixin.qq.com/wedata/wedata_";
  private static final String TOKEN = "?access_token=test%2B%26";
  private static final String SET = BASE + "set_login_config" + TOKEN;

  private WxOpenComponentServiceImpl api(WxOpenService service) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.updateComponentAccessToken("test+&", 7200);
    when(service.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(service);
  }

  @Test
  public void usesComponentTokenInAccessTokenParameter() throws Exception {
    WxOpenService service = mock(WxOpenService.class);
    String url = BASE + "get_login_config" + TOKEN;
    when(service.post(url, "{}")).thenReturn("{\"errcode\":0,\"component_appid\":\"component\","
      + "\"component_nickname\":\"name\",\"recheck_url\":\"private\",\"appinfo\":[{\"appid\":\"app\"}]}");
    WxOpenWeDataLoginConfigResult result = api(service).getWeDataLoginConfig();
    assertTrue(result.isSuccess());
    assertEquals(result.getComponentAppId(), "component");
    assertEquals(result.getAppInfo().get(0).getAppId(), "app");
    assertEquals(result.getRecheckUrl(), "private");
    assertFalse(result.toString().contains("private"));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(url));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(SET));
  }

  @Test
  public void sendsOneSettingAtATimeIncludingExplicitRemoval() throws Exception {
    WxOpenService service = mock(WxOpenService.class);
    WxOpenComponentServiceImpl api = api(service);
    when(service.post(eq(SET), anyString())).thenReturn("{\"errcode\":0}");
    assertTrue(api.setWeDataRecheckUrl("https://example.org/auth").isSuccess());
    assertTrue(api.setWeDataRecheckUrl("").isSuccess());
    assertTrue(api.setWeDataAssociatedApps(Arrays.asList("one", "two")).isSuccess());
    assertTrue(api.setWeDataAssociatedApps(Collections.emptyList()).isSuccess());
    verify(service).post(SET, "{\"set_type\":1,\"recheck_url\":\"https://example.org/auth\"}");
    verify(service).post(SET, "{\"set_type\":1,\"recheck_url\":\"\"}");
    verify(service).post(SET, "{\"set_type\":2,\"associate_appid\":[\"one\",\"two\"]}");
    verify(service).post(SET, "{\"set_type\":2,\"associate_appid\":[]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsSixAssociatedApps() throws Exception {
    api(mock(WxOpenService.class)).setWeDataAssociatedApps(Arrays.asList("1", "2", "3", "4", "5", "6"));
  }
}
