# 企业微信客户联系

[场景索引](../business.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

选择具备客户联系权限的应用。按当前企业、操作人和成员 UserID 检查授权。查询参数是跟进成员的内部 UserID，返回列表中的每一项才是外部联系人 ID。

```java
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;

class CpCustomers {
  interface Relations {
    boolean authorized(String operator, String corpId, String userId);

    // 写入时在同一事务中复核权限，只新增或更新本次观察到的关系。
    boolean merge(String operator, String corpId, String userId, Set<String> externalUserIds);
  }

  static boolean refresh(WxCpService cp, Relations store, String operator, String userId) throws WxErrorException {
    String corpId = cp.getWxCpConfigStorage().getCorpId();
    if (blank(corpId) || blank(operator) || blank(userId) || !store.authorized(operator, corpId, userId)) {
      return false;
    }
    List<String> customers = cp.getExternalContactService().listExternalContacts(userId);
    if (customers == null) {
      return false;
    }
    Set<String> ids = new HashSet<>();
    for (String externalUserId : customers) {
      if (blank(externalUserId)) {
        return false;
      }
      ids.add(externalUserId);
    }
    return ids.isEmpty() || store.merge(operator, corpId, userId, ids);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

用企业 ID、跟进成员 UserID 和外部联系人 ID 三列共同定位关系。同一客户可以由多个成员跟进。示例只做增量合并，返回 true 表示本次查询处理成功，不能据此认定已获得完整快照。

- [当前 SDK 实现](../../../weixin-java-cp/src/main/java/me/chanjar/weixin/cp/api/impl/WxCpExternalContactServiceImpl.java)会把错误码 `84061` 转为空列表。空列表不触发写入。响应缺少 `external_userid` 时可能返回 `null`，本次同步失败。
- 遇到权限异常时保留历史关系，展示时按最新授权过滤。按成员串行处理同步和解除事件，避免较早的查询覆盖新状态。
- 只有取得已核准的解除记录后，才按上述三列解除对应的本地关系。将事件去重和关系变更放在同一事务中，保留其他跟进成员的关系。

## 验收

用[客户联系离线评测](../evaluation.md#企业微信客户联系)模拟共享客户、重复事件、权限变化及空结果。联调时核对应用可见范围，并验证解除后其他跟进成员仍能访问获授权的客户。
