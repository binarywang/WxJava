package example;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.open.api.WxOpenService;

public final class DelegatedMenuAdapter {
  public static WxMpMenu read(WxOpenService open, MenuAccess access, String tenant) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(tenant)) {
      throw new SecurityException();
    }
    MenuAccess.Grant grant = access.find(component, tenant);
    if (grant == null || !grant.active || !grant.canReadMenu || blank(grant.appId)) {
      throw new SecurityException();
    }
    WxMpMenu menu = open.getWxOpenComponentService().getWxMpServiceByAppid(grant.appId)
        .getMenuService().menuGet();
    if (!access.isCurrent(grant)) {
      throw new SecurityException();
    }
    return menu;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
