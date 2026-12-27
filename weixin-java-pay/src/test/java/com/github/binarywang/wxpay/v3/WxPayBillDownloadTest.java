package com.github.binarywang.wxpay.v3;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceApacheHttpImpl;
import com.github.binarywang.wxpay.service.impl.WxPayServiceHttpComponentsImpl;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpRequestWrapper;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.testng.Assert.*;

public class WxPayBillDownloadTest {
  private static final String BASE = "https://api.mch.weixin.qq.com";
  private static final String URL = BASE + "/v3/bill/downloadurl?token=test-private-download";
  private static final byte[] DATA = {0, -1, 1, 2};

  @Test
  public void signsDownloadWithoutBufferingTheFile() throws Exception {
    Reply response = new Reply(DATA, "application/octet-stream");
    AtomicBoolean checked = new AtomicBoolean();
    Credentials credentials = new Credentials() {
      @Override public String getSchema() { return "test"; }
      @Override public String getToken(HttpRequestWrapper request) { return "fixture"; }
    };
    SignatureExec exec = new SignatureExec(credentials, reply -> {
      checked.set(true);
      return true;
    }, (route, request, context, aware) -> {
      assertTrue(request.containsHeader("Authorization"));
      return request.getOriginal() instanceof WxPayV3DownloadHttpGet ? response : new Reply(DATA, "application/json");
    });
    try (CloseableHttpResponse result = exec.execute(null, HttpRequestWrapper.wrap(new WxPayV3DownloadHttpGet(URL)),
        HttpClientContext.create(), null)) {
      assertEquals(response.stream.available(), DATA.length);
      assertSame(result.getEntity().getContent(), response.stream);
      assertFalse(checked.get());
    }
    try (CloseableHttpResponse result = exec.execute(null, HttpRequestWrapper.wrap(new HttpGet(BASE + "/v3/bill/tradebill")),
        HttpClientContext.create(), null)) {
      assertTrue(checked.get());
      assertTrue(result.getEntity().isRepeatable());
    }
  }

  @Test
  public void callerClosesResponseAfterReadingEitherBillRoute() throws Exception {
    for (WxPayService service : clients()) {
      for (String url : new String[]{URL, BASE + "/v3/billdownload/file?token=test-private-download"}) {
        Reply reply = new Reply(DATA, "application/octet-stream");
        configure(service, reply, url);
        try (InputStream stream = service.downloadBill(url)) {
          assertEquals(reply.closes, 0);
          assertEquals(stream.read(), 0);
          assertEquals(stream.read(), 255);
          stream.close();
        }
        assertEquals(reply.closes, 1);
      }
    }
  }

  @Test
  public void closesJsonErrorsAndRedactsTemporaryUrls() throws Exception {
    for (WxPayService service : clients()) {
      Reply error = new Reply("{\"code\":\"NO_AUTH\",\"message\":\"test-private-message\"}"
        .getBytes(StandardCharsets.UTF_8), "application/json; charset=UTF-8");
      configure(service, error, URL);
      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> logs = new ListAppender<>();
      logs.start();
      logger.addAppender(logs);
      try {
        try {
          service.downloadBill(URL);
          fail("Expected a bill error");
        } catch (WxPayException e) {
          assertEquals(e.getErrCode(), "NO_AUTH");
        }
        assertEquals(error.closes, 1);
        configure(service, new Reply(DATA, "application/octet-stream"), URL);
        try (InputStream stream = service.downloadBill(URL)) {
          assertEquals(stream.read(), 0);
        }
        assertFalse(logs.list.isEmpty());
        for (ILoggingEvent event : logs.list) {
          assertFalse(event.getFormattedMessage().contains("test-private"));
        }
      } finally {
        logger.detachAppender(logs);
        logs.stop();
      }
    }
  }

  private static WxPayService[] clients() {
    return new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()};
  }

  private static void configure(WxPayService service, Reply reply, String url) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("test-public-key-id");
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
        assertEquals(request.getRequestLine().getMethod(), "GET");
        assertEquals(request.getRequestLine().getUri(), url);
        return reply;
      }
      @Override public void close() { }
      @Override public org.apache.http.params.HttpParams getParams() { return null; }
      @Override public org.apache.http.conn.ClientConnectionManager getConnectionManager() { return null; }
    });
    service.setConfig(config);
  }

  private static class Reply extends BasicHttpResponse implements CloseableHttpResponse {
    private final ByteArrayInputStream stream;
    private int closes;

    Reply(byte[] bytes, String type) {
      super(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
      stream = new ByteArrayInputStream(bytes);
      setEntity(new InputStreamEntity(stream, bytes.length));
      setHeader("Content-Type", type);
    }

    @Override
    public void close() throws IOException {
      closes++;
      stream.close();
    }
  }
}
