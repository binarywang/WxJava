# 代公众号读取菜单

[场景索引](../README.md) · [依赖与配置](../configuration.md#open) · `WxOpenService`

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

## 接入 Spring MVC

输入 `plan "第三方平台授权后代公众号读取菜单"` 可按顺序获取授权和查询两步计划。按实际依赖版本导出[菜单预览模板](../templates/open-mp/OpenMpController.java)。需要同时验证管理员授权入口时，在 `open-mp` 后追加 `open-authorize`，两个模板共用开放平台 Starter。

```shell
python3 scripts/ai-docs/wxjava.py template open-mp --maven-sdk 4.8.7.B --dest /tmp/wxjava-open-menu
```

- 实现 [OpenMpService.Directory](../templates/open-mp/OpenMpService.java)。每次 `find` 都用服务端会话验证登录人、租户和菜单读取权限，返回不可变的授权快照。查询前后两次读取都要反映最新授权，避免同一事务的快照或过期缓存掩盖撤权。SDK 会按 AppID 缓存公众号服务对象，拿到对象本身无法证明授权有效。
- 登录后访问 `GET /wechat/open/mp/menu`，无需传租户或 AppID。200 返回 `ordinary` 和 `conditional`，仅展示按钮名称和子按钮名称。渲染时按文本处理。模板不返回跳转地址、事件键或匹配规则，也不发布菜单。
- 204 表示当前没有菜单，403 表示无权读取或授权发生变化，502 表示 SDK 调用失败。后两种情况清空页面旧数据，重新核对授权，禁止退回自有公众号或其他租户的菜单。

## 验收

先运行[模板的 MockMvc 测试](../templates/open-mp/OpenMpTest.java)。为同一租户切换两个授权方，确认返回各自的菜单和个性化菜单。撤权后不得再请求，查询期间重新授权也应丢弃旧结果。见[代公众号菜单离线评测](../evaluation.md#代公众号读取菜单)。
