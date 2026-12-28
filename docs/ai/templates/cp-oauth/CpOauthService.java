package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.UUID;

@Service
public class CpOauthService {
  public interface Sessions {
    /** Return the configured HTTPS callback for this application, independent of request parameters. */
    URI callback(String corpId, Long agentId);

    /** Store the application and browser binding with the given lifetime. */
    void save(String corpId, Long agentId, String browser, String state, int seconds);

    /** Atomically consume only a matching, unexpired state across all application nodes. */
    boolean consumeState(String corpId, Long agentId, String browser, String state);

    /** Check membership and application access, rotate the browser session and authenticate the bound user. */
    boolean signIn(String browser, String corpId, Long agentId, String userId);
  }

  private final WxCpService wx;
  private final Sessions sessions;

  public CpOauthService(WxCpService wx, Sessions sessions) {
    this.wx = wx;
    this.sessions = sessions;
  }

  public URI start(String browser) {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corpId = config.getCorpId();
    Long agentId = agentId(config);
    if (blank(corpId) || agentId == null || blank(browser)) {
      throw new IllegalStateException("企业应用或浏览器会话不可用");
    }
    URI callback = sessions.callback(corpId, agentId);
    if (callback == null || !"https".equalsIgnoreCase(callback.getScheme()) || callback.getHost() == null
        || callback.getUserInfo() != null || callback.getFragment() != null) {
      throw new IllegalStateException("请核对企业微信回调地址");
    }
    String state = UUID.randomUUID().toString().replace("-", "");
    URI destination = URI.create(wx.getOauth2Service().buildAuthorizationUrl(callback.toASCIIString(), state));
    sessions.save(corpId, agentId, browser, state, 300);
    return destination;
  }

  public boolean complete(String browser, String state, String code) throws WxErrorException {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corpId = config.getCorpId();
    Long agentId = agentId(config);
    if (blank(corpId) || agentId == null || blank(browser) || blank(state) || blank(code)
        || !sessions.consumeState(corpId, agentId, browser, state)) {
      return false;
    }
    WxCpOauth2UserInfo member = wx.getOauth2Service().getUserInfo(code);
    return member != null && !blank(member.getUserId()) && sessions.signIn(browser, corpId, agentId, member.getUserId());
  }

  private static Long agentId(WxCpConfigStorage config) {
    // Older SDKs expose Integer. Keep the same Long key on both sides of the redirect.
    Number id = config.getAgentId();
    return id == null ? null : id.longValue();
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
