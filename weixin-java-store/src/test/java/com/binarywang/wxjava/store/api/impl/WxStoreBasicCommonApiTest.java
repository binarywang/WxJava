package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreBasicService;
import com.binarywang.wxjava.store.bean.base.ApiDomainIpResponse;
import com.binarywang.wxjava.store.bean.base.ApiQuotaResponse;
import com.binarywang.wxjava.store.bean.base.CallbackCheckResponse;
import com.binarywang.wxjava.store.bean.base.RidInfoResponse;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 微信小店通用 API 管理与网络检测接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreBasicCommonApiTest extends WxStoreJsonRequestTestSupport {

  @Test
  @SuppressWarnings("unchecked")
  public void testGetApiQuotaSuccessValidationAndSanitize() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"quota\":{\"daily_limit\":10000,\"used\":12,\"remain\":9988},"
      + "\"rate_limit\":{\"call_count\":100,\"refresh_second\":60},"
      + "\"component_rate_limit\":{\"call_count\":200,\"refresh_second\":60}"
      + "}";

    ApiQuotaResponse res = service.getBasicService().getApiQuota("/channels/ec/basics/info/get");
    verifyPost("/cgi-bin/openapi/quota/get", "{\"cgi_path\":\"/channels/ec/basics/info/get\"}");
    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getQuota().getDailyLimit(), Long.valueOf(10000L));
    Assert.assertEquals(res.getQuota().getUsed(), Long.valueOf(12L));
    Assert.assertEquals(res.getQuota().getRemain(), Long.valueOf(9988L));
    Assert.assertEquals(res.getRateLimit().getCallCount(), Long.valueOf(100L));
    Assert.assertEquals(res.getComponentRateLimit().getRefreshSecond(), Long.valueOf(60L));

    WxStoreBasicService basicService = service.getBasicService();
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getApiQuota(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getApiQuota("channels/ec/info"));
    Assert.assertThrows(IllegalArgumentException.class,
      () -> basicService.getApiQuota("https://api.weixin.qq.com/cgi-bin/get_api_domain_ip"));
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getApiQuota("/cgi-bin/x?a=1"));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Basics.GET_API_QUOTA), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(76021)
        .errorMsg("fail access_token=secret-quota-tok")
        .build()));

    WxStoreBasicServiceImpl impl = new WxStoreBasicServiceImpl(mockService);
    try {
      impl.getApiQuota("/channels/ec/basics/info/get");
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-quota-tok"));
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testGetRidInfoSuccessToStringValidationAndSanitize() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"request\":{"
      + "\"invoke_time\":1635156704,\"cost_in_ms\":30,"
      + "\"request_url\":\"access_token=secret_req_token\","
      + "\"request_body\":\"{\\\"k\\\":\\\"secret_body\\\"}\","
      + "\"response_body\":\"{\\\"errcode\\\":45009}\","
      + "\"client_ip\":\"113.10.70.51\""
      + "}"
      + "}";

    RidInfoResponse res = service.getBasicService().getRidInfo("61725984-6126f6f9-040f19c4");
    verifyPost("/cgi-bin/openapi/rid/get", "{\"rid\":\"61725984-6126f6f9-040f19c4\"}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertNotNull(res.getRequest());
    Assert.assertEquals(res.getRequest().getInvokeTime(), Long.valueOf(1635156704L));
    Assert.assertEquals(res.getRequest().getCostInMs(), Long.valueOf(30L));
    Assert.assertEquals(res.getRequest().getClientIp(), "113.10.70.51");
    Assert.assertFalse(res.getRequest().toString().contains("secret_req_token"));
    Assert.assertFalse(res.getRequest().toString().contains("secret_body"));

    WxStoreBasicService basicService = service.getBasicService();
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getRidInfo(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getRidInfo(" "));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Basics.GET_RID_INFO), any(String.class)))
      .thenThrow(new RuntimeException("fail access_token=secret-rid-tok"));

    WxStoreBasicServiceImpl impl = new WxStoreBasicServiceImpl(mockService);
    try {
      impl.getRidInfo("rid-1");
      Assert.fail("预期抛出RuntimeException");
    } catch (RuntimeException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-rid-tok"));
    }
  }

  @Test
  public void testClearQuotaSuccessAndValidation() throws Exception {
    response = SUCCESS;
    ((com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl) service.getConfig())
      .setAppid("wx448f04719cd48f69");
    WxStoreBaseResponse res = service.getBasicService().clearQuota();
    Assert.assertTrue(res.isSuccess());
    verifyPost("/cgi-bin/clear_quota", "{\"appid\":\"wx448f04719cd48f69\"}");

    Assert.assertThrows(IllegalArgumentException.class, () -> service.getBasicService().clearQuota(" "));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testClearQuotaByAppSecretWithoutTokenAndSanitize() throws Exception {
    final AtomicReference<String> capturedUri = new AtomicReference<>();
    final AtomicReference<String> capturedBody = new AtomicReference<>();
    com.sun.net.httpserver.HttpServer localServer =
      com.sun.net.httpserver.HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    localServer.createContext("/", exchange -> {
      try {
        capturedUri.set(exchange.getRequestMethod() + " " + exchange.getRequestURI());
        byte[] reqBytes = org.apache.commons.io.IOUtils.toByteArray(exchange.getRequestBody());
        capturedBody.set(new String(reqBytes, StandardCharsets.UTF_8));
        byte[] resp = "{\"errcode\":0,\"errmsg\":\"ok\"}".getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, resp.length);
        exchange.getResponseBody().write(resp);
      } finally {
        exchange.close();
      }
    });
    localServer.start();

    try {
      com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl cfg =
        new com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl();
      cfg.setApiHostUrl("http://127.0.0.1:" + localServer.getAddress().getPort());
      cfg.setAppid("wx888888888888");
      cfg.setSecret("my_secret_credential_123");
      WxStoreServiceImpl localService = new WxStoreServiceImpl();
      localService.setConfig(cfg);
      try {
        WxStoreBaseResponse res = localService.getBasicService().clearQuotaByAppSecret();
        Assert.assertTrue(res.isSuccess());
        Assert.assertEquals(capturedUri.get(), "POST /cgi-bin/clear_quota/v2");
        Assert.assertEquals(capturedBody.get(),
          "{\"appid\":\"wx888888888888\",\"appsecret\":\"my_secret_credential_123\"}");
      } finally {
        if (localService.getRequestHttpClient() != null) {
          localService.getRequestHttpClient().close();
        }
      }
    } finally {
      localServer.stop(0);
    }

    Assert.assertThrows(IllegalArgumentException.class,
      () -> service.getBasicService().clearQuotaByAppSecret("wx1", " "));
    Assert.assertThrows(IllegalArgumentException.class,
      () -> service.getBasicService().clearQuotaByAppSecret(" ", "sec"));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.postWithoutTokenSensitive(any(String.class), any(String.class), any(Class.class)))
      .thenThrow(new WxErrorException(me.chanjar.weixin.common.error.WxError.builder()
        .errorCode(40013).errorMsg("invalid").build()));
    WxStoreBasicServiceImpl impl = new WxStoreBasicServiceImpl(mockService);
    Assert.assertThrows(WxErrorException.class, () -> impl.clearQuotaByAppSecret("wx1", "sec1"));
  }

  @Test
  public void testCallbackCheckSuccessAndValidation() throws Exception {
    response = "{"
      + "\"dns\":[{\"ip\":\"111.161.64.40\",\"real_operator\":\"UNICOM\"}],"
      + "\"ping\":[{\"ip\":\"111.161.64.40\",\"from_operator\":\"UNICOM\",\"package_loss\":\"0%\",\"time\":\"23.079ms\"}]"
      + "}";

    CallbackCheckResponse res = service.getBasicService().checkCallback("all", "DEFAULT");
    verifyPost("/cgi-bin/callback/check", "{\"action\":\"all\",\"check_operator\":\"DEFAULT\"}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getDns().size(), 1);
    Assert.assertEquals(res.getDns().get(0).getIp(), "111.161.64.40");
    Assert.assertEquals(res.getDns().get(0).getRealOperator(), "UNICOM");
    Assert.assertEquals(res.getPing().size(), 1);
    Assert.assertEquals(res.getPing().get(0).getPackageLoss(), "0%");
    Assert.assertEquals(res.getPing().get(0).getTime(), "23.079ms");

    WxStoreBasicService basicService = service.getBasicService();
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.checkCallback(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.checkCallback("invalid", "DEFAULT"));
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.checkCallback("all", "UNKNOWN"));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testGetCallbackIpSuccessAndSanitize() throws Exception {
    WxStoreServiceImpl localService = new WxStoreServiceImpl() {
      @Override
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        Assert.assertTrue(executor instanceof me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor);
        Assert.assertEquals(uri, WxStoreApiUrlConstants.Basics.GET_CALLBACK_IP);
        Assert.assertNull(data);
        return (T) "{\"ip_list\":[\"106.55.206.146\",\"106.55.206.211\"]}";
      }
    };

    ApiDomainIpResponse res = localService.getBasicService().getCallbackIp();
    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getIpList(), java.util.Arrays.asList("106.55.206.146", "106.55.206.211"));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Basics.GET_CALLBACK_IP), org.mockito.ArgumentMatchers.isNull()))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40013)
        .errorMsg("fail access_token=secret-cbip-tok")
        .build()));

    WxStoreBasicServiceImpl impl = new WxStoreBasicServiceImpl(mockService);
    try {
      impl.getCallbackIp();
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-cbip-tok"));
    }
  }
}
