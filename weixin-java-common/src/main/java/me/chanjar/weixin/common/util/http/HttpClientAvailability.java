package me.chanjar.weixin.common.util.http;

/**
 * HTTP 客户端可选依赖的可用性。
 */
public final class HttpClientAvailability {
  public static final boolean JODD = isPresent("jodd.http.HttpConnectionProvider");
  public static final boolean OKHTTP = isPresent("okhttp3.OkHttpClient");
  public static final boolean HTTP_COMPONENTS = isPresent("org.apache.hc.client5.http.impl.classic.CloseableHttpClient")
    && isPresent("org.apache.hc.core5.http.HttpEntity");

  private HttpClientAvailability() {
  }

  private static boolean isPresent(String name) {
    try {
      Class.forName(name, false, HttpClientAvailability.class.getClassLoader());
      return true;
    } catch (ClassNotFoundException | LinkageError e) {
      return false;
    }
  }
}
