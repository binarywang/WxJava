package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class MiniappPhoneService {
  public interface Phones {
    /** Look up the authenticated user's binding in this application, or return null. */
    String openId(String user, String appId);

    /** In one transaction, recheck the binding and ownership before any change.
     * Reject conflicts without merging accounts or replacing a previous binding.
     */
    boolean bind(String user, String appId, String openId, String country, String number);
  }

  private final WxMaService wx;
  private final Phones phones;

  public MiniappPhoneService(WxMaService wx, Phones phones) {
    this.wx = wx;
    this.phones = phones;
  }

  public boolean bind(String user, String phoneCode) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(user) || blank(phoneCode)) {
      return false;
    }
    String openId = phones.openId(user, appId);
    if (blank(openId)) {
      return false;
    }
    WxMaPhoneNumberInfo info = wx.getUserService().getPhoneNumber(phoneCode, openId);
    if (info == null || !digits(info.getCountryCode()) || !digits(info.getPurePhoneNumber())) {
      return false;
    }
    return phones.bind(user, appId, openId, info.getCountryCode(), info.getPurePhoneNumber());
  }

  private static boolean digits(String value) {
    return value != null && value.matches("[0-9]+");
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
