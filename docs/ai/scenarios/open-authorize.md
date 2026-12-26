# 第三方平台授权

[场景索引](../business.md) · [依赖与配置](../configuration.md#open) · `WxOpenService`

按[模块说明](../../../weixin-java-open/README.md)接收并验证平台事件、更新 component_verify_ticket。将一次性业务关联标识绑定到已登录租户，生成白名单内的回调地址。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;

class OpenAuthorize {
  static String redirect(WxOpenService open, String callback) throws WxErrorException {
    return open.getWxOpenComponentService().getPreAuthUrl(callback);
  }

  static WxOpenQueryAuthResult exchange(WxOpenService open, String authCode) throws WxErrorException {
    return open.getWxOpenComponentService().getQueryAuth(authCode);
  }
}
```

授权完成后校验租户关联并消费 auth_code。检查返回值与 authorizationInfo，保存授权方 AppID、实际权限集及受保护的刷新凭据。取消授权时停用绑定和后台任务。

## 验收

模拟票据未就绪、重复回调、空授权结果、撤销授权。未经确认不得替换另一租户的绑定。
