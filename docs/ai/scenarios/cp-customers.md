# 企业微信客户联系

[场景索引](../README.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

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

## 接入已有 Spring MVC 项目

执行 `python3 -B scripts/ai-docs/wxjava.py template cp-customers` 预览[完整模板](../templates/README.md)。在管理端复用当前认证和写操作防护，实现 [CpCustomersService.Relations](../templates/cp-customers/CpCustomersService.java)。两个入口均使用本地编号，响应中不返回客户数据。

1. `POST /wechat/cp/customer-links/members/{memberRef}/refresh` 使用本地成员编号。由 `authorize` 按登录操作人、CorpID 和 AgentId 查出已授权的内部 UserID 及权限版本。当前 SDK 直接把 UserID 拼入查询地址，只使用服务端保存并核实的成员标识。
2. `merge` 在同一事务内复核授权版本与成员绑定，失效时返回 `false`。按上述三列建立唯一约束，仅更新本次可见关系。保留 ID 原值及大小写，避免数据库排序规则把不同客户合并。
3. `POST /wechat/cp/customer-links/events/{eventId}/unlink` 只处理业务系统已核准的本地事件。由 `confirmed` 核对操作权限、事件来源、企业及应用归属，`unlink` 在事务中复核并消费事件，只解除指定成员的一条本地关系。此入口不接收微信回调，也不删除微信端客户。仅需同步时可移除此入口。

处理成功返回 204，含空列表且未写入的情况。未登录返回 401，授权失效、事件重复或数据不完整返回 409，微信接口异常返回 502。日志不要记录完整请求地址或客户列表。

## 验收

用[客户联系离线评测](../evaluation.md#企业微信客户联系)模拟共享客户、重复事件、权限变化及空结果。联调时核对应用可见范围，并验证解除后其他跟进成员仍能访问获授权的客户。
