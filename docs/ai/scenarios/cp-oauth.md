# 企业微信网页授权

[场景索引](../business.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

适用于企业微信应用内的网页。在应用后台配置可信域名。由服务端生成短期、单次、与浏览器会话绑定的 state，回调地址来自白名单。

[WxCpOAuth2ServiceImpl](../../../weixin-java-cp/src/main/java/me/chanjar/weixin/cp/api/impl/WxCpOAuth2ServiceImpl.java) 的双参数方法默认使用 `snsapi_base`。[公众号网页授权](mp-oauth.md)也使用这个范围。请按入口选择服务，企业成员登录用下方的 `getUserInfo(code)` 核对身份。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;

class CpOauth {
  interface States {
    // 在共享存储中原子校验归属、有效期并消费，未匹配时返回 false。
    boolean consume(String corpId, Long agentId, String browser, String state);
  }

  static String authorize(WxCpService cp, String callback, String state) {
    if (blank(state)) {
      throw new IllegalArgumentException("缺少授权状态");
    }
    return cp.getOauth2Service().buildAuthorizationUrl(callback, state);
  }

  static String exchange(WxCpService cp, States states, String browser, String state, String code)
      throws WxErrorException {
    String corpId = cp.getWxCpConfigStorage().getCorpId();
    Number configuredAgent = cp.getWxCpConfigStorage().getAgentId();
    Long agentId = configuredAgent == null ? null : configuredAgent.longValue();
    if (blank(corpId) || agentId == null || blank(browser) || blank(state) || blank(code)
        || !states.consume(corpId, agentId, browser, state)) {
      throw new IllegalArgumentException("无效的授权回调");
    }
    WxCpOauth2UserInfo member = cp.getOauth2Service().getUserInfo(code);
    if (member == null || blank(member.getUserId())) {
      throw new IllegalArgumentException("缺少企业成员身份");
    }
    return member.getUserId();
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

`getAgentId()` 在 4.1.0 和 4.8.0 返回 `Integer`，当前源码返回 `Long`。示例通过 `Number` 接收并保留空值，统一用 `Long` 作为会话中的应用标识。不要将较大的应用 ID 截断为 `int`。

跳转前保存企业 ID、应用 ID、原浏览器会话标识、随机 state 和过期时间。回调时从服务端会话取得 `browser`，将原始 state 和 code 传给 `exchange`，由它调用业务系统实现的 `States.consume`。兑换失败时重新发起授权。

按企业 ID 和返回的成员 UserID 查找业务账号，并核对其访问权限。仅返回 OpenID 或外部联系人身份时，不可签发内部会话。

## Spring MVC 接入

单账号项目可在 WxJava 根目录或解压后的文档包中导出[完整模板](../templates/README.md)。以下命令生成独立测试工程，目标目录须尚不存在。

```sh
python3 -B scripts/ai-docs/wxjava.py template cp-oauth --maven-sdk 4.8.7.B --dest target/cp-login
mvn -f target/cp-login/pom.xml test
```

业务系统沿用[企业微信配置](../configuration.md#cp)，实现 [CpOauthService.Sessions](../templates/cp-oauth/CpOauthService.java)。它的 `consumeState` 对应上面的 `States.consume`。访问 `/wechat/cp/login` 发起授权，回调地址固定为业务域名下的 `/wechat/cp/callback`。成功时轮换浏览器会话并跳转站内页面。与 `cp-message` 一起导出时共用一份配置。

项目直接依赖 `weixin-java-cp:4.1.0` 时，省略 `--maven-sdk` 导出源码，复用项目现有的 `WxCpService` 和 Spring MVC 测试依赖。该版本的 `wx-java-cp-spring-boot-starter` 在 Maven 中央仓库无法解析。

## 验收

验证跨会话、过期及重复 state 不触发换取身份。模拟非成员访问，确认拒绝进入内部系统。
