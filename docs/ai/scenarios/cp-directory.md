# 企业微信通讯录同步

[场景索引](../README.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

按企业选择具有通讯录读取权限的应用，区分应用凭据和通讯录同步凭据。以下示例只同步部门。按当前企业 ID 和操作人从服务端读取允许访问的部门根节点，不能让调用方自由指定。`list(null)` 会省略部门 ID 参数，缺少授权根时应停止。

```java
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpDepart;

class CpDirectory {
  static Map<Long, WxCpDepart> departments(WxCpService cp, Long departmentRoot) throws WxErrorException {
    if (departmentRoot == null || departmentRoot <= 0) {
      throw new IllegalArgumentException("缺少授权部门");
    }
    List<WxCpDepart> rows = cp.getDepartmentService().list(departmentRoot);
    if (rows == null) {
      throw new IllegalStateException("缺少部门列表");
    }
    Map<Long, WxCpDepart> indexed = new LinkedHashMap<>();
    for (WxCpDepart row : rows) {
      if (row == null || row.getId() == null || row.getId() <= 0 || row.getParentId() == null
          || row.getParentId() < 0 || row.getName() == null || row.getName().trim().isEmpty()) {
        throw new IllegalStateException("部门信息不完整");
      }
      WxCpDepart old = indexed.putIfAbsent(row.getId(), row);
      if (old != null && (!old.getParentId().equals(row.getParentId()) || !old.getName().equals(row.getName()))) {
        throw new IllegalStateException("部门信息冲突");
      }
    }
    if (!indexed.containsKey(departmentRoot)) {
      throw new IllegalStateException("授权根不在返回范围内");
    }
    return indexed;
  }
}
```

示例只完成单个根的读取与索引。写入前还要检查层级和授权。

1. 根 ID 去重后逐个读取。每个非根节点都应能沿本次列表中的父 ID 到达授权根。授权根的父部门可能在可见范围外，不要据此补查上级。
2. 多个根可能覆盖同一部门。按部门 ID 合并一致记录，拒绝名称或父 ID 冲突，再检查合并后的层级有无环。任一查询失败或数据不完整时保留原记录。
3. 在同一事务中复核授权版本，按企业 ID 和部门 ID 更新或新增。权限缩小后本次未返回的部门仍保留，业务查询时另按最新权限过滤。成员同步单独核对可见范围。

## 接入已有 Spring MVC 项目

执行 `python3 -B scripts/ai-docs/wxjava.py template cp-directory` 查看[完整模板](../templates/README.md)。模板使用有明确 AgentId 的企业微信应用，仅同步部门 ID、父 ID 和名称。若项目单独使用通讯录同步凭据，先核对凭据类型和授权来源，不要虚构 AgentId。

1. 实现 [Departments.scope](../templates/cp-directory/CpDirectoryService.java)，按登录操作人、CorpID 和 AgentId 核对同步权限，返回授权根及不可复用的权限版本。撤销、重新授权或范围变化都要更新版本。
2. 在管理端保护 `POST /wechat/cp/departments/sync`，沿用写操作防护。不要从请求接收企业、应用或部门 ID。模板校验每个子树和合并后的层级，全部成功才调用一次 `merge`。
3. `merge` 在业务事务内复核操作人、企业、应用和权限版本，失效时返回 `false` 且不写入。按企业串行执行同步以避免旧快照覆盖新结果。按企业与部门 ID 幂等更新，保留未返回的记录。若数据库有父部门外键，先暂存后关联，不能假设父节点总是先返回或可见。

同步完成返回 204，未登录返回 401，授权不足、范围失效或层级异常返回 409，微信接口异常返回 502。响应不含部门数据。大量部门可在后台任务中复用服务，保留相同的授权复核和一次性提交机制。

## 验收

用[通讯录离线评测](../evaluation.md#企业微信通讯录同步)验证重复部门、跨根冲突、权限缩小和中途超时。联调时对照各应用实际可见范围，确认不可见部门不会被误删或继续展示。
