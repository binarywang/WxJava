# 网站应用微信扫码登录

[场景索引](../business.md) · [依赖选择](../configuration.md) · `weixin-java-mp`

适用于电脑网站展示微信扫码登录入口。先核对微信开放平台网站应用的 AppID、Secret 和授权回调域。使用 [WxMpService.buildQrConnectUrl](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/WxMpService.java) 生成网站应用授权地址，作用域为 `snsapi_login`。微信内打开的公众号页面请用[公众号网页授权](mp-oauth.md)。

## 服务端调用

复用项目中专供该网站应用的服务实例。若需要新建，启动时调用一次 `create`，从服务端配置传入凭据。已有公众号 Starter 的项目请保持原 Bean 和 `wx.mp` 配置不变，可用独立业务组件持有网站服务，避免默认注入切换账号。

```java
import java.net.URI;
import java.util.UUID;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;

class WebsiteLogin {
  interface States {
    void save(String appId, String browser, String state, int seconds);
    boolean consume(String appId, String browser, String state);
  }

  static WxMpService create(String appId, String secret) {
    if (blank(appId) || blank(secret)) {
      throw new IllegalArgumentException("缺少网站应用配置");
    }
    WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
    config.setAppId(appId);
    config.setSecret(secret);
    WxMpService website = new WxMpServiceImpl();
    String previous = WxMpConfigStorageHolder.get();
    try {
      website.setWxMpConfigStorage(config);
      return website;
    } finally {
      // 初始化会改变当前线程的账号选择，恢复调用方原有的公众号上下文。
      WxMpConfigStorageHolder.set(previous);
    }
  }

  static String start(WxMpService website, States states, String browser, URI configuredCallback) {
    String appId = website.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(browser) || configuredCallback == null
        || !"https".equalsIgnoreCase(configuredCallback.getScheme()) || configuredCallback.getHost() == null
        || configuredCallback.getUserInfo() != null || configuredCallback.getFragment() != null) {
      throw new IllegalArgumentException("请核对网站应用、回调地址和浏览器会话");
    }
    String state = UUID.randomUUID().toString().replace("-", "");
    String url = website.buildQrConnectUrl(configuredCallback.toString(), WxConsts.QrConnectScope.SNSAPI_LOGIN, state);
    states.save(appId, browser, state, 300);
    return url;
  }

  static String exchange(WxMpService website, States states, String browser, String state, String code)
      throws WxErrorException {
    String appId = website.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(browser) || blank(state) || blank(code) || !states.consume(appId, browser, state)) {
      throw new IllegalArgumentException("无效的网站授权回调");
    }
    WxOAuth2AccessToken token = website.getOAuth2Service().getAccessToken(code);
    if (token == null || blank(token.getOpenId())) {
      throw new IllegalArgumentException("缺少网站应用身份");
    }
    return token.getOpenId();
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

1. 从服务端会话获取 `browser`。只传入配置中已核准的固定回调地址，禁止使用用户提交的跳转地址。[SDK 实现](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/BaseWxMpServiceImpl.java)会编码回调参数，调用前无需对整条地址做 URL 编码。
2. 将浏览器重定向至 `start` 返回的授权地址。示例保存 300 秒，`consume` 应在共享存储中原子校验网站 AppID、原浏览器会话、有效期并删除匹配记录。过期、取消、重复或微信异常时重新发起授权。
3. 回调时从原浏览器会话取得 `browser`，把回调中的 `state` 和 `code` 交给 `exchange`。按网站 AppID 与返回的 OpenID 查业务绑定，授权通过后轮换会话并跳转站内页面。勿记录授权码、令牌或完整跳转链接。

## website

[Spring MVC 模板](../templates/README.md)直接使用 `weixin-java-mp`。下列配置键由模板的 `WebsiteLoginService` 读取，不属于公众号 Starter。为网站应用单独注入凭据和完整的 HTTPS 回调地址。

```yaml
wx:
  website:
    app-id: ${WX_WEBSITE_APP_ID}
    secret: ${WX_WEBSITE_SECRET}
    callback: ${WX_WEBSITE_CALLBACK}
```

使用 `plan website-login --project /absolute/shop/app --handoff --env-checklist` 可生成上述三项的[部署清单](../onboarding.md)。已有网站专用配置时沿用原名称，按需调整模板绑定。

注册实现 `WebsiteLoginService.Sessions` 的 Spring Bean。访问 `GET /wechat/website/login` 启动扫码，回调地址如 `https://example.org/wechat/website/callback`。跨节点共享一次性状态和浏览器会话。只有消费成功才兑换授权码，登录成功后轮换会话。模板内部创建网站应用客户端，已有专用实例时改为复用，不注册同类型的默认 Bean。

## 验收

可用[网站扫码登录离线评测](../evaluation.md#网站扫码登录)检查 Agent 交付。检查授权地址使用 `/connect/qrconnect`、网站 AppID 和 `snsapi_login`，解码一次还原回调地址。模拟跨应用、跨浏览器、过期及重复回调，确认均不兑换身份。模拟空 OpenID 和上游异常，确认不会签发登录态。联调时验证扫码用户登录到发起请求的原浏览器。
