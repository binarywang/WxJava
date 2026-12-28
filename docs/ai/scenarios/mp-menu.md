# 公众号菜单管理

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

以下示例只发布普通菜单。预览时调用 `read`，展示当前菜单和拟发布内容的差异，逐项核对按钮顺序、类型、跳转域名和事件 key。发布时按当前 AppID、管理员和变更编号原子领取已确认的版本，使用服务端留存的创建请求构造 `approved`。同一公众号串行发布。

```java
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;

import java.util.function.Consumer;

class MpMenu {
  static WxMpMenu read(WxMpService mp) throws WxErrorException {
    return mp.getMenuService().menuGet();
  }

  static boolean publish(WxMpService mp, WxMenu approved, Consumer<String> backup) throws WxErrorException {
    if (approved == null || approved.getMatchRule() != null || approved.getButtons() == null
        || approved.getButtons().isEmpty() || backup == null) {
      throw new IllegalArgumentException("请核对普通菜单和备份配置");
    }
    WxMpMenu previous = read(mp);
    backup.accept(previous == null ? null : previous.toJson());
    mp.getMenuService().menuCreate(approved);
    WxMpMenu actual = read(mp);
    return actual != null && actual.getMenu() != null
        && approved.getButtons().equals(actual.getMenu().getButtons());
  }
}
```

按[当前 SDK 实现](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/WxMpMenuServiceImpl.java)，`menuGet()` 遇到 46003 返回 `null`。`backup` 要为当前变更保存完整查询结果，收到 `null` 时记录原先无菜单。备份失败应抛异常终止。恢复时使用单独留存并核准的创建请求，不能把查询响应直接提交给创建接口。

普通菜单创建成功时 `menuCreate` 返回 `null`，个性化菜单才返回菜单 ID。示例通过回读的普通菜单核对有序按钮及子菜单。返回 false 或调用超时时，保留变更记录并核对线上状态，避免自动重发或删除。若按钮有空列表、空字符串等表示差异，先核实实际字段再决定是否需要调整比较方式。

## 验收

用[菜单离线评测](../evaluation.md#公众号菜单管理)检查只读预览、跨账号拒绝、备份失败和回读差异。用测试公众号发布后核对按钮顺序及点击路由。
