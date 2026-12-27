package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxStoreResourceUploadTest {
  private static final String BASE = "/shop/ec/basics/";
  private static final String IMAGE = "{\"errcode\":0,\"img_info\":{\"img_url\":\"image-url\"}}";
  private HttpServer server;
  private WxStoreServiceImpl store;
  private volatile String request;
  private volatile String body;
  private volatile String response;

  @BeforeMethod
  public void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        body = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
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
    config.updateAccessToken("test", 7200);
    store = new WxStoreServiceImpl();
    store.setConfig(config);
  }

  @AfterMethod(alwaysRun = true)
  public void stop() throws IOException {
    if (server != null) {
      server.stop(0);
    }
    if (store != null && store.getRequestHttpClient() != null) {
      store.getRequestHttpClient().close();
    }
  }

  @Test
  public void imageUrl() throws Exception {
    response = IMAGE;
    String url = "https://example.org/pic?a=1&b=2";
    assertEquals(store.getBasicService().uploadImgV2(170, url).getImgInfo().getUrl(), "image-url");
    assertEquals(request, "POST " + BASE + "img/uploadv2?scene_type=170&upload_type=1&access_token=test");
    assertEquals(GsonParser.parse(body).get("img_url").getAsString(), url);
  }

  @Test
  public void imageFile() throws Exception {
    response = IMAGE;
    Path file = Files.createTempFile("store-test", ".jpg");
    try {
      Files.write(file, "test-image".getBytes(StandardCharsets.UTF_8));
      assertEquals(store.getBasicService().uploadImgV2(170, file.toFile()).getImgInfo().getUrl(), "image-url");
      assertEquals(request, "POST " + BASE + "img/uploadv2?scene_type=170&upload_type=0&access_token=test");
      assertTrue(body.contains("name=\"media\""));
      assertTrue(body.contains("test-image"));
    } finally {
      Files.deleteIfExists(file);
    }
  }
}
