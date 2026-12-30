package me.chanjar.weixin.channel.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import me.chanjar.weixin.channel.bean.base.ApiDomainIpResponse;
import me.chanjar.weixin.channel.bean.base.ApiQuotaResponse;
import me.chanjar.weixin.channel.bean.base.CallbackCheckResponse;
import me.chanjar.weixin.channel.bean.base.CallbackIpResponse;
import me.chanjar.weixin.channel.bean.base.RidInfoResponse;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;
import me.chanjar.weixin.channel.config.impl.WxChannelDefaultConfigImpl;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import me.chanjar.weixin.common.util.json.GsonParser;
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

  @Test
  public void shouldGetApiQuota() throws WxErrorException {
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimplePostRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/openapi/quota/get");
        assertEquals(data, "{\"cgi_path\":\"/channels/ec/basics/info/get\"}");
        return (T) ("{\"errcode\":0,\"errmsg\":\"ok\","
          + "\"quota\":{\"daily_limit\":1000,\"used\":5,\"remain\":995},"
          + "\"rate_limit\":{\"call_count\":60,\"refresh_second\":60},"
          + "\"component_rate_limit\":{\"call_count\":30,\"refresh_second\":60}}");
      }
    };

    ApiQuotaResponse response = channelService.getBasicService().getApiQuota("/channels/ec/basics/info/get");
    assertTrue(response.isSuccess());
    assertEquals(response.getQuota().getDailyLimit(), Long.valueOf(1000L));
    assertEquals(response.getQuota().getUsed(), Long.valueOf(5L));
    assertEquals(response.getQuota().getRemain(), Long.valueOf(995L));
    assertEquals(response.getRateLimit().getCallCount(), Long.valueOf(60L));
    assertEquals(response.getComponentRateLimit().getRefreshSecond(), Long.valueOf(60L));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidCgiPathForGetApiQuota() throws WxErrorException {
    new WxChannelServiceImpl().getBasicService().getApiQuota("channels/ec/basics/info/get");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectQueryOrDomainInCgiPathForGetApiQuota() throws WxErrorException {
    new WxChannelServiceImpl().getBasicService().getApiQuota("https://api.weixin.qq.com/cgi-bin/getcallbackip?a=1");
  }

  @Test
  public void shouldClearQuotaUsingConfigAppId() throws WxErrorException {
    WxChannelDefaultConfigImpl config = new WxChannelDefaultConfigImpl();
    config.setAppid("wx448f04719cd48f69");
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimplePostRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/clear_quota");
        assertEquals(data, "{\"appid\":\"wx448f04719cd48f69\"}");
        return (T) "{\"errcode\":0,\"errmsg\":\"ok\"}";
      }
    };
    channelService.setConfig(config);

    WxChannelBaseResponse response = channelService.getBasicService().clearQuota();
    assertTrue(response.isSuccess());
  }

  @Test
  public void shouldClearQuotaByAppSecretWithoutAccessTokenAndSanitizeError() throws Exception {
    final AtomicReference<String> capturedQuery = new AtomicReference<>();
    final AtomicReference<String> capturedBody = new AtomicReference<>();
    final AtomicReference<String> mode = new AtomicReference<>("OK");

    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/clear_quota/v2", exchange -> {
      try {
        capturedQuery.set(exchange.getRequestURI().getRawQuery());
        byte[] buf = new byte[4096];
        int len = exchange.getRequestBody().read(buf);
        capturedBody.set(len > 0 ? new String(buf, 0, len, StandardCharsets.UTF_8) : "");
        byte[] respBytes = ("OK".equals(mode.get())
          ? "{\"errcode\":0,\"errmsg\":\"ok\"}"
          : "{\"errcode\":48006,\"errmsg\":\"forbid secret=CH_SUPER_SECRET\"}").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(200, respBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
          os.write(respBytes);
        }
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    });
    server.start();
    try {
      WxChannelDefaultConfigImpl config = new WxChannelDefaultConfigImpl();
      config.setAppid("wx888888888888");
      config.setSecret("CH_SUPER_SECRET");
      config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());

      WxChannelServiceHttpClientImpl service = new WxChannelServiceHttpClientImpl();
      service.setConfig(config);

      WxChannelBaseResponse response = service.getBasicService().clearQuotaByAppSecret();
      assertTrue(response.isSuccess());
      assertNull(capturedQuery.get());
      JsonObject sent = GsonParser.parse(capturedBody.get());
      assertEquals(sent.get("appid").getAsString(), "wx888888888888");
      assertEquals(sent.get("appsecret").getAsString(), "CH_SUPER_SECRET");

      mode.set("ERR");
      try {
        service.getBasicService().clearQuotaByAppSecret("wx888888888888", "CH_SUPER_SECRET");
        fail("预期抛出脱敏异常");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorCode(), 48006);
        assertFalse(e.getMessage().contains("CH_SUPER_SECRET"));
      }
    } finally {
      server.stop(0);
    }
  }

  @Test
  public void shouldGetRidInfoAndMaskSensitiveToStringAndError() throws WxErrorException {
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimplePostRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/openapi/rid/get");
        assertEquals(data, "{\"rid\":\"61725984-6126f6f9-040f19c4\"}");
        return (T) ("{\"errcode\":0,\"errmsg\":\"ok\",\"request\":{"
          + "\"invoke_time\":1635156704,\"cost_in_ms\":30,"
          + "\"request_url\":\"access_token=SECRET_ACCESS_TOKEN\","
          + "\"request_body\":\"{\\\"secret\\\":\\\"RAW_BODY\\\"}\","
          + "\"response_body\":\"{\\\"errcode\\\":45009}\","
          + "\"client_ip\":\"192.0.2.10\"}}");
      }
    };

    RidInfoResponse response = channelService.getBasicService().getRidInfo("61725984-6126f6f9-040f19c4");
    assertTrue(response.isSuccess());
    assertNotNull(response.getRequest());
    assertEquals(response.getRequest().getInvokeTime(), Long.valueOf(1635156704L));
    assertEquals(response.getRequest().getCostInMs(), Long.valueOf(30L));
    assertEquals(response.getRequest().getClientIp(), "192.0.2.10");
    assertFalse(response.toString().contains("SECRET_ACCESS_TOKEN"));
    assertFalse(response.getRequest().toString().contains("RAW_BODY"));

    WxChannelServiceImpl errorService = new WxChannelServiceImpl() {
      @Override
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) throws WxErrorException {
        throw new WxErrorException(new WxError(76003, "no permission token=SECRET_VALUE"));
      }
    };
    try {
      errorService.getBasicService().getRidInfo("61725984-6126f6f9-040f19c4");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 76003);
      assertFalse(e.getMessage().contains("SECRET_VALUE"));
    }
  }

  @Test
  public void shouldCheckCallbackAndGetCallbackIp() throws WxErrorException {
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        if ("https://api.weixin.qq.com/cgi-bin/callback/check".equals(uri)) {
          assertTrue(executor instanceof SimplePostRequestExecutor);
          JsonObject sent = GsonParser.parse((String) data);
          assertEquals(sent.get("action").getAsString(), "all");
          assertEquals(sent.get("check_operator").getAsString(), "DEFAULT");
          return (T) ("{\"errcode\":0,\"errmsg\":\"ok\","
            + "\"dns\":[{\"ip\":\"192.0.2.40\",\"real_operator\":\"UNICOM\"}],"
            + "\"ping\":[{\"ip\":\"192.0.2.40\",\"from_operator\":\"UNICOM\","
            + "\"package_loss\":\"0%\",\"time\":\"23.079ms\"}]}");
        }
        assertTrue(executor instanceof SimpleGetRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/cgi-bin/getcallbackip");
        assertNull(data);
        return (T) "{\"ip_list\":[\"192.0.2.146\",\"198.51.100.211\"]}";
      }
    };

    CallbackCheckResponse checkResp = channelService.getBasicService().callbackCheck("all", "DEFAULT");
    assertTrue(checkResp.isSuccess());
    assertEquals(checkResp.getDns().size(), 1);
    assertEquals(checkResp.getDns().get(0).getRealOperator(), "UNICOM");
    assertEquals(checkResp.getPing().get(0).getPackageLoss(), "0%");

    CallbackIpResponse ipResp = channelService.getBasicService().getCallbackIp();
    assertTrue(ipResp.isSuccess());
    assertEquals(ipResp.getIpList(), Arrays.asList("192.0.2.146", "198.51.100.211"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidCallbackCheckAction() throws WxErrorException {
    new WxChannelServiceImpl().getBasicService().callbackCheck("trace", "DEFAULT");
  }
}
