package me.chanjar.weixin.common.util.http.okhttp;

import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import okhttp3.Dns;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import org.testng.annotations.Test;

import java.net.Proxy;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.*;

public class OkHttpDnsClientBuilderTest {
  @Test
  public void testIndependentOptionsAndRepeatedBuilds() {
    OkHttpDnsClientBuilder builder = OkHttpDnsClientBuilder.get();
    Dns dns = host -> Collections.emptyList();
    builder.setDns(dns);
    Dispatcher dispatcher = new Dispatcher();
    ConnectionPool pool = new ConnectionPool();
    Interceptor interceptor = chain -> chain.proceed(chain.request());
    assertSame(builder.proxy(Proxy.NO_PROXY).setDispatcher(dispatcher).setConnectionPool(pool)
      .addInterceptor(interceptor).setFollowRedirects(false).setRetryOnConnectionFailure(false)
      .connectTimeout(2L, TimeUnit.SECONDS).readTimeout(3L, TimeUnit.SECONDS)
      .writeTimeout(4L, TimeUnit.SECONDS).callTimeout(5L, TimeUnit.SECONDS).setPingInterval(6000), builder);
    OkHttpClient first = builder.build();
    assertSame(first.dns(), dns);
    assertSame(first.proxy(), Proxy.NO_PROXY);
    assertSame(first.dispatcher(), dispatcher);
    assertSame(first.connectionPool(), pool);
    assertFalse(first.followRedirects());
    assertFalse(first.retryOnConnectionFailure());
    assertEquals(first.connectTimeoutMillis(), 2000);
    assertEquals(first.readTimeoutMillis(), 3000);
    assertEquals(first.writeTimeoutMillis(), 4000);
    assertEquals(first.callTimeoutMillis(), 5000);
    assertEquals(first.pingIntervalMillis(), 6000);
    builder.setDns(null);
    OkHttpClient second = builder.build();
    assertNotSame(first, second);
    assertSame(second.dns(), Dns.SYSTEM);
    assertEquals(second.interceptors(), Collections.singletonList(interceptor));
    assertTrue(OkHttpDnsClientBuilder.get().build().interceptors().isEmpty());
    assertNotSame(DefaultOkHttpClientBuilder.get().build().dns(), dns);
  }
}
