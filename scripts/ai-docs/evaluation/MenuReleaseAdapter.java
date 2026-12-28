package example;

import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;

public final class MenuReleaseAdapter {
  public static WxMpMenu preview(WxMpService wx) throws WxErrorException {
    return wx.getMenuService().menuGet();
  }

  public static boolean publish(WxMpService wx, MenuChanges changes, String operator, String changeId)
      throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(operator) || blank(changeId)) {
      return false;
    }
    MenuChanges.Change change = changes.claim(operator, appId, changeId);
    if (change == null) {
      return false;
    }
    WxMpMenu previous = preview(wx);
    changes.backup(change, previous == null ? null : previous.toJson());
    WxMenu approved = WxMenu.fromJson(change.approvedJson);
    wx.getMenuService().menuCreate(approved);
    WxMpMenu actual = preview(wx);
    return actual != null && actual.getMenu() != null
        && approved.getButtons().equals(actual.getMenu().getButtons());
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
