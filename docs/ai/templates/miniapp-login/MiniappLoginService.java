package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class MiniappLoginService {
  public interface Sessions {
    /** Use a unique (appId, openId) binding and issue an expiring application session. */
    String issue(String appId, String openId);
  }

  private final WxMaService wx;
  private final Sessions sessions;

  public MiniappLoginService(WxMaService wx, Sessions sessions) {
    this.wx = wx;
    this.sessions = sessions;
  }

  public String exchange(String code) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (appId == null || appId.trim().isEmpty()) {
      throw new IllegalStateException("缺少小程序 AppID");
    }
    WxMaJscode2SessionResult identity = wx.getUserService().getSessionInfo(code);
    if (identity == null || identity.getOpenid() == null || identity.getOpenid().trim().isEmpty()) {
      throw new WxErrorException("缺少登录身份");
    }
    String token = sessions.issue(appId, identity.getOpenid());
    if (token == null || token.trim().isEmpty()) {
      throw new IllegalStateException("业务会话未创建");
    }
    return token;
  }
}
