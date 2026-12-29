# 代小程序生成小程序码

[场景索引](../README.md) · [依赖与配置](../configuration.md#open) · `WxOpenService`

从登录上下文选取租户和开放平台服务，前端只提交业务链接编号。示例的 `CodeGrants` 由业务系统实现，参考[内存测试组件](../../../scripts/ai-docs/evaluation/CodeGrants.java)。

- `resolve` 按平台、租户和链接检查[授权记录](open-authorize.md)及生成权限。仅返回已授权小程序的页面和 scene。示例业务限制 scene 为 1 至 32 个字母、数字、下划线或短横线，页面路径不含查询串。
- `bindingVersionId` 唯一标识一版完整映射，覆盖平台、租户、链接、授权方、页面和 scene。授权或映射变更后换新，重新授权也不复用。示例只缓存正式版固定样式，若支持多个环境或样式，缓存键还须区分这些参数。
- `cached` 核实版本仍有效后返回图片副本，未命中返回 null，已失效抛出 SecurityException。`publish` 在同一事务中核实版本并保存非空图片副本，版本变化时不写入并返回 false。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;

class OpenMiniapp {
  interface CodeGrants {
    Route resolve(String component, String tenant, String link);
    byte[] cached(Route route);
    boolean publish(Route route, byte[] image);
  }

  static final class Route {
    final String appId;
    final String page;
    final String scene;
    final String bindingVersionId;

    Route(String appId, String page, String scene, String bindingVersionId) {
      this.appId = appId;
      this.page = page;
      this.scene = scene;
      this.bindingVersionId = bindingVersionId;
    }
  }

  public static byte[] generate(WxOpenService open, CodeGrants grants, String tenant, String link)
      throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(tenant) || blank(link)) {
      throw new IllegalArgumentException();
    }
    Route route = grants.resolve(component, tenant, link);
    if (route == null) {
      throw new SecurityException();
    }
    String scene = route.scene;
    String page = route.page;
    if (blank(route.appId) || scene == null || !scene.matches("[A-Za-z0-9_-]{1,32}")
        || page == null || !page.matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
      throw new IllegalArgumentException();
    }
    byte[] cached = grants.cached(route);
    if (cached != null) {
      return cached;
    }
    WxMaService ma = open.getWxOpenComponentService().getWxMaServiceByAppid(route.appId);
    byte[] image = ma.getQrcodeService().createWxaCodeUnlimitBytes(scene, page, true, "release",
        430, true, null, false);
    if (image == null || image.length == 0) {
      throw new IllegalStateException();
    }
    if (!grants.publish(route, image)) {
      throw new SecurityException();
    }
    return image;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

`weixin-java-open` 4.1.0 对应的小程序 SDK 缺少此八参数重载。接入前按实际依赖预检，保留页面检查和正式版环境要求。扫码后的业务请求仍须检查用户权限，详见[小程序码指南](miniapp-code.md)。

## 接入 Spring MVC

输入 `plan "第三方平台授权后代小程序生成码"` 获取两步计划。按业务系统实际版本导出，已接入授权流程时可单独选择 `open-miniapp`。

```shell
python3 scripts/ai-docs/wxjava.py template open-authorize open-miniapp --maven-sdk 4.8.7.B --dest /tmp/wxjava-open-code
```

1. 实现 [OpenMiniappService.Grants](../templates/open-miniapp/OpenMiniappService.java)。用会话查当前登录人和租户，按平台 AppID、租户、业务链接编号查找已授权的小程序。页面与 scene 从服务端映射读取，禁止回退到自有应用。
2. 在缓存读取与写入时分别核对当前会话权限、授权状态和 `bindingVersionId`。模板只生成正式版、宽度 430、自动配色的码。事务或条件写入只覆盖本地校验和保存，避免在数据库事务中等待微信接口。
3. 为 [POST /wechat/open/miniapp/links/{link}/code](../templates/open-miniapp/OpenMiniappController.java) 启用登录和 CSRF 防护。成功返回不可缓存的二进制响应。400 检查页面与 scene，403 核对归属、权限和版本，502 检查 SDK 异常或空响应。失败后不要展示历史图片。
4. 如果授权后既要读公众号菜单又要生成码，使用 `plan "第三方平台授权后代公众号读取菜单并代小程序生成码"`。三个模板共用平台配置，分别核对两个授权方的 AppID、权限和绑定状态。

## 验收

先运行[模板测试](../templates/open-miniapp/OpenMiniappTest.java)。两个授权方使用相同页面和 scene 时应取得各自的图片。撤权后禁止读取缓存，生成期间改绑时丢弃图片。按[离线评测](../evaluation.md#代小程序生成小程序码)验证后，用测试设备扫码核对目标应用和页面。
