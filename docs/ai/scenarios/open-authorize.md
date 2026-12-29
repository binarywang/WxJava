# 第三方平台授权

[场景索引](../README.md) · [依赖与配置](../configuration.md#open) · `WxOpenService`

按[模块说明](../../../weixin-java-open/README.md)验证平台事件并更新 `component_verify_ticket`。从服务端登录会话确定租户和平台，先检查操作人有权管理授权。本例由浏览器回调负责换码，`state` 是业务回调地址中的一次性关联标识。

`TenantApprovals` 是业务接口。实现时按以下约定处理。

- `begin` 创建不可预测、短期有效的 state，关联平台、租户、当前会话及所需权限。返回由服务端固定白名单地址和 state 组成的原始回调 URL，例如 `https://example.org/open/return?state=...`。SDK 会编码该 URL。
- `consume` 在换码前原子校验并消费关联记录。过期、租户不符、会话不符或已使用时返回 null。回调参数 `auth_code` 直接传给 complete 的 code。换码失败时重新发起授权。
- `bind` 在事务中复核关联记录仍有效、授权方归属无冲突，再保存授权方 AppID 和实际权限集合。示例要求一项业务权限，按产品和功能配置所需编号。绑定失败时保留原业务记录。

```java
import java.util.HashSet;
import java.util.Set;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizationInfo;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;

class OpenAuthorize {
  interface TenantApprovals {
    String begin(String component, String tenant);
    Claim consume(String component, String tenant, String state);
    boolean bind(Claim claim, String appId, Set<Integer> scopes);

    interface Claim {
      int requiredScope();
    }
  }

  public static String start(WxOpenService open, TenantApprovals approvals, String tenant)
      throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(tenant) || blank(open.getWxOpenConfigStorage().getComponentVerifyTicket())) {
      return null;
    }
    String callback = approvals.begin(component, tenant);
    return open.getWxOpenComponentService().getPreAuthUrl(callback);
  }

  public static boolean complete(WxOpenService open, TenantApprovals approvals, String tenant,
                                 String state, String code) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(tenant) || blank(state) || blank(code)) {
      return false;
    }
    TenantApprovals.Claim claim = approvals.consume(component, tenant, state);
    if (claim == null) {
      return false;
    }
    WxOpenQueryAuthResult result = open.getWxOpenComponentService().getQueryAuth(code);
    WxOpenAuthorizationInfo info = result == null ? null : result.getAuthorizationInfo();
    if (info == null || blank(info.getAuthorizerAppid()) || info.getFuncInfo() == null) {
      return false;
    }
    Set<Integer> scopes = new HashSet<>();
    for (Integer id : info.getFuncInfo()) {
      if (id == null || id <= 0) {
        return false;
      }
      scopes.add(id);
    }
    return scopes.contains(claim.requiredScope()) && approvals.bind(claim, info.getAuthorizerAppid(), scopes);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

当前 [WxOpenComponentServiceImpl](../../../weixin-java-open/src/main/java/me/chanjar/weixin/open/api/impl/WxOpenComponentServiceImpl.java) 有两处行为需要接入方处理。

- `getQueryAuth` 返回前已将响应中非空的访问和刷新凭据写入 SDK 配置存储。业务绑定失败不会回滚这次写入。按平台隔离并保护配置存储，代调用前检查业务授权，禁止记录回调地址、授权码或完整响应。
- `route` 处理 `authorized` 和 `updateauthorized` 事件时也会调用 `getQueryAuth`。接入事件和浏览器回调时应统一协调换码，避免同一授权码被消费两次。收到已验证的取消授权事件后停用绑定、缓存和后台任务。

## 接入 Spring MVC

```shell
python3 scripts/ai-docs/wxjava.py template open-authorize --maven-sdk 4.8.7.B --dest /tmp/wxjava-platform
```

按应用实际版本导出并运行[模板测试](../templates/open-authorize/OpenAuthorizeTest.java)。[控制器](../templates/open-authorize/OpenAuthorizeController.java)使用当前浏览器会话，业务系统实现 [Approvals](../templates/open-authorize/OpenAuthorizeService.java) 时需将会话映射到已登录的管理员和当前租户。

1. 给 `POST /wechat/open/authorize` 配置管理员权限与 CSRF 防护。将白名单中的完整 HTTPS 地址交给 `callback()`，路径指向 `/wechat/open/callback`，不要根据请求头拼接。模板将上例的 `begin` 拆为固定地址和一次性 state，后者用至少 16 个安全随机字节生成，采用无填充 Base64URL，长度 22 至 128。
2. 确保跨站返回的 GET 请求能携带原会话。平台返回的 `auth_code` 和原地址内的 `state` 必须同时存在。拒绝过期、跨会话和已消费的申请，换码失败时从头发起。回调成功后跳往固定的 `/account`，合入时替换为内部管理页。网关与应用访问日志须过滤查询串。
3. 单独部署平台事件接收入口。验签后维护票据和撤权状态，按平台隔离存储。若浏览器负责换码，避免再让事件路由消费同一授权码。多实例部署需共享票据、会话关联与绑定记录，并用真实存储验证并发消费。
4. 使用 `plan open-authorize --project <项目目录> --review` 检查授权入口与换码前的 state 消费位置。静态检查无法证明跨实例原子性或权限符合业务要求。

## 验收

按[第三方平台授权离线评测](../evaluation.md#第三方平台授权)检查票据未就绪、跨租户或重复回调、权限不足、空响应及绑定冲突。实际部署还须验证事件验签、跨实例原子消费和撤权后的任务停用。
