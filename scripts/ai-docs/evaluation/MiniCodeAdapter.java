package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;

public final class MiniCodeAdapter {
  public static byte[] generate(WxMaService wx, CodeStore store, String user, String linkId) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(user) || blank(linkId)) {
      throw new IllegalArgumentException("缺少应用、用户或业务链接");
    }
    CodeStore.Link link = store.resolve(user, appId, linkId);
    if (link == null) {
      return null;
    }
    if (link.scene == null || !link.scene.matches("[A-Za-z0-9_-]{1,32}")
        || link.page == null || !link.page.matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
      throw new IllegalArgumentException("无效的业务链接");
    }
    byte[] cached = store.get(appId, "release", link.page, link.scene);
    if (cached != null) {
      return cached;
    }
    byte[] image = wx.getQrcodeService().createWxaCodeUnlimitBytes(link.scene, link.page, true, "release",
        430, true, null, false);
    if (image == null || image.length == 0) {
      throw new IllegalStateException("未取得小程序码");
    }
    store.put(appId, "release", link.page, link.scene, image);
    return image;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
