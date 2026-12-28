# 企业微信网页授权

[场景索引](../business.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

适用于企业微信应用内的网页。在应用后台配置可信域名。由服务端生成短期、单次、与浏览器会话绑定的 state，回调地址来自白名单。

[WxCpOAuth2ServiceImpl](../../../weixin-java-cp/src/main/java/me/chanjar/weixin/cp/api/impl/WxCpOAuth2ServiceImpl.java) 的双参数方法默认使用 `snsapi_base`。[公众号网页授权](mp-oauth.md)也使用这个范围。请按入口选择服务，企业成员登录用下方的 `getUserInfo(code)` 核对身份。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;

class CpOauth {
  static String authorize(WxCpService cp, String callback, String state) {
    return cp.getOauth2Service().buildAuthorizationUrl(callback, state);
  }

  static WxCpOauth2UserInfo exchange(WxCpService cp, String code) throws WxErrorException {
    return cp.getOauth2Service().getUserInfo(code);
  }
}
```

回调先校验并消费 state，再调用 exchange。按企业和成员身份匹配业务账号，无有效成员身份时不可签发内部会话。

## 验收

验证跨会话、过期及重复 state 不触发换取身份。模拟非成员访问，确认拒绝进入内部系统。
