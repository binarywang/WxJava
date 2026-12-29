package example.wxjava;

import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.UUID;

@Service
public class WebsiteLoginService {
  public interface Sessions {
    /** Bind the state to this application and browser for the specified lifetime. */
    void save(String appId, String browser, String state, int seconds);

    /** Atomically reject expired, mismatched or previously consumed state across all application nodes. */
    boolean consumeState(String appId, String browser, String state);

    /** Resolve the binding for this application, rotate the browser session and authenticate it. */
    boolean signIn(String browser, String appId, String openId);
  }

  private final WxMpService wx;
  private final Sessions sessions;
  private final URI callback;

  @Autowired
  public WebsiteLoginService(@Value("${wx.website.app-id}") String appId,
      @Value("${wx.website.secret}") String secret, @Value("${wx.website.callback}") URI callback, Sessions sessions) {
    this(create(appId, secret), sessions, callback);
  }

  private static WxMpService create(String appId, String secret) {
    if (blank(appId) || blank(secret)) {
      throw new IllegalArgumentException("缺少网站应用配置");
    }
    WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
    config.setAppId(appId);
    config.setSecret(secret);
    WxMpService website = new WxMpServiceImpl();
    String previous = WxMpConfigStorageHolder.get();
    try {
      website.setWxMpConfigStorage(config);
      return website;
    } finally {
      WxMpConfigStorageHolder.set(previous);
    }
  }

  WebsiteLoginService(WxMpService wx, Sessions sessions, URI callback) {
    this.wx = wx;
    this.sessions = sessions;
    this.callback = callback;
    if (callback == null || !"https".equalsIgnoreCase(callback.getScheme()) || callback.getHost() == null
        || callback.getUserInfo() != null || callback.getFragment() != null) {
      throw new IllegalStateException("请核对网站应用回调地址");
    }
  }

  public URI start(String browser) {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(browser)) {
      throw new IllegalStateException("网站应用或浏览器会话不可用");
    }
    String state = UUID.randomUUID().toString().replace("-", "");
    URI destination = URI.create(wx.buildQrConnectUrl(callback.toASCIIString(), "snsapi_login", state));
    sessions.save(appId, browser, state, 300);
    return destination;
  }

  public boolean complete(String browser, String state, String code) throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(browser) || blank(appId) || blank(code) || blank(state) || !sessions.consumeState(appId, browser, state)) {
      return false;
    }
    WxOAuth2AccessToken token = wx.getOAuth2Service().getAccessToken(code);
    return token != null && !blank(token.getOpenId()) && sessions.signIn(browser, appId, token.getOpenId());
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
