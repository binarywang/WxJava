package me.chanjar.weixin.common.test;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.apache.commons.io.IOUtils;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpRequestWrapper;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.params.HttpParams;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**
 * 轻量级本地 HTTP Mock Server，用于拦截微信 OpenAPI / HTTP 请求并实现离线测试。
 * 支持通过 {@code -Dwx.test.live=true} 切换为直连真实接口模式。
 */
public class MockWeixinServer implements AutoCloseable {

  private static final Set<String> WX_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
    "api.weixin.qq.com",
    "mp.weixin.qq.com",
    "api.qidian.qq.com",
    "qyapi.weixin.qq.com",
    "open.work.weixin.qq.com",
    "open.weixin.qq.com",
    "file.api.weixin.qq.com",
    "api.mch.weixin.qq.com",
    "api2.mch.weixin.qq.com",
    "apihk.mch.weixin.qq.com",
    "fraud.mch.weixin.qq.com",
    "payapp.weixin.qq.com"
  )));

  private final Map<String, Function<RecordedRequest, MockResponse>> routes = new ConcurrentHashMap<>();
  private final List<RecordedRequest> recordedRequests = new CopyOnWriteArrayList<>();
  private volatile MockResponse defaultResponse = MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\"}");
  private volatile Function<RecordedRequest, MockResponse> defaultHandler;
  private HttpServer server;

  public MockWeixinServer() {
    registerDefaultWxRoutes();
  }

  public static boolean isLiveMode() {
    return Boolean.getBoolean("wx.test.live");
  }

  public static boolean isWxHost(String host) {
    return host != null && WX_HOSTS.contains(host.toLowerCase());
  }

  private void registerDefaultWxRoutes() {
    stubJson("/cgi-bin/token", "{\"access_token\":\"mock_access_token\",\"expires_in\":7200}");
    stubJson("/cgi-bin/stable_token", "{\"access_token\":\"mock_stable_access_token\",\"expires_in\":7200}");
    stubJson("/cgi-bin/ticket/getticket", "{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"mock_jsapi_ticket\",\"expires_in\":7200}");
    stubJson("/cgi-bin/component/api_component_token", "{\"component_access_token\":\"mock_component_access_token\",\"expires_in\":7200}");
  }

  public MockWeixinServer start() throws IOException {
    if (this.server != null) {
      return this;
    }
    this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    this.server.createContext("/", this::handleExchange);
    this.server.start();
    return this;
  }

  public int getPort() {
    if (this.server == null) {
      throw new IllegalStateException("MockWeixinServer has not been started");
    }
    return this.server.getAddress().getPort();
  }

  public String getBaseUrl() {
    return "http://127.0.0.1:" + getPort();
  }

  public MockWeixinServer stubJson(String path, String json) {
    return stubHandler(path, req -> MockResponse.json(200, json));
  }

  public MockWeixinServer stubBytes(String path, String contentType, byte[] bytes) {
    return stubHandler(path, req -> new MockResponse(200, contentType, bytes));
  }

  public MockWeixinServer stubHandler(String path, Function<RecordedRequest, MockResponse> handler) {
    this.routes.put(normalizePath(path), handler);
    return this;
  }

  public MockWeixinServer setDefaultResponse(int status, String contentType, String body) {
    this.defaultResponse = new MockResponse(status, contentType, body.getBytes(StandardCharsets.UTF_8));
    return this;
  }

  public MockWeixinServer setDefaultHandler(Function<RecordedRequest, MockResponse> handler) {
    this.defaultHandler = handler;
    return this;
  }

  public List<RecordedRequest> getRecordedRequests() {
    return new ArrayList<>(this.recordedRequests);
  }

  public void clearRecordedRequests() {
    this.recordedRequests.clear();
  }

  private void handleExchange(HttpExchange exchange) throws IOException {
    byte[] reqBytes = IOUtils.toByteArray(exchange.getRequestBody());
    String reqBody = new String(reqBytes, StandardCharsets.UTF_8);
    URI uri = exchange.getRequestURI();
    String path = normalizePath(uri.getPath());
    RecordedRequest recorded = new RecordedRequest(
      exchange.getRequestMethod(),
      path,
      uri.getRawQuery(),
      exchange.getRequestHeaders(),
      reqBody
    );
    this.recordedRequests.add(recorded);

    Function<RecordedRequest, MockResponse> handler = this.routes.get(path);
    MockResponse resp;
    if (handler != null) {
      resp = handler.apply(recorded);
    } else if (this.defaultHandler != null) {
      resp = this.defaultHandler.apply(recorded);
    } else {
      resp = this.defaultResponse;
    }
    byte[] bodyBytes = resp.getBody() != null ? resp.getBody() : new byte[0];
    if (resp.getContentType() != null) {
      exchange.getResponseHeaders().set("Content-Type", resp.getContentType());
    }
    if (resp.getHeaders() != null) {
      resp.getHeaders().forEach((k, v) -> exchange.getResponseHeaders().set(k, v));
    }
    exchange.sendResponseHeaders(resp.getStatus(), bodyBytes.length);
    try (OutputStream out = exchange.getResponseBody()) {
      out.write(bodyBytes);
    }
  }

  private static String normalizePath(String path) {
    if (path == null || path.isEmpty()) {
      return "/";
    }
    int qIdx = path.indexOf('?');
    return qIdx >= 0 ? path.substring(0, qIdx) : path;
  }

  @Override
  public void close() {
    if (this.server != null) {
      this.server.stop(0);
      this.server = null;
    }
  }

  /**
   * 包装 Apache CloseableHttpClient，将微信官方域名请求透明重定向至本地 MockWeixinServer。
   */
  public static CloseableHttpClient createRedirectingApacheClient(CloseableHttpClient delegate, MockWeixinServer server) {
    return new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost target, HttpRequest request, HttpContext context)
        throws IOException {
        HttpHost effectiveTarget = target;
        HttpRequest effectiveRequest = request;

        URI reqUri = request instanceof HttpUriRequest ? ((HttpUriRequest) request).getURI() : null;
        String host = target != null ? target.getHostName() : (reqUri != null ? reqUri.getHost() : null);

        if (isWxHost(host)) {
          effectiveTarget = new HttpHost("127.0.0.1", server.getPort(), "http");
          HttpRequestWrapper wrapper = HttpRequestWrapper.wrap(request, effectiveTarget);
          String rawPath = reqUri != null ? reqUri.getRawPath() : normalizePath(request.getRequestLine().getUri());
          String rawQuery = reqUri != null ? reqUri.getRawQuery() : extractQuery(request.getRequestLine().getUri());
          StringBuilder rewritten = new StringBuilder("http://127.0.0.1:")
            .append(server.getPort())
            .append(rawPath == null || rawPath.isEmpty() ? "/" : rawPath);
          if (rawQuery != null && !rawQuery.isEmpty()) {
            rewritten.append('?').append(rawQuery);
          }
          wrapper.setURI(URI.create(rewritten.toString()));
          effectiveRequest = wrapper;
        }
        CloseableHttpResponse response = delegate.execute(effectiveTarget, effectiveRequest, context);
        Header appidHdr = response.getFirstHeader("Wechatmp-appid");
        if (appidHdr != null) {
          response.addHeader("Wechatmp-Appid", appidHdr.getValue());
        }
        Header tsHdr = response.getFirstHeader("Wechatmp-timestamp");
        if (tsHdr != null) {
          response.addHeader("Wechatmp-TimeStamp", tsHdr.getValue());
        }
        return response;
      }

      @Override
      public void close() throws IOException {
        delegate.close();
      }

      @Override
      @SuppressWarnings("deprecation")
      public HttpParams getParams() {
        return delegate.getParams();
      }

      @Override
      @SuppressWarnings("deprecation")
      public ClientConnectionManager getConnectionManager() {
        return delegate.getConnectionManager();
      }
    };
  }

  private static String extractQuery(String uri) {
    if (uri == null) {
      return null;
    }
    int idx = uri.indexOf('?');
    return idx >= 0 && idx + 1 < uri.length() ? uri.substring(idx + 1) : null;
  }

  public static final class RecordedRequest {
    private final String method;
    private final String path;
    private final String rawQuery;
    private final Headers headers;
    private final String body;

    public RecordedRequest(String method, String path, String rawQuery, Headers headers, String body) {
      this.method = method;
      this.path = path;
      this.rawQuery = rawQuery;
      this.headers = headers;
      this.body = body;
    }

    public String getMethod() {
      return method;
    }

    public String getPath() {
      return path;
    }

    public String getRawQuery() {
      return rawQuery;
    }

    public Headers getHeaders() {
      return headers;
    }

    public String getBody() {
      return body;
    }
  }

  public static final class MockResponse {
    private final int status;
    private final String contentType;
    private final byte[] body;
    private final Map<String, String> headers = new LinkedHashMap<>();

    public MockResponse(int status, String contentType, byte[] body) {
      this.status = status;
      this.contentType = contentType;
      this.body = body;
    }

    public static MockResponse json(int status, String json) {
      return new MockResponse(status, "application/json; charset=UTF-8", json.getBytes(StandardCharsets.UTF_8));
    }

    public MockResponse withHeader(String name, String value) {
      this.headers.put(name, value);
      return this;
    }

    public Map<String, String> getHeaders() {
      return headers;
    }

    public int getStatus() {
      return status;
    }

    public String getContentType() {
      return contentType;
    }

    public byte[] getBody() {
      return body;
    }
  }
}
