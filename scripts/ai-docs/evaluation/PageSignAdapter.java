package example;

import java.net.URI;
import java.net.URISyntaxException;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

public final class PageSignAdapter {
  public static PageConfig sign(WxMpService mp, String pageUrl) throws WxErrorException {
    String appId = mp.getWxMpConfigStorage().getAppId();
    String host = PageConfig.hostFor(appId);
    if (host == null || pageUrl == null) {
      return null;
    }
    int hash = pageUrl.indexOf('#');
    String url = hash < 0 ? pageUrl : pageUrl.substring(0, hash);
    try {
      URI uri = new URI(url);
      if (!"https".equalsIgnoreCase(uri.getScheme()) || !host.equalsIgnoreCase(uri.getHost())
          || !hostWithPort(host, uri.getPort()).equalsIgnoreCase(uri.getRawAuthority())) {
        return null;
      }
    } catch (URISyntaxException invalid) {
      return null;
    }
    WxJsapiSignature result = mp.createJsapiSignature(url);
    if (result == null || !appId.equals(result.getAppId()) || !url.equals(result.getUrl())
        || result.getTimestamp() <= 0 || blank(result.getNonceStr()) || blank(result.getSignature())) {
      return null;
    }
    return new PageConfig(appId, result.getNonceStr(), result.getTimestamp(), result.getSignature());
  }

  private static String hostWithPort(String host, int port) {
    return port == 443 ? host + ":443" : host;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
