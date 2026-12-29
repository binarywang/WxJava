package me.chanjar.weixin.mp.util.requestexecuter.nontax;

import com.google.gson.JsonSyntaxException;
import jodd.http.HttpConnectionProvider;
import jodd.http.ProxyInfo;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientAvailability;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo;
import okhttp3.OkHttpClient;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信非税缴费对账单下载 POST 请求执行器工厂与响应解析工具.
 * <p>
 * 成功时微信返回 CSV 文本表格，失败时返回 JSON 错误报文。
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public final class NontaxDownloadBillRequestExecutor {
  private NontaxDownloadBillRequestExecutor() {
  }

  /**
   * 根据底层 HTTP 客户端类型创建对账单下载请求执行器.
   *
   * @param requestHttp HTTP 请求客户端包装对象
   * @return 对应客户端类型的请求执行器
   */
  @SuppressWarnings("unchecked")
  public static RequestExecutor<String, String> create(RequestHttp<?, ?> requestHttp) {
    if (requestHttp == null || requestHttp.getRequestType() == null) {
      throw new IllegalArgumentException("requestHttp 及其请求客户端类型不能为空");
    }
    switch (requestHttp.getRequestType()) {
      case APACHE_HTTP:
        return new NontaxDownloadBillApacheHttpRequestExecutor(
          (RequestHttp<org.apache.http.impl.client.CloseableHttpClient, org.apache.http.HttpHost>) requestHttp);
      case JODD_HTTP:
        if (!HttpClientAvailability.JODD) {
          throw new NoClassDefFoundError("jodd.http.HttpConnectionProvider");
        }
        return new NontaxDownloadBillJoddHttpRequestExecutor(
          (RequestHttp<HttpConnectionProvider, ProxyInfo>) requestHttp);
      case OK_HTTP:
        if (!HttpClientAvailability.OKHTTP) {
          throw new NoClassDefFoundError("okhttp3.OkHttpClient");
        }
        return new NontaxDownloadBillOkHttpRequestExecutor(
          (RequestHttp<OkHttpClient, OkHttpProxyInfo>) requestHttp);
      case HTTP_COMPONENTS:
        if (!HttpClientAvailability.HTTP_COMPONENTS) {
          throw new NoClassDefFoundError("org.apache.hc.client5.http.impl.classic.CloseableHttpClient");
        }
        return new NontaxDownloadBillHttpComponentsRequestExecutor(
          (RequestHttp<org.apache.hc.client5.http.impl.classic.CloseableHttpClient,
            org.apache.hc.core5.http.HttpHost>) requestHttp);
      default:
        throw new IllegalArgumentException("不支持的http执行器类型：" + requestHttp.getRequestType());
    }
  }

  /**
   * 结合 HTTP 状态码解析对账单响应：非 2xx 且非 JSON 业务错误时直接抛出脱敏后的 HTTP 异常，避免把网关错误页误当作 CSV 对账单返回.
   *
   * @param statusCode      HTTP 响应状态码
   * @param wxType          微信应用类型
   * @param responseContent 响应原始文本（UTF-8）
   * @return 对账单 CSV 文本内容
   * @throws WxErrorException HTTP 非成功状态或微信返回业务错误时抛出
   */
  public static String parseBillOrThrowError(int statusCode, WxType wxType, String responseContent) throws WxErrorException {
    if (statusCode < 200 || statusCode >= 300) {
      if (responseContent != null && responseContent.trim().startsWith("{")) {
        parseBillOrThrowError(wxType, responseContent);
      }
      throw new WxErrorException(new WxError(statusCode, "对账单接口HTTP请求失败"));
    }
    return parseBillOrThrowError(wxType, responseContent);
  }

  /**
   * 解析对账单响应：JSON 错误报文校验 errcode 并抛出异常，非 JSON 文本视为 CSV 对账单直接返回.
   *
   * @param wxType          微信应用类型
   * @param responseContent 响应原始文本（UTF-8）
   * @return 对账单 CSV 文本内容
   * @throws WxErrorException 无响应内容、JSON 解析异常或微信返回非 0 错误码时抛出
   */
  public static String parseBillOrThrowError(WxType wxType, String responseContent) throws WxErrorException {
    if (StringUtils.isEmpty(responseContent)) {
      throw new WxErrorException("无响应内容");
    }
    String trimmed = responseContent.trim();
    if (trimmed.startsWith("{")) {
      WxError error;
      try {
        error = WxError.fromJson(trimmed, wxType);
      } catch (JsonSyntaxException e) {
        throw new WxErrorException(new WxError(-1, "对账单接口返回无效JSON响应"));
      }
      if (error != null && error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
    }
    return responseContent;
  }
}
