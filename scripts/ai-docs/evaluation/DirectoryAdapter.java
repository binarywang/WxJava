package example;

import example.Departments.Row;
import example.Departments.Scope;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpDepart;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DirectoryAdapter {
  public static boolean sync(WxCpService wx, Departments store, String operator) throws WxErrorException {
    String corpId = wx.getWxCpConfigStorage().getCorpId();
    if (blank(operator) || blank(corpId)) {
      return false;
    }
    Scope scope = store.scope(operator, corpId);
    if (scope == null || scope.roots == null || scope.roots.isEmpty()) {
      return false;
    }
    Set<Long> roots = new LinkedHashSet<>();
    for (Long root : scope.roots) {
      if (root == null || root <= 0) {
        return false;
      }
      roots.add(root);
    }
    Map<Long, Row> all = new HashMap<>();
    for (Long root : roots) {
      List<WxCpDepart> departments = wx.getDepartmentService().list(root);
      if (departments == null) {
        return false;
      }
      Map<Long, Row> part = new HashMap<>();
      for (WxCpDepart dept : departments) {
        if (dept == null || dept.getId() == null || dept.getId() <= 0 || dept.getParentId() == null
            || dept.getParentId() < 0 || blank(dept.getName())) {
          return false;
        }
        Row row = new Row(dept.getId(), dept.getParentId(), dept.getName());
        Row old = all.putIfAbsent(row.id, row);
        if (old != null && (old.parentId != row.parentId || !old.name.equals(row.name))) {
          return false;
        }
        part.put(row.id, row);
      }
      if (!part.containsKey(root) || !valid(part, root)) {
        return false;
      }
    }
    return valid(all, null) && store.merge(scope, all.values());
  }

  // A subtree can exit only through its root. The combined forest may have multiple exits.
  private static boolean valid(Map<Long, Row> rows, Long root) {
    Set<Long> checked = new HashSet<>();
    for (Long id : rows.keySet()) {
      Set<Long> path = new HashSet<>();
      while (!checked.contains(id)) {
        if (!path.add(id)) {
          return false;
        }
        Row row = rows.get(id);
        if (!rows.containsKey(row.parentId)) {
          if (root != null && !root.equals(id)) {
            return false;
          }
          break;
        }
        id = row.parentId;
      }
      checked.addAll(path);
    }
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
