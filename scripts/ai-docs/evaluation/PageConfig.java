package example;

/** Public fields consumed by the browser. Host mappings come from server configuration. */
public final class PageConfig {
  public final String appId;
  public final String nonceStr;
  public final long timestamp;
  public final String signature;

  public PageConfig(String appId, String nonceStr, long timestamp, String signature) {
    this.appId = appId;
    this.nonceStr = nonceStr;
    this.timestamp = timestamp;
    this.signature = signature;
  }

  /** Return the approved HTTPS hostname for the selected account, or null. */
  public static String hostFor(String appId) {
    if ("north".equals(appId)) {
      return "example.org";
    }
    return "south".equals(appId) ? "shop.example.org" : null;
  }
}
