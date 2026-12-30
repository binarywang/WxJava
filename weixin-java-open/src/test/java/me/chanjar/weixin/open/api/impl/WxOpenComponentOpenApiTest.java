package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenApiQuotaResult;
import me.chanjar.weixin.open.bean.result.WxOpenApiRidInfoResult;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台第三方平台 OpenAPI 额度管理与 RID 查询接口单元测试.
 */
public class WxOpenComponentOpenApiTest {
  private static final String TOKEN_PARAM = "?access_token=component-token";

  private WxOpenComponentServiceImpl createService(WxOpenService openService) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.setComponentAppId("wxcomponent123");
    storage.updateComponentAccessToken("component-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(openService);
  }

  @Test
  public void testClearQuota() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl service = createService(openService);

    String url = WxOpenComponentService.API_CLEAR_QUOTA_URL + TOKEN_PARAM;
    when(openService.post(url, "{\"appid\":\"wxcomponent123\"}")).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(openService.post(url, "{\"appid\":\"wxauthorizer456\"}")).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenResult selfResult = service.clearQuota();
    assertTrue(selfResult.isSuccess());
    verify(openService).post(url, "{\"appid\":\"wxcomponent123\"}");

    WxOpenResult otherResult = service.clearQuota("wxauthorizer456");
    assertTrue(otherResult.isSuccess());
    verify(openService).post(url, "{\"appid\":\"wxauthorizer456\"}");

    assertTrue(WxOpenComponentService.class.getMethod("clearQuota").isDefault());
    assertTrue(WxOpenComponentService.class.getMethod("clearQuota", String.class).isDefault());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testClearQuotaRejectsBlankAppId() throws Exception {
    createService(mock(WxOpenService.class)).clearQuota(" ");
  }

  @Test
  public void testGetApiQuota() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl service = createService(openService);

    String url = WxOpenComponentService.API_OPENAPI_QUOTA_GET + TOKEN_PARAM;
    String json = "{"
      + "\"errcode\":0,"
      + "\"errmsg\":\"ok\","
      + "\"quota\":{\"daily_limit\":5000,\"used\":12,\"remain\":4988},"
      + "\"rate_limit\":{\"call_count\":100,\"refresh_second\":60},"
      + "\"component_rate_limit\":{\"call_count\":200,\"refresh_second\":60}"
      + "}";
    when(openService.post(url, "{\"cgi_path\":\"/wxa/gettemplatedraftlist\"}")).thenReturn(json);

    WxOpenApiQuotaResult result = service.getApiQuota("/wxa/gettemplatedraftlist");
    assertTrue(result.isSuccess());
    assertNotNull(result.getQuota());
    assertEquals(result.getQuota().getDailyLimit(), Long.valueOf(5000L));
    assertEquals(result.getQuota().getUsed(), Long.valueOf(12L));
    assertEquals(result.getQuota().getRemain(), Long.valueOf(4988L));
    assertNotNull(result.getRateLimit());
    assertEquals(result.getRateLimit().getCallCount(), Long.valueOf(100L));
    assertEquals(result.getRateLimit().getRefreshSecond(), Long.valueOf(60L));
    assertNotNull(result.getComponentRateLimit());
    assertEquals(result.getComponentRateLimit().getCallCount(), Long.valueOf(200L));
    assertEquals(result.getComponentRateLimit().getRefreshSecond(), Long.valueOf(60L));
    verify(openService).post(url, "{\"cgi_path\":\"/wxa/gettemplatedraftlist\"}");
    assertTrue(WxOpenComponentService.class.getMethod("getApiQuota", String.class).isDefault());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetApiQuotaRejectsBlankPath() throws Exception {
    createService(mock(WxOpenService.class)).getApiQuota(" ");
  }

  @Test
  public void testGetRidInfoAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl service = createService(openService);

    String url = WxOpenComponentService.API_OPENAPI_RID_GET + TOKEN_PARAM;
    String json = "{"
      + "\"errcode\":0,"
      + "\"errmsg\":\"ok\","
      + "\"request\":{"
      + "\"invoke_time\":1635156704,"
      + "\"cost_in_ms\":30,"
      + "\"request_url\":\"access_token=secret-access-token\","
      + "\"request_body\":\"secret-req-body\","
      + "\"response_body\":\"secret-resp-body\","
      + "\"client_ip\":\"113.10.70.51\""
      + "}"
      + "}";
    when(openService.post(url, "{\"rid\":\"61725984-6126f6f9-040f19c4\"}"))
      .thenReturn(json)
      .thenThrow(new WxErrorException(new WxError(76001, "rid not found secret-rid-detail")))
      .thenThrow(new WxRuntimeException("network error secret-rid-transport"));

    WxOpenApiRidInfoResult result = service.getRidInfo("61725984-6126f6f9-040f19c4");
    assertTrue(result.isSuccess());
    assertNotNull(result.getRequest());
    assertEquals(result.getRequest().getInvokeTime(), Long.valueOf(1635156704L));
    assertEquals(result.getRequest().getCostInMs(), Long.valueOf(30L));
    assertEquals(result.getRequest().getRequestUrl(), "access_token=secret-access-token");
    assertEquals(result.getRequest().getRequestBody(), "secret-req-body");
    assertEquals(result.getRequest().getResponseBody(), "secret-resp-body");
    assertEquals(result.getRequest().getClientIp(), "113.10.70.51");

    String str = result.toString();
    assertFalse(str.contains("secret-access-token"));
    assertFalse(str.contains("secret-req-body"));
    assertFalse(str.contains("secret-resp-body"));
    assertFalse(str.contains("113.10.70.51"));
    assertTrue(str.contains("1635156704"));
    assertTrue(WxOpenComponentService.class.getMethod("getRidInfo", String.class).isDefault());

    try {
      service.getRidInfo("61725984-6126f6f9-040f19c4");
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 76001);
      assertFalse(e.getMessage().contains("secret-rid-detail"));
      assertNull(e.getCause());
    }

    try {
      service.getRidInfo("61725984-6126f6f9-040f19c4");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-rid-transport"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetRidInfoRejectsBlankRid() throws Exception {
    createService(mock(WxOpenService.class)).getRidInfo(" ");
  }

  @Test
  public void testSensitiveRequestMatching() {
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.API_OPENAPI_RID_GET));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentService.API_OPENAPI_RID_GET + TOKEN_PARAM));
    assertFalse(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentService.API_OPENAPI_QUOTA_GET + TOKEN_PARAM));

    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxMaApiUrlConstants.OpenApi.GET_RID_INFO));
    assertTrue(maService.isSensitiveRequest(WxMaApiUrlConstants.OpenApi.GET_RID_INFO + TOKEN_PARAM));
  }
}
