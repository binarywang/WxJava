package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import me.chanjar.weixin.common.error.WxErrorException;

public final class TenantLoginAdapter {
  public static String login(WxMaMultiServices tenants, TenantSessions sessions, String tenant, String code)
      throws WxErrorException {
    try {
      if (blank(tenant) || blank(code)) {
        throw new IllegalArgumentException("缺少租户或登录码");
      }
      WxMaService ma = tenants.getWxMaService(tenant);
      if (ma == null) {
        throw new IllegalArgumentException("未知租户");
      }
      WxMaConfig config = ma.getWxMaConfig();
      String appId = config == null ? null : config.getAppid();
      if (blank(appId)) {
        throw new IllegalStateException("未配置租户 AppID");
      }
      WxMaJscode2SessionResult session = ma.getUserService().getSessionInfo(code);
      String openId = session == null ? null : session.getOpenid();
      if (blank(openId)) {
        throw new WxErrorException("缺少登录身份");
      }
      String token = sessions.issue(tenant, appId, openId);
      if (blank(token)) {
        throw new IllegalStateException("未签发会话");
      }
      return token;
    } finally {
      WxMaConfigHolder.remove();
    }
  }

  private static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
