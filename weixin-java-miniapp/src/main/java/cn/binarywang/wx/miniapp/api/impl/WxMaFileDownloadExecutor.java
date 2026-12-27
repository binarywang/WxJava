package cn.binarywang.wx.miniapp.api.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.ResponseHandler;
import me.chanjar.weixin.common.util.http.URIUtil;
import org.apache.commons.io.IOUtils;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** 下载二进制文件，区分原始文件和微信错误 JSON。 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class WxMaFileDownloadExecutor implements RequestExecutor<Long, String> {
  private static final int MAX_ERROR_BYTES = 65536;
  private final RequestHttp<?, ?> http;
  private final OutputStream output;
  private final boolean post;

  static WxMaFileDownloadExecutor get(RequestHttp<?, ?> http, OutputStream output) {
    return new WxMaFileDownloadExecutor(http, output, false);
  }

  static WxMaFileDownloadExecutor post(RequestHttp<?, ?> http, OutputStream output) {
    return new WxMaFileDownloadExecutor(http, output, true);
  }

  @Override
  public Long execute(String uri, String data, WxType wxType) throws WxErrorException, IOException {
    if (!post) {
      uri = URIUtil.appendQuery(uri, data);
      data = null;
    } else if (data == null) {
      throw new IllegalArgumentException("POST 请求体不能为空");
    }
    switch (http.getRequestType()) {
      case APACHE_HTTP:
        return Apache.download(http, uri, data, output);
      case HTTP_COMPONENTS:
        return HttpComponents.download(http, uri, data, output);
      case OK_HTTP:
        return OkHttp.download(http, uri, data, output);
      case JODD_HTTP:
        return Jodd.download(http, uri, data, output);
      default:
        throw new IllegalArgumentException("不支持的 http 执行器类型：" + http.getRequestType());
    }
  }

  @Override
  public void execute(String uri, String data, ResponseHandler<Long> handler, WxType wxType)
    throws WxErrorException, IOException {
    handler.handle(execute(uri, data, wxType));
  }

  private static long transfer(int status, InputStream input, OutputStream output) throws IOException, WxErrorException {
    if (input == null) {
      throw new WxErrorException("文件响应为空");
    }
    try (BufferedInputStream stream = new BufferedInputStream(input)) {
      // 微信错误有时使用 text/plain，先识别 UTF-8 BOM 及 JSON，文件不经过字符转换。
      stream.mark(MAX_ERROR_BYTES + 1);
      int first = stream.read();
      if (first == 0xef && stream.read() == 0xbb && stream.read() == 0xbf) {
        first = stream.read();
      }
      int skipped = 0;
      while (skipped++ < 1024 && (first == ' ' || first == '\n' || first == '\r' || first == '\t')) {
        first = stream.read();
      }
      stream.reset();
      if (first == '{') {
        byte[] buffer = new byte[MAX_ERROR_BYTES + 1];
        int count = IOUtils.read(stream, buffer);
        stream.reset();
        String json = new String(buffer, 0, count, StandardCharsets.UTF_8);
        if (json.contains("\"errcode\"")) {
          if (count > MAX_ERROR_BYTES) {
            throw new WxErrorException("文件下载错误响应过长");
          }
          WxError error = WxError.fromJson(json, WxType.MiniApp);
          if (error.getErrorCode() != 0) {
            throw new WxErrorException(error);
          }
          throw new WxErrorException("未返回文件");
        }
      }
      if (status != 200 || first == -1) {
        throw new WxErrorException("文件下载失败，HTTP 状态码 " + status);
      }
      return IOUtils.copyLarge(stream, output);
    }
  }

  // 各客户端放在独立类中，未选用的可选依赖无需加载。
  private static final class Apache {
    static long download(RequestHttp<?, ?> http, String uri, String data, OutputStream output)
      throws IOException, WxErrorException {
      org.apache.http.client.methods.HttpRequestBase request;
      if (data == null) {
        request = new org.apache.http.client.methods.HttpGet(uri);
      } else {
        org.apache.http.client.methods.HttpPost post = new org.apache.http.client.methods.HttpPost(uri);
        post.setEntity(new org.apache.http.entity.StringEntity(data,
          org.apache.http.entity.ContentType.APPLICATION_JSON.withCharset(StandardCharsets.UTF_8)));
        request = post;
      }
      if (http.getRequestHttpProxy() != null) {
        request.setConfig(org.apache.http.client.config.RequestConfig.custom()
          .setProxy((org.apache.http.HttpHost) http.getRequestHttpProxy()).build());
      }
      org.apache.http.impl.client.CloseableHttpClient client =
        (org.apache.http.impl.client.CloseableHttpClient) http.getRequestHttpClient();
      try (org.apache.http.client.methods.CloseableHttpResponse response = client.execute(request)) {
        return transfer(response.getStatusLine().getStatusCode(),
          response.getEntity() == null ? null : response.getEntity().getContent(), output);
      }
    }
  }

  private static final class HttpComponents {
    static long download(RequestHttp<?, ?> http, String uri, String data, OutputStream output)
      throws IOException, WxErrorException {
      org.apache.hc.client5.http.classic.methods.HttpUriRequestBase request;
      if (data == null) {
        request = new org.apache.hc.client5.http.classic.methods.HttpGet(uri);
      } else {
        org.apache.hc.client5.http.classic.methods.HttpPost post = new org.apache.hc.client5.http.classic.methods.HttpPost(uri);
        post.setEntity(new org.apache.hc.core5.http.io.entity.StringEntity(data,
          org.apache.hc.core5.http.ContentType.APPLICATION_JSON.withCharset(StandardCharsets.UTF_8)));
        request = post;
      }
      if (http.getRequestHttpProxy() != null) {
        request.setConfig(org.apache.hc.client5.http.config.RequestConfig.custom()
          .setProxy((org.apache.hc.core5.http.HttpHost) http.getRequestHttpProxy()).build());
      }
      org.apache.hc.client5.http.impl.classic.CloseableHttpClient client =
        (org.apache.hc.client5.http.impl.classic.CloseableHttpClient) http.getRequestHttpClient();
      try (org.apache.hc.client5.http.impl.classic.CloseableHttpResponse response = client.execute(request)) {
        return transfer(response.getCode(), response.getEntity() == null ? null : response.getEntity().getContent(), output);
      }
    }
  }

  private static final class OkHttp {
    static long download(RequestHttp<?, ?> http, String uri, String data, OutputStream output)
      throws IOException, WxErrorException {
      okhttp3.Request.Builder request = new okhttp3.Request.Builder().url(uri);
      if (data != null) {
        request.post(okhttp3.RequestBody.Companion.create(data,
          okhttp3.MediaType.parse("application/json; charset=utf-8")));
      }
      okhttp3.OkHttpClient client = (okhttp3.OkHttpClient) http.getRequestHttpClient();
      try (okhttp3.Response response = client.newCall(request.build()).execute()) {
        return transfer(response.code(), response.body() == null ? null : response.body().byteStream(), output);
      }
    }
  }

  private static final class Jodd {
    static long download(RequestHttp<?, ?> http, String uri, String data, OutputStream output)
      throws IOException, WxErrorException {
      jodd.http.HttpConnectionProvider provider = (jodd.http.HttpConnectionProvider) http.getRequestHttpClient();
      if (http.getRequestHttpProxy() != null) {
        provider.useProxy((jodd.http.ProxyInfo) http.getRequestHttpProxy());
      }
      jodd.http.HttpRequest request = data == null ? jodd.http.HttpRequest.get(uri) : jodd.http.HttpRequest.post(uri);
      request.withConnectionProvider(provider);
      if (data != null) {
        request.contentType("application/json", "utf-8");
        request.bodyText(data);
      }
      jodd.http.HttpResponse response = request.send();
      return transfer(response.statusCode(), new ByteArrayInputStream(response.bodyBytes()), output);
    }
  }
}
