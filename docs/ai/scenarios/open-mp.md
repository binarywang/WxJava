# 代公众号读取菜单

[场景索引](../business.md) · [依赖与配置](../configuration.md#open) · `WxOpenService`

从[平台授权记录](open-authorize.md)查已授权公众号 AppID，检查租户、授权状态和菜单权限。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.open.api.WxOpenService;

class OpenMp {
  static WxMpMenu menu(WxOpenService open, String appid) throws WxErrorException {
    return open.getWxOpenComponentService().getWxMpServiceByAppid(appid).getMenuService().menuGet();
  }
}
```

通过平台取得授权方服务，访问结果按平台、授权方和业务租户隔离。权限变更后重新核验，不回退到自有公众号。

## 验收

用两个授权方模拟不同菜单，验证服务选择正确。撤销授权后禁止读取缓存和发起调用。
