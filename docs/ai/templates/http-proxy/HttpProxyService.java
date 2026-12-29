package example.wxjava;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;

public final class HttpProxyService {
  private HttpProxyService() {
  }

  public static void install(WxMpService mp, WxMpDefaultConfigImpl config, String rawHost, Integer rawPort) {
    if (mp == null || config == null || config.getAppId() == null || config.getAppId().trim().isEmpty()
        || rawHost == null || rawPort == null) {
      throw new IllegalArgumentException();
    }
    String host = rawHost.trim();
    int port = rawPort;
    if (host.length() > 253 || port < 1 || port > 65535) {
      throw new IllegalArgumentException();
    }
    for (String label : host.split("[.]", -1)) {
      if (label.isEmpty() || label.length() > 63 || label.startsWith("-") || label.endsWith("-")
          || !label.matches("[A-Za-z0-9-]+")) {
        throw new IllegalArgumentException();
      }
    }
    config.setHttpProxyHost(host);
    config.setHttpProxyPort(port);
    mp.setWxMpConfigStorage(config);
  }
}
