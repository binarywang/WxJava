package me.chanjar.weixin.common.util.http;

/**
 * HTTP 客户端可选依赖的可用性。
 * Native Image 在构建时初始化此类，使缺少依赖的执行器分支不可达。
 */
public final class HttpClientAvailability {
  /** Jodd HTTP 是否在类路径中。 */
  public static final boolean JODD = isPresent("jodd.http.HttpConnectionProvider");
  /** OkHttp 是否在类路径中。 */
  public static final boolean OKHTTP = isPresent("okhttp3.OkHttpClient");
  /** HttpClient 5 和 HttpCore 5 是否在类路径中。 */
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
