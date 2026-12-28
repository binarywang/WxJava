# 公众号多账号选择

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

适用于原生 Java 已用 setMultiConfigStorages 注册多个公众号的顶层任务。服务端根据当前业务账号确定已登记的配置键。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;

class MultiAccount {
  static WxMpMenu read(WxMpService mp, String account) throws WxErrorException {
    try {
      if (account == null || account.chars().allMatch(Character::isWhitespace) || !mp.switchover(account)) {
        throw new IllegalArgumentException("未知公众号");
      }
      return mp.getMenuService().menuGet();
    } finally {
      WxMpConfigStorageHolder.remove();
    }
  }
}
```

`switchover` 返回 `false` 时，当前线程可能仍选中上一个公众号。此时必须停止处理，不调用菜单等业务接口。顶层任务负责清理线程选择。嵌套调用应先保存并恢复外层选择。异步任务必须在实际执行的线程中重新选择。

## 验收

参见[离线用例](../examples/business/BusinessScenariosTest.java)。在同一线程按 A、空白账号、未知账号、B 调用。空白账号不能触发账号切换，未知账号不得读取 A 的菜单。模拟异常并确认上下文清理。
