# 小程序多租户

[场景索引](../business.md) · [依赖与配置](../configuration.md#ma) · `WxMaMultiServices`

使用 multi Starter。以可信租户键选择服务，示例中的 north 和 south 是业务租户键，不是 AppID。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import me.chanjar.weixin.common.error.WxErrorException;

class MultiTenant {
  static String login(WxMaMultiServices services, String tenant, String code) throws WxErrorException {
    try {
      WxMaService ma = services.getWxMaService(tenant);
      if (ma == null) {
        throw new IllegalArgumentException("未知租户");
      }
      return ma.getUserService().getSessionInfo(code).getOpenid();
    } finally {
      WxMaConfigHolder.remove();
    }
  }
}
```

示例在顶层请求内完成选择与调用。共享模式下切勿将已选择的服务跨线程保存。将非空 OpenID 与租户及实际 AppID 一起用于业务绑定。参见[多租户模式](../../../spring-boot-starters/MULTI_TENANT_MODE_IMPROVEMENT.md)。

## 验收

用两个租户交替登录，再模拟未知租户和登录异常。验证后续请求不会使用前一租户的配置。
