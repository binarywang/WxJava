package example.wxjava;

import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.UUID;

@Service
public class MpOauthService {
  public interface Sessions {
    /** Return the server-configured HTTPS callback for this account, independent of request parameters. */
    URI callback(String appId);

    /** Bind the state to this application and browser for the specified lifetime. */
    void save(String appId, String browser, String state, int seconds);

    /** Atomically reject expired, mismatched or previously consumed state across all application nodes. */
    boolean consumeState(String appId, String browser, String state);

    /** Resolve the binding for this application, rotate the browser session and authenticate it. */
    boolean signIn(String browser, String appId, String openId);
  }

  private final WxMpService wx;
  private final Sessions sessions;

  public MpOauthService(WxMpService wx, Sessions sessions) {
    this.wx = wx;
    this.sessions = sessions;
  }

  public URI start(String browser) {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(browser)) {
      throw new IllegalStateException("公众号或浏览器会话不可用");
    }
    URI callback = sessions.callback(appId);
    if (callback == null || !"https".equalsIgnoreCase(callback.getScheme()) || callback.getHost() == null
        || callback.getUserInfo() != null || callback.getFragment() != null) {
      throw new IllegalStateException("请核对公众号回调地址");
    }
    String state = UUID.randomUUID().toString().replace("-", "");
    URI destination = URI.create(wx.getOAuth2Service().buildAuthorizationUrl(callback.toASCIIString(), "snsapi_base", state));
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
