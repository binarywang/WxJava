package me.chanjar.weixin.qidian.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.okhttp.DefaultOkHttpClientBuilder;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo;
import me.chanjar.weixin.qidian.config.WxQidianConfigStorage;
import okhttp3.Authenticator;
import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.Route;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

/**
 * okhttp实现.
 *
 * @author someone
 */
public class WxQidianServiceOkHttpImpl extends BaseWxQidianServiceImpl<OkHttpClient, OkHttpProxyInfo> {
  private OkHttpClient httpClient;
  private OkHttpProxyInfo httpProxy;

  @Override
  public OkHttpClient getRequestHttpClient() {
    return httpClient;
  }

  @Override
  public OkHttpProxyInfo getRequestHttpProxy() {
    return httpProxy;
  }

  @Override
  public HttpClientType getRequestType() {
    return HttpClientType.OK_HTTP;
  }

  @Override
  public String getAccessToken(boolean forceRefresh) throws WxErrorException {
    return fetchAccessTokenWithLock(forceRefresh, url -> {
      Request request = new Request.Builder().url(url).get().build();
      try (Response response = getRequestHttpClient().newCall(request).execute()) {
        ResponseBody body = response.body();
        if (body == null) {
          throw new IOException("响应体为空");
        }
        return body.string();
      }
    });
  }

  @Override
  public void initHttp() {
    WxQidianConfigStorage wxMpConfigStorage = getWxMpConfigStorage();
    // 设置代理
    if (wxMpConfigStorage.getHttpProxyHost() != null && wxMpConfigStorage.getHttpProxyPort() > 0) {
      httpProxy = OkHttpProxyInfo.httpProxy(wxMpConfigStorage.getHttpProxyHost(), wxMpConfigStorage.getHttpProxyPort(),
        wxMpConfigStorage.getHttpProxyUsername(), wxMpConfigStorage.getHttpProxyPassword());
      OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder();
      clientBuilder.proxy(getRequestHttpProxy().getProxy());

      // 设置授权（仅当提供代理用户名或密码时启用）
      if (StringUtils.isNotBlank(httpProxy.getProxyUsername())
          || StringUtils.isNotBlank(httpProxy.getProxyPassword())) {
        clientBuilder.proxyAuthenticator(new Authenticator() {
          @Override
          public Request authenticate(Route route, Response response) throws IOException {
            String credential = Credentials.basic(
              StringUtils.defaultString(httpProxy.getProxyUsername()),
              StringUtils.defaultString(httpProxy.getProxyPassword()));
            return response.request().newBuilder().header("Proxy-Authorization", credential).build();
          }
        });
      }
      httpClient = clientBuilder.build();
    } else {
      this.httpProxy = null;
      httpClient = DefaultOkHttpClientBuilder.get().build();
    }
  }

}
