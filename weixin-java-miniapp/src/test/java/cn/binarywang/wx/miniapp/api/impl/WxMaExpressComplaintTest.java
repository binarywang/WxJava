package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressScatterComplaintRequest;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.Test;

import java.io.Closeable;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.testng.Assert.*;

public class WxMaExpressComplaintTest {
  @Test
  public void refreshesBothCredentialsAndPreservesOrderToken() throws Exception {
    AtomicInteger calls = new AtomicInteger();
    List<JsonObject> bodies = new ArrayList<>();
    List<String> queries = new ArrayList<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/express/delivery/scatter/update_complaint_result", exchange -> {
      queries.add(exchange.getRequestMethod() + " " + URLDecoder.decode(exchange.getRequestURI().getRawQuery(), "UTF-8"));
      bodies.add(GsonParser.parse(IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8)));
      int step = calls.getAndIncrement() % 3;
      String response = step == 0 ? "{\"errcode\":42001,\"errmsg\":\"expired\"}"
        : step == 1 ? "{\"errcode\":0,\"errmsg\":\"ok\"}" : "{\"errcode\":40003,\"errmsg\":\"fake-sensitive\"}";
      byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, bytes.length);
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(bytes);
      }
    });
    server.start();
    try {
      for (BaseWxMaServiceImpl<?, ?> service : new BaseWxMaServiceImpl[]{new WxMaServiceImpl(),
        new WxMaServiceHttpComponentsImpl(), new WxMaServiceOkHttpImpl(), new WxMaServiceJoddHttpImpl()}) {
        WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl() {
          @Override
          public void expireAccessToken() {
            updateAccessToken("new+value", 7200);
          }
        };
        config.setAppid("test-app");
        config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
        config.updateAccessToken("old+value", 7200);
        service.setWxMaConfig(config);
        WxMaExpressScatterComplaintRequest request = WxMaExpressScatterComplaintRequest.builder()
          .token("order").waybillId("waybill").result("done").desc("已处理").build();
        try {
          int first = calls.get();
          assertEquals(service.getExpressService().scatterUpdateComplaintResult(request).getErrcode(), Integer.valueOf(0));
          assertEquals(calls.get(), first + 2);
          for (int i = first; i < first + 2; i++) {
            String credential = i == first ? "old+value" : "new+value";
            assertEquals(queries.get(i), "POST access_token=" + credential);
            JsonObject body = bodies.get(i);
            assertEquals(body.get("access_token").getAsString(), credential);
            assertEquals(body.get("waybill_id").getAsString(), "waybill");
            assertEquals(body.get("token").getAsString(), "order");
            assertEquals(body.get("result").getAsString(), "done");
            assertEquals(body.get("desc").getAsString(), "已处理");
          }
          try {
            service.getExpressService().scatterUpdateComplaintResult(request);
            fail("Expected a WeChat error");
          } catch (WxErrorException e) {
            assertEquals(e.getError().getErrorCode(), 40003);
            assertFalse(e.getMessage().contains("fake-sensitive"));
            assertNull(e.getCause());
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
