package example;

import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

public final class MpLoginAdapter {
  public static String start(WxMpService wx, BrowserSessions sessions, String browser) {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(browser)) {
      throw new IllegalArgumentException("公众号或浏览器会话不可用");
    }
    BrowserSessions.Grant grant = sessions.begin(appId, browser);
    return wx.getOAuth2Service().buildAuthorizationUrl(grant.callback, "snsapi_base", grant.state);
  }

  public static boolean complete(WxMpService wx, BrowserSessions sessions, String browser, String state, String code)
      throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(browser) || blank(state) || blank(code)
        || !sessions.consume(appId, browser, state)) {
      return false;
    }
    WxOAuth2AccessToken token = wx.getOAuth2Service().getAccessToken(code);
    return token != null && !blank(token.getOpenId()) && sessions.signIn(browser, appId, token.getOpenId());
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
