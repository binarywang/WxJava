# 公众号网页授权登录

[接入准备](../README.md) · [单账号配置](../configuration.md#mp) · [WxMpService](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/WxMpService.java)

适用于微信内打开的公众号网页。在公众号后台配置网页授权域名。服务端从固定白名单选择回调 URL，生成随机一次性 state，绑定浏览器会话并设置短有效期。

示例和模板使用 `snsapi_base`，只获取登录身份。需要用户资料时另行确认 `snsapi_userinfo` 授权，核对 [WxOAuth2Service](../../../weixin-java-common/src/main/java/me/chanjar/weixin/common/service/WxOAuth2Service.java) 的 `getUserInfo`。企业微信应用内的页面请用[企业微信网页授权](cp-oauth.md)。

## 服务端调用

```java
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

class MpOauth {
  interface States {
    // 在共享存储中原子校验归属、有效期并消费，未匹配时返回 false。
    boolean consume(String appId, String browser, String state);
  }

  static String authorize(WxMpService service, String callback, String state) {
    if (blank(state)) {
      throw new IllegalArgumentException("缺少授权状态");
    }
    return service.getOAuth2Service().buildAuthorizationUrl(callback, "snsapi_base", state);
  }

  static String exchange(WxMpService service, States states, String browser, String state, String code)
      throws WxErrorException {
    String appId = service.getWxMpConfigStorage().getAppId();
    if (blank(appId) || blank(browser) || blank(state) || blank(code) || !states.consume(appId, browser, state)) {
      throw new IllegalArgumentException("无效的授权回调");
    }
    WxOAuth2AccessToken token = service.getOAuth2Service().getAccessToken(code);
    if (token == null || blank(token.getOpenId())) {
      throw new IllegalArgumentException("缺少公众号身份");
    }
    return token.getOpenId();
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

跳转前保存 AppID、原浏览器会话标识、随机 state 和过期时间。回调时从服务端会话取得 `browser`，通过 `States` 复用现有存储，不能从 URL 读取会话标识。缺 code、state 失效或会话不匹配时立即终止。兑换失败时重新发起授权。

用公众号 AppID 和非空 OpenID 查绑定，建立业务会话后跳转到允许的站内页面。不要把授权令牌放进跳转 URL。完整的入口和回调见 [Spring MVC 模板](../templates/mp-oauth/MpOauthService.java)。

## 验收

可用[公众号网页授权离线评测](../evaluation.md#公众号网页授权登录)验证 Agent 交付。Mock 授权服务，确认错误、跨会话及重复 state 均不会换取令牌。微信内打开授权入口，验证回跳后能访问登录页之后的业务页面。
