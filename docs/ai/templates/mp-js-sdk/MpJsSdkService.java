package example.wxjava;

import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class MpJsSdkService {
  public interface Hosts {
    String hostFor(String appId);
  }

  private final WxMpService mp;
  private final Hosts hosts;

  public MpJsSdkService(WxMpService mp, Hosts hosts) {
    this.mp = mp;
    this.hosts = hosts;
  }

  public Map<String, Object> sign(String pageUrl) throws WxErrorException {
    String appId = mp.getWxMpConfigStorage().getAppId();
    String host = blank(appId) ? null : hosts.hostFor(appId);
    if (blank(host) || pageUrl == null) {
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
      throw new WxErrorException("公众号页面签名结果无效");
    }
    Map<String, Object> config = new LinkedHashMap<>();
    config.put("appId", appId);
    config.put("nonceStr", result.getNonceStr());
    config.put("timestamp", result.getTimestamp());
    config.put("signature", result.getSignature());
    return config;
  }

  private static String hostWithPort(String host, int port) {
    return port == 443 ? host + ":443" : host;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
