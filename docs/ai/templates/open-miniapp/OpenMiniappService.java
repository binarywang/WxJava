package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;
import org.springframework.stereotype.Service;

@Service
public class OpenMiniappService {
  public interface Grants {
    // 核对登录会话、当前租户、平台授权和链接权限。无权生成时返回 null。
    Route resolve(String component, String session, String link);
    // 复核会话和完整映射版本。失效抛出 SecurityException，未命中返回 null。
    byte[] cached(String session, Route route);
    // 同一事务复核权限和映射版本后再保存，撤权或换绑返回 false。
    boolean publish(String session, Route route, byte[] image);
  }

  public static final class Route {
    public final String component, tenant, link, appId, page, scene, bindingVersionId;

    public Route(String component, String tenant, String link, String appId,
                 String page, String scene, String bindingVersionId) {
      this.component = component;
      this.tenant = tenant;
      this.link = link;
      this.appId = appId;
      this.page = page;
      this.scene = scene;
      this.bindingVersionId = bindingVersionId;
    }
  }

  private final WxOpenService open;
  private final Grants grants;

  public OpenMiniappService(WxOpenService open, Grants grants) {
    this.open = open;
    this.grants = grants;
  }

  public byte[] generate(String session, String link) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(session) || blank(link)) {
      throw new SecurityException();
    }
    Route route = grants.resolve(component, session, link);
    if (route == null || !component.equals(route.component) || !link.equals(route.link)
        || blank(route.tenant) || blank(route.appId) || blank(route.bindingVersionId)) {
      throw new SecurityException();
    }
    String page = route.page;
    String scene = route.scene;
    if (scene == null || !scene.matches("[A-Za-z0-9_-]{1,32}")
        || page == null || !page.matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
      throw new IllegalArgumentException("无效的业务链接");
    }
    byte[] cached = grants.cached(session, route);
    if (cached != null && cached.length > 0) {
      return cached.clone();
    }
    WxMaService ma = open.getWxOpenComponentService().getWxMaServiceByAppid(route.appId);
    byte[] image = ma.getQrcodeService().createWxaCodeUnlimitBytes(scene, page, true, "release",
        430, true, null, false);
    if (image == null || image.length == 0) {
      throw new WxErrorException("未取得小程序码");
    }
    if (!grants.publish(session, route, image.clone())) {
      throw new SecurityException();
    }
    return image;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
