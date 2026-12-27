# 企业微信通讯录同步

[场景索引](../business.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

按企业选择具有通讯录读取权限的应用，从允许访问的部门根节点开始同步。

```java
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpDepart;

class CpDirectory {
  static List<WxCpDepart> departments(WxCpService cp, Long root) throws WxErrorException {
    return cp.getDepartmentService().list(root);
  }
}
```

以企业和部门 ID 更新层级，成员同步另按可见范围进行。区分应用凭据和通讯录同步凭据；局部结果不能用于全量删除。

## 验收

模拟重复部门、权限缩小和中途超时，确认不会重复建部门或误删不可见部门。
