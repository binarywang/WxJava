package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import me.chanjar.weixin.common.error.WxErrorException;

public final class LoginAdapter {
  public static String login(WxMaService service, Sessions sessions, String code) throws WxErrorException {
    WxMaConfig config = service.getWxMaConfig();
    String appId = config == null ? null : config.getAppid();
    if (appId == null || appId.trim().isEmpty()) {
      throw new IllegalArgumentException("缺少小程序 AppID");
    }
    WxMaJscode2SessionResult result = service.getUserService().getSessionInfo(code);
    if (result == null || result.getOpenid() == null || result.getOpenid().trim().isEmpty()) {
      throw new IllegalArgumentException("缺少登录身份");
    }
    return sessions.issue(appId, result.getOpenid());
  }
}
