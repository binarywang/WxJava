package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

public class WxMaFeedbackMediaTest {
  @Test
  public void downloadsImagesWithoutFileNameAndRejectsWechatErrorsOnAllClients() throws Exception {
    byte[] image = new byte[140003];
    new Random(42).nextBytes(image);
    image[0] = (byte) 0xff;
    image[1] = (byte) 0xd8;
    AtomicReference<String> method = new AtomicReference<>();
    AtomicReference<byte[]> response = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/media/getfeedbackmedia", exchange -> {
      method.set(exchange.getRequestMethod() + " " + exchange.getRequestURI().getRawQuery());
      byte[] bytes = response.get();
      exchange.getResponseHeaders().set("Content-Type", bytes == image ? "image/jpeg" : "text/plain");
      exchange.sendResponseHeaders(bytes.length == 1 ? 500 : 200, bytes.length);
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(bytes);
      }
    });
    server.start();
    try {
      for (BaseWxMaServiceImpl<?, ?> service : new BaseWxMaServiceImpl[]{new WxMaServiceImpl(),
        new WxMaServiceHttpComponentsImpl(), new WxMaServiceOkHttpImpl(), new WxMaServiceJoddHttpImpl()}) {
        WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
        config.setAppid("test-app");
        config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
        config.updateAccessToken("fake-credential", 7200);
        service.setWxMaConfig(config);
        try {
          response.set(image);
          ByteArrayOutputStream output = new ByteArrayOutputStream() {
            @Override
            public void close() {
              fail("The caller owns the output stream");
            }
          };
          long count = service.getFeedbackService().getFeedbackMedia(3000000000L, "img+&=%", output);
          assertEquals(method.get(), "GET access_token=fake-credential&record_id=3000000000&media_id=img%2B%26%3D%25");
          assertTrue(service.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/media/getfeedbackmedia"));
          assertEquals(count, image.length);
          assertEquals(output.toByteArray(), image);
          output.reset();
          response.set("\ufeff \n{\"errcode\":40003,\"errmsg\":\"sensitive-error\"}".getBytes(StandardCharsets.UTF_8));
          try {
            service.getFeedbackService().getFeedbackMedia(1L, "image", output);
            fail("Expected WeChat error");
          } catch (WxErrorException e) {
            assertEquals(e.getError().getErrorCode(), 40003);
            assertFalse(e.getMessage().contains("sensitive-error"));
            assertEquals(output.size(), 0);
          }
          response.set(new byte[]{'x'});
          try {
            service.getFeedbackService().getFeedbackMedia(1L, "image", output);
            fail("Expected HTTP error");
          } catch (WxErrorException e) {
            assertEquals(output.size(), 0);
          }
        } finally {
          Object client = service.getRequestHttpClient();
          if (client instanceof Closeable) {
            ((Closeable) client).close();
          } else if (client instanceof okhttp3.OkHttpClient) {
            ((okhttp3.OkHttpClient) client).connectionPool().evictAll();
            ((okhttp3.OkHttpClient) client).dispatcher().executorService().shutdown();
          }
          WxMaConfigHolder.remove();
        }
      }
    } finally {
      server.stop(0);
    }
  }
}
