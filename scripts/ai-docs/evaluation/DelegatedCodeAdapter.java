package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;

public final class DelegatedCodeAdapter {
  public static byte[] generate(WxOpenService open, CodeGrants grants, String tenant, String link)
      throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(tenant) || blank(link)) {
      throw new IllegalArgumentException();
    }
    CodeGrants.Route route = grants.resolve(component, tenant, link);
    if (route == null) {
      throw new SecurityException();
    }
    String scene = route.scene;
    String page = route.page;
    if (blank(route.appId) || scene == null || !scene.matches("[A-Za-z0-9_-]{1,32}")
        || page == null || !page.matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
      throw new IllegalArgumentException();
    }
    byte[] cached = grants.cached(route);
    if (cached != null) {
      return cached;
    }
    WxMaService ma = open.getWxOpenComponentService().getWxMaServiceByAppid(route.appId);
    byte[] image = ma.getQrcodeService().createWxaCodeUnlimitBytes(scene, page, true, "release",
        430, true, null, false);
    if (image == null || image.length == 0) {
      throw new IllegalStateException();
    }
    if (!grants.publish(route, image)) {
      throw new SecurityException();
    }
    return image;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
