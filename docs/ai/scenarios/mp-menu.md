# 公众号菜单管理

[场景索引](../README.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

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

## 接入已有 Spring MVC 项目

执行 `python3 -B scripts/ai-docs/wxjava.py template mp-menu` 查看[完整模板](../templates/README.md)。只查询线上菜单时，可在已有管理端鉴权后调用上面的 `read`，无需开放发布入口。第三方平台请看[代公众号读取菜单](open-mp.md)。

在业务系统实现 [Changes](../templates/mp-menu/MpMenuService.java)。每次编辑生成新的 `changeId`，审批绑定不可变版本。两个入口均从登录身份取得操作人，只接受变更编号。

1. `GET /wechat/mp/menu/{changeId}/preview` 调用 `preview` 核对查看权限，再查询线上菜单。管理端对照 `current` 和 `proposed` 中的普通按钮及子菜单，不缓存响应。预览不领取变更，也不代表已审批。
2. `POST /wechat/mp/menu/{changeId}/publish` 沿用管理端的写操作防护。由 `claim` 按 AppID 串行领取管理员有权发布且已审批的版本，返回独立的菜单对象。未授权、重复或并发领取时返回 `null`。
3. `backup` 复核审批仍有效，持久化原菜单后才能返回 `true`。回读一致后，`complete` 在同一事务中记录完成并释放该公众号的发布锁。不要用外层事务把备份和领取记录随网络异常一起回滚。

发布成功返回 204，未登录返回 401。发布被拒绝、备份返回 false 或回读不符时返回 409，微信接口异常返回 502。中断时保留已领取状态，按变更编号核对备份、线上菜单和审批记录，确认后再解锁。不要按 HTTP 状态自动重试。

## 验收

用[菜单离线评测](../evaluation.md#公众号菜单管理)检查只读预览、跨账号拒绝、备份失败和回读差异。用测试公众号发布后核对按钮顺序及点击路由。
