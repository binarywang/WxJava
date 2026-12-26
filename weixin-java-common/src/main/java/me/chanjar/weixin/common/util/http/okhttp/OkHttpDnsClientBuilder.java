package me.chanjar.weixin.common.util.http.okhttp;

import okhttp3.*;

import java.net.Proxy;
import java.util.concurrent.TimeUnit;

/**
 * OkHttpClient 连接管理器 多一个DNS解析.
 *
 * @author wulang
 **/
public class OkHttpDnsClientBuilder implements OkHttpClientBuilder {

  // 每个 DNS 构建器独立保存配置，不修改默认单例。
  private final DefaultOkHttpClientBuilder options = new DefaultOkHttpClientBuilder();
  private Dns dns;

  private OkHttpDnsClientBuilder() {

  }

  public static OkHttpDnsClientBuilder get() {
    return new OkHttpDnsClientBuilder();
  }

  public Dns getDns() {
    return dns;
  }

  public void setDns(Dns dns) {
    this.dns = dns;
  }

  @Override
  public synchronized OkHttpClient build() {
    OkHttpClient.Builder builder = options.newClientBuilder();
    if (dns != null) {
      builder.dns(dns);
    }
    return builder.build();
  }

  @Override
  public OkHttpClientBuilder proxy(Proxy proxy) {
    options.proxy(proxy);
    return this;
  }

  @Override
  public OkHttpClientBuilder authenticator(Authenticator authenticator) {
    options.authenticator(authenticator);
    return this;
  }

  @Override
  public OkHttpClientBuilder addInterceptor(Interceptor interceptor) {
    options.addInterceptor(interceptor);
    return this;
  }

  @Override
  public OkHttpClientBuilder setDispatcher(Dispatcher dispatcher) {
    options.setDispatcher(dispatcher);
    return this;
  }

  @Override
  public OkHttpClientBuilder setConnectionPool(ConnectionPool connectionPool) {
    options.setConnectionPool(connectionPool);
    return this;
  }

  @Override
  public OkHttpClientBuilder setEventListenerFactory(EventListener.Factory eventListenerFactory) {
    options.setEventListenerFactory(eventListenerFactory);
    return this;
  }

  @Override
  public OkHttpClientBuilder setRetryOnConnectionFailure(Boolean retryOnConnectionFailure) {
    options.setRetryOnConnectionFailure(retryOnConnectionFailure);
    return this;
  }

  @Override
  public OkHttpClientBuilder setFollowRedirects(Boolean followRedirects) {
    options.setFollowRedirects(followRedirects);
    return this;
  }

  @Override
  public OkHttpClientBuilder connectTimeout(Long timeout, TimeUnit unit) {
    options.connectTimeout(timeout, unit);
    return this;
  }

  @Override
  public OkHttpClientBuilder callTimeout(Long timeout, TimeUnit unit) {
    options.callTimeout(timeout, unit);
    return this;
  }

  @Override
  public OkHttpClientBuilder readTimeout(Long timeout, TimeUnit unit) {
    options.readTimeout(timeout, unit);
    return this;
  }

  @Override
  public OkHttpClientBuilder writeTimeout(Long timeout, TimeUnit unit) {
    options.writeTimeout(timeout, unit);
    return this;
  }

  @Override
  public OkHttpClientBuilder setPingInterval(Integer pingInterval) {
    options.setPingInterval(pingInterval);
    return this;
  }
}
