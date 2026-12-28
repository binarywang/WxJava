# 代公众号读取菜单

[场景索引](../business.md) · [依赖与配置](../configuration.md#open) · `WxOpenService`

从登录上下文取租户，选择服务端配置的 `WxOpenService`。通过[平台授权记录](open-authorize.md)按平台 AppID 和租户查找有效公众号绑定。示例假设每个租户在该平台只绑定一个公众号，多账号系统还需按本地绑定编号筛选并核对归属。

`Directory` 是业务接口。用数据库或授权服务实现 `findAllowed`，只返回当前有效且有菜单读取权限的公众号，其他情况返回 null。每次授权、撤销、权限或绑定变化都要更新版本，重新授权也不能复用旧版本。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.open.api.WxOpenService;

class OpenMp {
  static final class Binding {
    final String appId;
    final long version;

    Binding(String appId, long version) {
      this.appId = appId;
      this.version = version;
    }
  }

  interface Directory {
    Binding findAllowed(String component, String tenant);
  }

  static WxMpMenu menu(WxOpenService open, Directory directory, String tenant) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (component == null || component.trim().isEmpty() || tenant == null || tenant.trim().isEmpty()) {
      throw new SecurityException();
    }
    Binding grant = directory.findAllowed(component, tenant);
    if (grant == null || grant.appId == null || grant.appId.trim().isEmpty()) {
      throw new SecurityException();
    }
    WxMpMenu menu = open.getWxOpenComponentService().getWxMpServiceByAppid(grant.appId)
        .getMenuService().menuGet();
    Binding latest = directory.findAllowed(component, tenant);
    if (latest == null || grant.version != latest.version || !grant.appId.equals(latest.appId)) {
      throw new SecurityException();
    }
    return menu;
  }
}
```

当前 [菜单实现](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/WxMpMenuServiceImpl.java)将微信错误码 `46003` 转为 null，表示没有菜单。调用方应分别处理空菜单、拒绝访问和 SDK 异常，避免回退到其他公众号。若业务层缓存菜单，按平台、租户、授权方和授权版本隔离，读取前仍要查验权限。

## 验收

为同一租户切换两个授权方，确认返回各自的菜单和个性化菜单。撤权后不得再请求，查询期间重新授权也应丢弃旧结果。见[代公众号菜单离线评测](../evaluation.md#代公众号读取菜单)。
