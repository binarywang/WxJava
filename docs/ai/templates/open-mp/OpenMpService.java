package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.open.api.WxOpenService;
import org.springframework.stereotype.Service;

@Service
public class OpenMpService {
  public interface Directory {
    // 从已登录会话确定操作人和当前租户，只查该平台下的公众号绑定。无权访问时返回 null。
    Grant find(String component, String session);
  }

  public static final class Grant {
    public final String component, tenant, appId;
    public final long version;
    public final boolean active, canReadMenu;

    public Grant(String component, String tenant, String appId, long version, boolean active, boolean canReadMenu) {
      this.component = component;
      this.tenant = tenant;
      this.appId = appId;
      this.version = version;
      this.active = active;
      this.canReadMenu = canReadMenu;
    }
  }

  private final WxOpenService open;
  private final Directory directory;

  public OpenMpService(WxOpenService open, Directory directory) {
    this.open = open;
    this.directory = directory;
  }

  public WxMpMenu read(String session) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(session)) {
      throw new SecurityException();
    }
    Grant grant = allowed(component, session);
    WxMpMenu menu = open.getWxOpenComponentService().getWxMpServiceByAppid(grant.appId)
        .getMenuService().menuGet();
    Grant latest = allowed(component, session);
    if (!grant.tenant.equals(latest.tenant) || !grant.appId.equals(latest.appId) || grant.version != latest.version) {
      throw new SecurityException();
    }
    return menu;
  }

  private Grant allowed(String component, String session) {
    Grant grant = directory.find(component, session);
    if (grant == null || !component.equals(grant.component) || blank(grant.tenant) || blank(grant.appId)
        || !grant.active || !grant.canReadMenu) {
      throw new SecurityException();
    }
    return grant;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
