package me.chanjar.weixin.qidian.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import me.chanjar.weixin.common.enums.TicketType;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.redis.WxRedisOps;
import me.chanjar.weixin.common.util.http.hc.DefaultHttpComponentsClientBuilder;
import me.chanjar.weixin.qidian.bean.WxQidianHostConfig;
import me.chanjar.weixin.qidian.config.impl.WxQidianDefaultConfigImpl;
import me.chanjar.weixin.qidian.config.impl.WxQidianRedisConfigImpl;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * 企点 4 种 HTTP 客户端实现一致性、资源安全与配置脱敏离线单元测试.
 */
public class WxQidianHttpClientsAndSecurityTest {
  private static final String SECRET = "super-secret-value-001";

  private HttpServer server;
  private final AtomicInteger counter = new AtomicInteger(0);

  @BeforeMethod
  public void startServer() throws Exception {
    counter.set(0);
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/token", exchange -> {
      try {
        int idx = counter.incrementAndGet();
        byte[] body = ("{\"access_token\":\"tok-" + idx + "\",\"expires_in\":7200}").getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
      } finally {
        exchange.close();
      }
    });
    server.start();
  }

  @AfterMethod(alwaysRun = true)
  public void stopServer() {
    if (server != null) {
      server.stop(0);
    }
  }

  @Test
  public void testAllFourHttpClientsConsistentTokenFetchAndProxyReset() throws Exception {
    List<BaseWxQidianServiceImpl<?, ?>> clients = Arrays.asList(
      new WxQidianServiceHttpClientImpl(),
      new WxQidianServiceHttpComponentsImpl(),
      new WxQidianServiceOkHttpImpl(),
      new WxQidianServiceJoddHttpImpl()
    );

    String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    for (int i = 0; i < clients.size(); i++) {
      BaseWxQidianServiceImpl<?, ?> client = clients.get(i);
      WxQidianDefaultConfigImpl config = new WxQidianDefaultConfigImpl();
      config.setAppId("app_" + i);
      config.setSecret(SECRET);
      config.setHostConfig(WxQidianHostConfig.builder().qidianHost(baseUrl).build());
      config.setHttpComponentsClientBuilder(DefaultHttpComponentsClientBuilder.get());

      // 先设置代理初始化再撤销代理，验证 httpProxy 正确重置为 null
      config.setHttpProxyHost("127.0.0.1");
      config.setHttpProxyPort(8888);
      client.setWxMpConfigStorage(config);
      assertNotNull(client.getRequestHttpProxy());

      config.setHttpProxyHost(null);
      config.setHttpProxyPort(0);
      client.initHttp();
      assertNull(client.getRequestHttpProxy());

      String token = client.getAccessToken(true);
      assertTrue(token.startsWith("tok-"));
    }
    assertEquals(counter.get(), 4);
  }

  @Test
  public void testAllFourClientsDoNotLeakSecretOnConnectionError() throws IOException {
    int closedPort;
    try (ServerSocket socket = new ServerSocket(0)) {
      closedPort = socket.getLocalPort();
    }
    String closedBaseUrl = "http://127.0.0.1:" + closedPort;

    List<BaseWxQidianServiceImpl<?, ?>> clients = Arrays.asList(
      new WxQidianServiceHttpClientImpl(),
      new WxQidianServiceHttpComponentsImpl(),
      new WxQidianServiceOkHttpImpl(),
      new WxQidianServiceJoddHttpImpl()
    );

    for (BaseWxQidianServiceImpl<?, ?> client : clients) {
      WxQidianDefaultConfigImpl config = new WxQidianDefaultConfigImpl();
      config.setAppId("app_err");
      config.setSecret(SECRET);
      config.setHostConfig(WxQidianHostConfig.builder().qidianHost(closedBaseUrl).build());
      client.setWxMpConfigStorage(config);

      WxRuntimeException err = expectThrows(WxRuntimeException.class, () -> client.getAccessToken(true));
      assertFalse(err.getMessage().contains(SECRET));
    }
  }

  @Test
  public void testConfigToStringSanitizationAndRedisNullExpireSafety() {
    WxQidianDefaultConfigImpl config = new WxQidianDefaultConfigImpl();
    config.setAppId("qd_safe_app");
    config.setSecret(SECRET);
    config.setToken("secret-token-xyz");
    config.setAesKey("secret-aes-key-xyz");
    config.setAccessToken("secret-access-token");
    config.setHttpProxyPassword("secret-proxy-pwd");
    config.updateTicket(TicketType.JSAPI, "secret-jsapi-ticket", 7200);

    String str = config.toString();
    assertTrue(str.contains("qd_safe_app"));
    assertFalse(str.contains(SECRET));
    assertFalse(str.contains("secret-token-xyz"));
    assertFalse(str.contains("secret-aes-key-xyz"));
    assertFalse(str.contains("secret-access-token"));
    assertFalse(str.contains("secret-proxy-pwd"));
    assertFalse(str.contains("secret-jsapi-ticket"));

    WxRedisOps nullExpireOps = new WxRedisOps() {
      @Override
      public String getValue(String key) {
        return null;
      }

      @Override
      public void setValue(String key, String value, int expire, TimeUnit timeUnit) {
      }

      @Override
      public Long getExpire(String key) {
        return null;
      }

      @Override
      public void expire(String key, int expire, TimeUnit timeUnit) {
      }

      @Override
      public java.util.concurrent.locks.Lock getLock(String key) {
        return new java.util.concurrent.locks.ReentrantLock();
      }
    };
    WxQidianRedisConfigImpl redisConfig = new WxQidianRedisConfigImpl(nullExpireOps, "qd");
    redisConfig.setAppId("qd_safe_app");
    assertTrue(redisConfig.isTicketExpired(TicketType.JSAPI));
    assertTrue(redisConfig.isAccessTokenExpired());
  }
}
