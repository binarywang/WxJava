package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.result.WxMpApiQuotaResult;
import me.chanjar.weixin.mp.bean.result.WxMpRidInfoResult;
import me.chanjar.weixin.mp.config.WxMpHostConfig;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import org.testng.annotations.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.fail;

/**
 * 公众号 openApi 管理接口（quota/get、rid/get、clear_quota/v2）单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxMpOpenApiTest {

  private WxMpServiceHttpClientImpl buildService(String apiHostUrl, String appId, String secret) {
    WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
    config.setAppId(appId);
    config.setSecret(secret);
    config.setAccessToken("mock_access_token");
    config.setExpiresTime(System.currentTimeMillis() + 3600_000L);
    WxMpHostConfig hostConfig = new WxMpHostConfig();
    hostConfig.setApiHost(apiHostUrl);
    config.setHostConfig(hostConfig);

    return buildService(config);
  }

  private WxMpServiceHttpClientImpl buildService(WxMpDefaultConfigImpl config) {
    String previous = WxMpConfigStorageHolder.get();
    try {
      WxMpServiceHttpClientImpl service = new WxMpServiceHttpClientImpl();
      service.setWxMpConfigStorage(config);
      return service;
    } finally {
      WxMpConfigStorageHolder.set(previous);
    }
  }

  private String readBody(com.sun.net.httpserver.HttpExchange exchange) throws Exception {
    byte[] buf = new byte[4096];
    int len = exchange.getRequestBody().read(buf);
    return len > 0 ? new String(buf, 0, len, StandardCharsets.UTF_8) : "";
  }

  private void writeJson(com.sun.net.httpserver.HttpExchange exchange, String json) throws Exception {
    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
    exchange.sendResponseHeaders(200, bytes.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(bytes);
    }
  }

  @Test
  public void testGetApiQuotaSuccess() throws Exception {
    final AtomicReference<String> capturedBody = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/openapi/quota/get", exchange -> {
      try {
        capturedBody.set(readBody(exchange));
        writeJson(exchange, "{"
          + "\"errcode\":0,\"errmsg\":\"ok\","
          + "\"quota\":{\"daily_limit\":2000,\"used\":12,\"remain\":1988},"
          + "\"rate_limit\":{\"call_count\":100,\"refresh_second\":60},"
          + "\"component_rate_limit\":{\"call_count\":50,\"refresh_second\":60}"
          + "}");
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    });
    server.start();
    try {
      WxMpServiceHttpClientImpl service = buildService(
        "http://127.0.0.1:" + server.getAddress().getPort(), "wx_appid", "wx_secret");
      WxMpApiQuotaResult result = service.getApiQuota("/cgi-bin/message/custom/send");

      assertEquals(GsonParser.parse(capturedBody.get()).get("cgi_path").getAsString(),
        "/cgi-bin/message/custom/send");
      assertNotNull(result.getQuota());
      assertEquals(result.getQuota().getDailyLimit(), Long.valueOf(2000L));
      assertEquals(result.getQuota().getUsed(), Long.valueOf(12L));
      assertEquals(result.getQuota().getRemain(), Long.valueOf(1988L));
      assertEquals(result.getRateLimit().getCallCount(), Long.valueOf(100L));
      assertEquals(result.getComponentRateLimit().getRefreshSecond(), Long.valueOf(60L));
    } finally {
      server.stop(0);
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetApiQuotaRejectsInvalidPath() throws WxErrorException {
    WxMpServiceHttpClientImpl service = buildService("http://127.0.0.1:8080", "wx_appid", "wx_secret");
    service.getApiQuota("cgi-bin/message/custom/send");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetApiQuotaRejectsQueryOrDomain() throws WxErrorException {
    WxMpServiceHttpClientImpl service = buildService("http://127.0.0.1:8080", "wx_appid", "wx_secret");
    service.getApiQuota("/cgi-bin/message/custom/send?access_token=bad");
  }

  @Test
  public void testGetRidInfoSuccessAndNoSensitiveLeakInToString() throws Exception {
    final AtomicReference<String> capturedBody = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/openapi/rid/get", exchange -> {
      try {
        capturedBody.set(readBody(exchange));
        writeJson(exchange, "{"
          + "\"errcode\":0,\"errmsg\":\"ok\","
          + "\"request\":{"
          + "\"invoke_time\":1635156704,\"cost_in_ms\":30,"
          + "\"request_url\":\"access_token=SECRET_TOKEN_VALUE\","
          + "\"request_body\":\"{\\\"secret\\\":\\\"TOP_SECRET\\\"}\","
          + "\"response_body\":\"{\\\"errcode\\\":45009}\","
          + "\"client_ip\":\"192.0.2.10\""
          + "}"
          + "}");
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    });
    server.start();
    try {
      WxMpServiceHttpClientImpl service = buildService(
        "http://127.0.0.1:" + server.getAddress().getPort(), "wx_appid", "wx_secret");
      WxMpRidInfoResult result = service.getRidInfo("61725984-6126f6f9-040f19c4");

      assertEquals(GsonParser.parse(capturedBody.get()).get("rid").getAsString(), "61725984-6126f6f9-040f19c4");
      assertNotNull(result.getRequest());
      assertEquals(result.getRequest().getInvokeTime(), Long.valueOf(1635156704L));
      assertEquals(result.getRequest().getCostInMs(), Long.valueOf(30L));
      assertEquals(result.getRequest().getClientIp(), "192.0.2.10");
      assertFalse(result.toString().contains("SECRET_TOKEN_VALUE"));
      assertFalse(result.getRequest().toString().contains("TOP_SECRET"));
    } finally {
      server.stop(0);
    }
  }

  @Test
  public void testClearQuotaByAppSecretWithoutAccessTokenAndSanitizesError() throws Exception {
    final AtomicReference<String> capturedQuery = new AtomicReference<>();
    final AtomicReference<String> capturedBody = new AtomicReference<>();
    final AtomicReference<String> responseMode = new AtomicReference<>("OK");

    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/clear_quota/v2", exchange -> {
      try {
        capturedQuery.set(exchange.getRequestURI().getRawQuery());
        capturedBody.set(readBody(exchange));
        if ("OK".equals(responseMode.get())) {
          writeJson(exchange, "{\"errcode\":0,\"errmsg\":\"ok\"}");
        } else {
          writeJson(exchange, "{\"errcode\":48006,\"errmsg\":\"forbid secret=MY_SUPER_SECRET\"}");
        }
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    });
    server.start();
    try {
      // 故意不设置有效 access_token，验证不会请求 getAccessToken 且 URL 无 query 参数
      WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
      config.setAppId("wx888888888888");
      config.setSecret("MY_SUPER_SECRET");
      WxMpHostConfig hostConfig = new WxMpHostConfig();
      hostConfig.setApiHost("http://127.0.0.1:" + server.getAddress().getPort());
      config.setHostConfig(hostConfig);
      WxMpServiceHttpClientImpl service = buildService(config);

      service.clearQuotaByAppSecret();

      assertNull(capturedQuery.get());
      JsonObject body = GsonParser.parse(capturedBody.get());
      assertEquals(body.get("appid").getAsString(), "wx888888888888");
      assertEquals(body.get("appsecret").getAsString(), "MY_SUPER_SECRET");

      responseMode.set("ERR");
      try {
        service.clearQuotaByAppSecret("wx888888888888", "MY_SUPER_SECRET");
        fail("预期抛出脱敏异常");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorCode(), 48006);
        assertFalse(e.getMessage().contains("MY_SUPER_SECRET"));
      }
    } finally {
      server.stop(0);
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testClearQuotaByAppSecretRejectsBlankSecret() throws WxErrorException {
    WxMpServiceHttpClientImpl service = buildService("http://127.0.0.1:8080", "wx_appid", "");
    service.clearQuotaByAppSecret();
  }
}
