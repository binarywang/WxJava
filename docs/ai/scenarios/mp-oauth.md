# 公众号网页授权登录

[接入准备](../README.md) · [单账号配置](../configuration.md#mp) · [WxMpService](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/WxMpService.java)

适用于微信内打开的公众号网页。在公众号后台配置网页授权域名。服务端从固定白名单选择回调 URL，生成随机一次性 state，绑定浏览器会话并设置短有效期。

示例和模板使用 `snsapi_base`，只获取登录身份。需要用户资料时另行确认 `snsapi_userinfo` 授权，核对 [WxOAuth2Service](../../../weixin-java-common/src/main/java/me/chanjar/weixin/common/service/WxOAuth2Service.java) 的 `getUserInfo`。企业微信应用内的页面请用[企业微信网页授权](cp-oauth.md)。

## 服务端调用

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

class MpOauth {
  static String authorize(WxMpService service, String callback, String state) {
    return service.getOAuth2Service().buildAuthorizationUrl(callback, "snsapi_base", state);
  }

  // 仅在回调端已校验并原子消费 state 后调用
  static String exchange(WxMpService service, String code) throws WxErrorException {
    return service.getOAuth2Service().getAccessToken(code).getOpenId();
  }
}
```

浏览器跳转到 authorize 返回的地址。回调缺 code、state 失效或会话不匹配时立即终止。用公众号 AppID 和非空 OpenID 查绑定，建立业务会话后跳转到允许的站内页面。不要把授权令牌放进跳转 URL。

## 验收

Mock 授权服务，确认错误、跨会话及重复 state 均不会换取令牌。微信内打开授权入口，验证回跳后能访问登录页之后的业务页面。
