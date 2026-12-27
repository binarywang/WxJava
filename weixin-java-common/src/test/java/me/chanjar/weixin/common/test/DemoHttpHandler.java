package me.chanjar.weixin.common.test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** 微信回调示例共用的 JDK HTTP 处理器，仅用于测试和演示。 */
@FunctionalInterface
public interface DemoHttpHandler extends HttpHandler {
  /** 从 UTF-8 查询参数和原始请求体生成回调响应。 */
  void service(Map<String, String> params, InputStream body, PrintWriter writer) throws IOException;

  @Override
  default void handle(HttpExchange exchange) throws IOException {
    try {
      StringWriter output = new StringWriter();
      try {
        service(parseQuery(exchange.getRequestURI().getRawQuery()), exchange.getRequestBody(), new PrintWriter(output));
      } catch (IOException | RuntimeException e) {
        exchange.sendResponseHeaders(500, -1);
        throw e;
      }
      byte[] bytes = output.toString().getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "text/html;charset=utf-8");
      exchange.sendResponseHeaders(200, bytes.length == 0 ? -1 : bytes.length);
      if (bytes.length > 0) {
        exchange.getResponseBody().write(bytes);
      }
    } finally {
      exchange.close();
    }
  }

  /** 按 UTF-8 解码查询参数，重复参数取首值。 */
  static Map<String, String> parseQuery(String query) throws UnsupportedEncodingException {
    Map<String, String> params = new HashMap<>();
    if (query != null && !query.isEmpty()) {
      for (String pair : query.split("&")) {
        String[] parts = pair.split("=", 2);
        String name = URLDecoder.decode(parts[0], "UTF-8");
        params.putIfAbsent(name, parts.length == 1 ? "" : URLDecoder.decode(parts[1], "UTF-8"));
      }
    }
    return params;
  }

  /** 保留 /oauth2 和 /oauth2/* 的映射，其他路径交给消息回调。 */
  static void register(HttpServer server, HttpHandler endpoint, HttpHandler oauth) {
    server.createContext("/", exchange -> {
      String path = exchange.getRequestURI().getPath();
      HttpHandler handler = path.equals("/oauth2") || path.startsWith("/oauth2/") ? oauth : endpoint;
      handler.handle(exchange);
    });
  }
}
