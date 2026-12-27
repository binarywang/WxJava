package me.chanjar.weixin.common.test;

import com.sun.net.httpserver.HttpServer;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.testng.Assert.assertEquals;

public class DemoHttpHandlerTest {
  @Test
  public void testCallbacks() throws Exception {
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    DemoHttpHandler endpoint = (params, body, writer) -> {
      if (params.containsKey("echostr")) {
        writer.print(params.get("echostr"));
      } else {
        writer.print(IOUtils.toString(body, StandardCharsets.UTF_8));
      }
    };
    DemoHttpHandler oauth = (params, body, writer) -> writer.print(params.get("code"));
    DemoHttpHandler.register(server, endpoint, oauth);
    server.start();
    try {
      String base = "http://127.0.0.1:" + server.getAddress().getPort();
      assertEquals(request(base + "/?echostr=%E5%BE%AE%2B%26%3D&echostr=other", null), "微+&=");
      assertEquals(request(base + "/callback", "<xml>微信</xml>"), "<xml>微信</xml>");
      assertEquals(request(base + "/oauth2?code=a%2Bb", null), "a+b");
      assertEquals(request(base + "/oauth2/callback?code=x", null), "x");
      assertEquals(request(base + "/oauth2other?echostr=y", null), "y");
      assertEquals(request(base + "/", null), "");
    } finally {
      server.stop(0);
    }
  }

  private String request(String url, String body) throws Exception {
    HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
    try {
      connection.setConnectTimeout(3000);
      connection.setReadTimeout(3000);
      if (body != null) {
        connection.setDoOutput(true);
        try (OutputStream out = connection.getOutputStream()) {
          out.write(body.getBytes(StandardCharsets.UTF_8));
        }
      }
      assertEquals(connection.getResponseCode(), 200);
      try (InputStream in = connection.getInputStream()) {
        return IOUtils.toString(in, StandardCharsets.UTF_8);
      }
    } finally {
      connection.disconnect();
    }
  }
}
