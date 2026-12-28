package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class MultiTenantPhoneService {
  /** Restore these values from the authenticated session issued during login. */
  public static final class Identity {
    public final String user;
    public final String tenant;
    public final String appId;
    public final String openId;

    public Identity(String user, String tenant, String appId, String openId) {
      this.user = user;
      this.tenant = tenant;
      this.appId = appId;
      this.openId = openId;
    }
  }

  public interface Bindings {
    /** Return the user's current binding in this tenant and application, or null. */
    String openId(String user, String tenant, String appId);

    /** Recheck the binding and phone ownership in one transaction. Reject conflicts without replacing a number. */
    boolean bindIfCurrent(Identity identity, String country, String number);
  }

  private final WxMaMultiServices tenants;
  private final Bindings bindings;

  public MultiTenantPhoneService(WxMaMultiServices tenants, Bindings bindings) {
    this.tenants = tenants;
    this.bindings = bindings;
  }

  /** Top-level request only. Exchange the phone grant after verifying the current binding and selected application. */
  public boolean bind(String tenant, Identity identity, String phoneCode) throws WxErrorException {
    WxMaPhoneNumberInfo info;
    try {
      if (identity == null || blank(tenant) || !tenant.equals(identity.tenant) || blank(identity.user)
          || blank(identity.appId) || blank(identity.openId) || blank(phoneCode)) {
        return false;
      }
      String openId = bindings.openId(identity.user, tenant, identity.appId);
      if (!identity.openId.equals(openId)) {
        return false;
      }
      WxMaService ma = tenants.getWxMaService(tenant);
      WxMaConfig config = ma == null ? null : ma.getWxMaConfig();
      if (config == null || !identity.appId.equals(config.getAppid())) {
        return false;
      }
      info = ma.getUserService().getPhoneNumber(phoneCode, openId);
    } finally {
      WxMaConfigHolder.remove();
    }
    if (info == null || !digits(info.getCountryCode()) || !digits(info.getPurePhoneNumber())) {
      return false;
    }
    return bindings.bindIfCurrent(identity, info.getCountryCode(), info.getPurePhoneNumber());
  }

  private static boolean digits(String value) {
    return value != null && value.matches("[0-9]+");
  }

  static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
