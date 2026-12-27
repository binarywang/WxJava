package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreBasicService;
import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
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

  @Test
  public void videoUpload() throws Exception {
    response = "{\"errcode\":0,\"data\":{\"video_upload_key\":\"a+b&c=\"}}";
    String key = store.getBasicService().initVideoUpload(162, "mp4", 1048585).getData().getVideoUploadKey();
    assertEquals(key, "a+b&c=");
    assertEquals(request, "POST " + BASE + "video/initupload?access_token=test");
    assertEquals(GsonParser.parse(body),
      GsonParser.parse("{\"scene_type\":162,\"file_type\":\"mp4\",\"file_size\":1048585}"));

    response = "{\"errcode\":0,\"data\":{\"part_sha\":\"second\"}}";
    byte[] chunk = "test-part".getBytes(StandardCharsets.UTF_8);
    String sha = store.getBasicService().uploadVideoPart(key, 2, chunk).getData().getPartSha();
    assertEquals(sha, "second");
    assertEquals(request, "POST " + BASE + "video/uploadpart?video_upload_key=a%2Bb%26c%3D&partnum=2&access_token=test");
    assertTrue(body.contains("name=\"media\""));
    assertTrue(body.contains("test-part"));

    response = "{\"errcode\":0}";
    assertTrue(store.getBasicService().finishVideoUpload(key, Arrays.asList("first", sha)).isSuccess());
    assertEquals(request, "POST " + BASE + "video/finishupload?access_token=test");
    assertEquals(GsonParser.parse(body), GsonParser.parse("{\"video_upload_key\":\"a+b&c=\",\"finish_parts\":["
      + "{\"partnum\":1,\"part_sha\":\"first\"},{\"partnum\":2,\"part_sha\":\"second\"}]}"));

    response = "{\"errcode\":0,\"data\":{\"url\":\"video-url\"}}";
    assertEquals(store.getBasicService().getVideoPlayInfo(key).getData().getUrl(), "video-url");
    assertEquals(request, "GET " + BASE + "video/getplayinfo?access_token=test&video_upload_key=a%2Bb%26c%3D");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectZeroPartNumber() throws Exception {
    store.getBasicService().uploadVideoPart("key", 0, new byte[1]);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectOversizedPart() throws Exception {
    store.getBasicService().uploadVideoPart("key", 1, new byte[2 * 1024 * 1024 + 1]);
  }

  @Test
  public void keepsMediaUploadOptionalForCustomImplementations() throws Exception {
    assertTrue(WxStoreBasicService.class.getMethod("uploadImgV2", int.class, File.class).isDefault());
    assertTrue(WxStoreBasicService.class.getMethod("uploadImgV2", int.class, String.class).isDefault());
    assertTrue(WxStoreBasicService.class.getMethod("initVideoUpload", int.class, String.class, long.class).isDefault());
    assertTrue(WxStoreBasicService.class.getMethod("uploadVideoPart", String.class, int.class, byte[].class).isDefault());
    assertTrue(WxStoreBasicService.class.getMethod("finishVideoUpload", String.class, List.class).isDefault());
    assertTrue(WxStoreBasicService.class.getMethod("getVideoPlayInfo", String.class).isDefault());
  }
}
