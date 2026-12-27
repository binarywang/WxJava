# 代小程序生成小程序码

[场景索引](../business.md) · [依赖与配置](../configuration.md#open) · `WxOpenService`

使用授权方小程序的 AppID。先核验当前租户的[授权记录](open-authorize.md)和业务权限。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;

class OpenMiniapp {
  static byte[] generate(WxOpenService open, String appid, String scene, String page)
      throws WxErrorException {
    WxMaService ma = open.getWxOpenComponentService().getWxMaServiceByAppid(appid);
    return ma.getQrcodeService().createWxaCodeUnlimitBytes(scene, page, true, "release",
        430, true, null, false);
  }
}
```

页面须属于目标小程序；按授权方隔离 scene 映射及[小程序码](miniapp-code.md)缓存。

## 验收

同一页面分别选择两个授权方，确保服务、缓存和码对应正确。权限不足时终止，不切换到平台自身。
