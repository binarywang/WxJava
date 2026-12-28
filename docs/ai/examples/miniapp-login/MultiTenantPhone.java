import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import me.chanjar.weixin.common.error.WxErrorException;

/** One top-level phone request, using the identity saved by the server at login. */
final class MultiTenantPhone {
  interface Bindings {
    /** Return the current binding for this user in this tenant and application, or null. */
    String openId(String user, String tenant, String appId);

    /** Recheck user, tenant, AppID, OpenID and phone ownership in one transaction. Reject conflicts. */
    boolean bindIfCurrent(String user, MultiTenant.Identity session, String country, String number);
  }

  private final WxMaMultiServices tenants;
  private final Bindings bindings;

  MultiTenantPhone(WxMaMultiServices tenants, Bindings bindings) {
    this.tenants = tenants;
    this.bindings = bindings;
  }

  // Only phoneCode comes from the client. Resolve user, verifiedTenant and session on the server.
  boolean bind(String user, String verifiedTenant, MultiTenant.Identity session, String phoneCode)
      throws WxErrorException {
    WxMaPhoneNumberInfo info;
    try {
      if (session == null || blank(user) || blank(verifiedTenant) || !verifiedTenant.equals(session.tenant)
          || blank(session.appId) || blank(session.openId) || blank(phoneCode)) {
        return false;
      }
      if (!session.openId.equals(bindings.openId(user, verifiedTenant, session.appId))) {
        return false;
      }
      WxMaService service = tenants.getWxMaService(verifiedTenant);
      WxMaConfig config = service == null ? null : service.getWxMaConfig();
      if (config == null || !session.appId.equals(config.getAppid())) {
        return false;
      }
      info = MiniappPhone.resolve(service, phoneCode, session.openId);
    } finally {
      WxMaConfigHolder.remove();
    }
    if (info == null || !digits(info.getCountryCode()) || !digits(info.getPurePhoneNumber())) {
      return false;
    }
    return bindings.bindIfCurrent(user, session, info.getCountryCode(), info.getPurePhoneNumber());
  }

  private static boolean digits(String value) {
    return value != null && value.matches("[0-9]+");
  }

  private static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
