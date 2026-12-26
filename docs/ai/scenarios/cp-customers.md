# 企业微信客户联系

[场景索引](../business.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

选择具备客户联系权限的应用，输入为企业成员 UserID。

```java
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;

class CpCustomers {
  static List<String> customers(WxCpService cp, String userId) throws WxErrorException {
    return cp.getExternalContactService().listExternalContacts(userId);
  }
}
```

返回外部联系人标识列表。按企业、成员和外部联系人记录关系，多个成员可跟进同一客户。

## 验收

模拟两个成员共享一个客户，移除一个关系时保留另一个。无权限时不清空历史关系。
