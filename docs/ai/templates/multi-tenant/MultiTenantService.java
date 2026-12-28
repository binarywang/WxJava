package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class MultiTenantService {
  public interface Sessions {
    /** Bind the verified tenant, application and OpenID together and issue an expiring session. */
    String issue(String tenant, String appId, String openId);
  }

  private final WxMaMultiServices tenants;
  private final Sessions sessions;

  public MultiTenantService(WxMaMultiServices tenants, Sessions sessions) {
    this.tenants = tenants;
    this.sessions = sessions;
  }

  /** Top-level request only. Return null for an unknown tenant, never fall back to another app. */
  public String exchange(String tenant, String code) throws WxErrorException {
    try {
      if (blank(tenant)) {
        return null;
      }
      if (blank(code)) {
        throw new IllegalArgumentException("缺少登录码");
      }
      WxMaService ma = tenants.getWxMaService(tenant);
      if (ma == null) {
        return null;
      }
      WxMaConfig config = ma.getWxMaConfig();
      String appId = config == null ? null : config.getAppid();
      if (blank(appId)) {
        throw new IllegalStateException("未配置租户 AppID");
      }
      WxMaJscode2SessionResult identity = ma.getUserService().getSessionInfo(code);
      String openId = identity == null ? null : identity.getOpenid();
      if (blank(openId)) {
        throw new WxErrorException("缺少登录身份");
      }
      String token = sessions.issue(tenant, appId, openId);
      if (blank(token)) {
        throw new IllegalStateException("业务会话未创建");
      }
      return token;
    } finally {
      WxMaConfigHolder.remove();
    }
  }

  static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
