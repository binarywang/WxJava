package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpDepart;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CpDirectoryService {
  public interface Departments {
    /** Read the operator's authorized roots and revision for this application, or null on denial. */
    Scope scope(String operator, String corpId, long agentId);

    /**
     * Recheck authorization and revision in the write transaction. Return false if stale.
     * Upsert by enterprise and department ID. Never delete rows omitted from the visible scope.
     */
    boolean merge(String operator, String corpId, long agentId, Scope scope, Map<Long, Row> rows);
  }

  public static final class Scope {
    public final String revision;
    public final List<Long> roots;

    public Scope(String revision, List<Long> roots) {
      this.revision = revision;
      this.roots = roots == null ? null : Collections.unmodifiableList(new ArrayList<>(roots));
    }
  }

  public static final class Row {
    public final long id;
    public final long parentId;
    public final String name;

    Row(long id, long parentId, String name) {
      this.id = id;
      this.parentId = parentId;
      this.name = name;
    }
  }

  private final WxCpService wx;
  private final Departments store;

  public CpDirectoryService(WxCpService wx, Departments store) {
    this.wx = wx;
    this.store = store;
  }

  /** Stage all visible departments before requesting a single conditional merge. */
  public boolean sync(String operator) throws WxErrorException {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corpId = config.getCorpId();
    Number agentId = config.getAgentId();
    if (blank(operator) || blank(corpId) || agentId == null || agentId.longValue() <= 0) {
      return false;
    }
    Scope scope = store.scope(operator, corpId, agentId.longValue());
    if (scope == null || blank(scope.revision) || scope.roots == null || scope.roots.isEmpty()) {
      return false;
    }
    Set<Long> roots = new LinkedHashSet<>();
    for (Long root : scope.roots) {
      if (root == null || root <= 0) {
        return false;
      }
      roots.add(root);
    }
    Map<Long, Row> all = new LinkedHashMap<>();
    for (Long departmentRoot : roots) {
      List<WxCpDepart> departments = wx.getDepartmentService().list(departmentRoot);
      if (departments == null) {
        return false;
      }
      Map<Long, Row> part = new LinkedHashMap<>();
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
      if (!part.containsKey(departmentRoot) || !valid(part, departmentRoot)) {
        return false;
      }
    }
    return valid(all, null)
        && store.merge(operator, corpId, agentId.longValue(), scope, Collections.unmodifiableMap(all));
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
