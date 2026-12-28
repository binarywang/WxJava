package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class MiniappCodeService {
  private static final String ENVIRONMENT = "release";

  public interface Store {
    /** Check current access on every request, returning null when denied. */
    Link resolve(String user, String appId, String linkId);

    /** Return a copy of the image, or null on a miss. */
    byte[] get(String appId, String environment, String page, String scene);

    /** Cache a copy under all four key components. */
    void put(String appId, String environment, String page, String scene, byte[] image);
  }

  public static final class Link {
    public final String page;
    public final String scene;

    public Link(String page, String scene) {
      this.page = page;
      this.scene = scene;
    }
  }

  private final WxMaService wx;
  private final Store store;

  public MiniappCodeService(WxMaService wx, Store store) {
    this.wx = wx;
    this.store = store;
  }

  public byte[] generate(String user, String linkId) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(user) || blank(linkId)) {
      throw new IllegalArgumentException("缺少应用、用户或业务链接");
    }
    Link link = store.resolve(user, appId, linkId);
    if (link == null) {
      return null;
    }
    if (link.scene == null || !link.scene.matches("[A-Za-z0-9_-]{1,32}")
        || link.page == null || !link.page.matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
      throw new IllegalArgumentException("无效的业务链接");
    }
    byte[] cached = store.get(appId, ENVIRONMENT, link.page, link.scene);
    if (cached != null && cached.length > 0) {
      return cached;
    }
    byte[] image = wx.getQrcodeService().createWxaCodeUnlimitBytes(link.scene, link.page, true, ENVIRONMENT,
        430, true, null, false);
    if (image == null || image.length == 0) {
      throw new WxErrorException("未取得小程序码");
    }
    store.put(appId, ENVIRONMENT, link.page, link.scene, image);
    return image;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
