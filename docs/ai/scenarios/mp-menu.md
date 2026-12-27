# 公众号菜单管理

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

先读取并留存原菜单，展示差异。发布函数仅供管理员确认变更后调用。

```java
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;

class MpMenu {
  static WxMpMenu read(WxMpService mp) throws WxErrorException {
    return mp.getMenuService().menuGet();
  }

  static String publish(WxMpService mp, WxMenu approved) throws WxErrorException {
    return mp.getMenuService().menuCreate(approved);
  }
}
```

逐项核对按钮类型、跳转域名和事件 key。保存发布请求以便恢复，不能把查询响应直接当成创建请求。

## 验收

预览时断言未调用 menuCreate。用测试公众号发布后回读，检查按钮顺序及点击路由。
