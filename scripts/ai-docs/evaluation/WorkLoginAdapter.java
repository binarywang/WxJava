package example;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;

public final class WorkLoginAdapter {
  public static String start(WxCpService wx, WorkSessions sessions, String browser) {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corp = config.getCorpId();
    Long agent = config.getAgentId();
    if (blank(corp) || agent == null || blank(browser)) {
      throw new IllegalArgumentException("企业应用或浏览器会话不可用");
    }
    WorkSessions.Grant grant = sessions.begin(corp, agent, browser);
    return wx.getOauth2Service().buildAuthorizationUrl(grant.callback, grant.state);
  }

  public static boolean complete(WxCpService wx, WorkSessions sessions, String browser, String state, String code)
      throws WxErrorException {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corp = config.getCorpId();
    Long agent = config.getAgentId();
    if (blank(corp) || agent == null || blank(browser) || blank(state) || blank(code)
        || !sessions.consume(corp, agent, browser, state)) {
      return false;
    }
    WxCpOauth2UserInfo member = wx.getOauth2Service().getUserInfo(code);
    if (member == null || blank(member.getUserId())) {
      return false;
    }
    return sessions.signIn(browser, corp, agent, member.getUserId());
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
