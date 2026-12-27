package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

public class WxMaExpressBillTest {
  @Test
  public void transportsKeepFileBytesAndRejectErrorResponses() throws Exception {
    byte[] bill = new byte[140003];
    new Random(42).nextBytes(bill);
    bill[0] = (byte) 0xef;
    bill[1] = (byte) 0xbb;
    bill[2] = (byte) 0xbf;
    bill[3] = 'A';
    AtomicReference<String> method = new AtomicReference<>();
    AtomicReference<String> payload = new AtomicReference<>();
    AtomicReference<byte[]> response = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/cgi-bin/express/delivery/single_waybill/get_bill", exchange -> {
      method.set(exchange.getRequestMethod() + " " + exchange.getRequestURI().getQuery());
      payload.set(IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8));
      byte[] bytes = response.get();
      exchange.getResponseHeaders().set("Content-Type", bytes == bill ? "application/octet-stream" : "text/plain");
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
          response.set(bill);
          ByteArrayOutputStream output = new ByteArrayOutputStream() {
            @Override
            public void close() {
              fail("The caller owns the output stream");
            }
          };
          long count = service.getExpressService().scatterGetBill("20260101", "REFUND", output);
          assertEquals(method.get(), "POST access_token=fake-credential");
          assertEquals(GsonParser.parse(payload.get()), GsonParser.parse("{\"date\":\"20260101\",\"type\":\"REFUND\"}"));
          assertEquals(count, bill.length);
          assertEquals(output.toByteArray(), bill);
          output.reset();
          response.set("\ufeff \n{\"errcode\":40003,\"errmsg\":\"sensitive-error\"}".getBytes(StandardCharsets.UTF_8));
          try {
            service.getExpressService().scatterGetBill("20260101", "ALL", output);
            fail("Expected WeChat error");
          } catch (WxErrorException e) {
            assertEquals(e.getError().getErrorCode(), 40003);
            assertFalse(e.getMessage().contains("sensitive-error"));
            assertEquals(output.size(), 0);
          }
          byte[] structured = "{\"items\":[1,2]}".getBytes(StandardCharsets.UTF_8);
          response.set(structured);
          service.getExpressService().scatterGetBill("20260101", "SUCCESS", output);
          assertEquals(output.toByteArray(), structured);
          output.reset();
          response.set(new byte[]{'x'});
          try {
            service.getExpressService().scatterGetBill("20260101", "SUCCESS", output);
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
