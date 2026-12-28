package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import me.chanjar.weixin.common.error.WxErrorException;

public final class IdentityAdapter {
  public static String login(WxMaService wx, Bindings accounts, String code) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(code)) {
      throw new IllegalArgumentException("缺少应用或登录码");
    }
    WxMaJscode2SessionResult identity = wx.getUserService().getSessionInfo(code);
    if (identity == null || blank(identity.getOpenid())) {
      throw new IllegalArgumentException("缺少登录身份");
    }
    return accounts.issue(appId, identity.getOpenid());
  }

  public static boolean bind(WxMaService wx, Bindings accounts, String session, String phoneCode)
      throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(session) || blank(phoneCode)) {
      return false;
    }
    String openId = accounts.openId(session, appId);
    if (blank(openId)) {
      return false;
    }
    WxMaPhoneNumberInfo phone = wx.getUserService().getPhoneNumber(phoneCode, openId);
    if (phone == null) {
      return false;
    }
    String country = phone.getCountryCode();
    String number = phone.getPurePhoneNumber();
    if (country == null || !country.matches("[0-9]+") || number == null || !number.matches("[0-9]+")) {
      return false;
    }
    return accounts.bind(session, appId, openId, country, number);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
