# 小程序多租户

[场景索引](../business.md) · [依赖与配置](../configuration.md#ma) · `WxMaMultiServices`

下方示例使用 Spring Boot 多账号 Starter。服务端根据已验证的业务上下文选择租户键（例如 `north` 和 `south`），再从所选服务读取实际 AppID。不要直接使用客户端提交的租户、AppID 或 OpenID 确定绑定。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import me.chanjar.weixin.common.error.WxErrorException;

class MultiTenant {
  static final class Identity {
    final String tenant;
    final String appId;
    final String openId;

    Identity(String tenant, String appId, String openId) {
      this.tenant = tenant;
      this.appId = appId;
      this.openId = openId;
    }
  }

  static Identity login(WxMaMultiServices services, String tenant, String code) throws WxErrorException {
    try {
      if (blank(tenant) || blank(code)) {
        throw new IllegalArgumentException("缺少租户或登录码");
      }
      WxMaService ma = services.getWxMaService(tenant);
      if (ma == null) {
        throw new IllegalArgumentException("未知租户");
      }
      WxMaConfig config = ma.getWxMaConfig();
      String appId = config == null ? null : config.getAppid();
      if (blank(appId)) {
        throw new IllegalStateException("未配置租户 AppID");
      }
      WxMaJscode2SessionResult session = ma.getUserService().getSessionInfo(code);
      String openId = session == null ? null : session.getOpenid();
      if (blank(openId)) {
        throw new IllegalArgumentException("缺少登录身份");
      }
      return new Identity(tenant, appId, openId);
    } finally {
      WxMaConfigHolder.remove();
    }
  }

  private static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
```

已有原生 SDK 或 Solon 项目可用 `plan --verify` 取得与依赖一致的登录示例。预检只编译示例，不启动业务应用。

- 原生 SDK 使用服务端维护的 `Map<String, WxMaService>`，每个租户对应独立配置的服务实例。未知租户返回空值并拒绝登录，不回退到默认服务。
- Solon 多账号插件 `wx-java-miniapp-multi-solon-plugin` 使用 `com.binarywang.solon.wxjava.miniapp.service.WxMaMultiServices`。按[插件说明](../../../solon-plugins/wx-java-miniapp-multi-solon-plugin/README.md)核对 `app.properties` 的 `wx.ma.apps` 配置。不要在 Solon 中引入 Spring MVC 模板。

在服务端用返回的 `(tenant, appId, openId)` 查绑定，再由业务系统签发会话。不要返回原始登录结果或记录 session_key。

示例在顶层请求内完成选择与清理。[共享模式](../../../spring-boot-starters/MULTI_TENANT_MODE_IMPROVEMENT.md)下，异步任务必须在执行线程重新选择租户。嵌套调用须保存并恢复外层选择。

[Spring MVC 模板](../templates/README.md#小程序多租户登录)使用服务端请求属性 `verifiedTenant` 选择租户。可导出 Controller、Service、配置和双租户登录测试。

登录后还要绑定手机号时，按[多租户绑定示例](../examples/miniapp-login/MultiTenantPhone.java)在新请求中重新选择服务。先核对会话和当前账号绑定，再调用[手机号指南](miniapp-phone.md)中的 `MiniappPhone.resolve`。用[离线测试](../examples/miniapp-login/MultiTenantPhoneTest.java)检查跨租户请求是否在兑换授权码之前被拒绝。

## 验收

在同一线程交替登录两个租户，令两个应用返回相同 OpenID，验证得到不同的绑定键。空白租户或登录码不能触发服务选择，未知租户或缺少 AppID 时不能兑换登录码。模拟空响应、空白 OpenID 和 SDK 异常，确认全部拒绝登录且清理线程选择。参见[离线用例](../examples/business/BusinessScenariosTest.java)。
