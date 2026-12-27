package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;

import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

abstract class WxStoreJsonRequestTestSupport {
  protected static final String SUCCESS = "{\"errcode\":0,\"errmsg\":\"ok\"}";
  protected WxStoreServiceImpl service;
  protected volatile String response;

  private HttpServer server;
  private volatile String requestLine;
  private volatile String requestBody;

  @BeforeMethod
  public void startServer() throws IOException {
    response = SUCCESS;
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        requestBody = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
        requestLine = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();
    WxStoreDefaultConfigImpl config = new WxStoreDefaultConfigImpl();
    config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
    config.updateAccessToken(accessToken(), 7200);
    service = new WxStoreServiceImpl();
    service.setConfig(config);
  }

  @AfterMethod(alwaysRun = true)
  public void stopServer() throws IOException {
    if (server != null) {
      server.stop(0);
    }
    if (service != null && service.getRequestHttpClient() != null) {
      service.getRequestHttpClient().close();
    }
  }

  protected String accessToken() {
    return "offline-store-token";
  }

  protected void verifyPost(String path, String payload) {
    assertEquals(requestLine, "POST " + path + "?access_token=" + accessToken());
    assertEquals(GsonParser.parse(requestBody), GsonParser.parse(payload));
  }
}
