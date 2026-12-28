package example;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** In-memory substitute for the host application's scoped department store. */
public final class Departments {
  public static final class Scope {
    public final List<Long> roots;

    Scope(List<Long> roots) {
      this.roots = roots == null ? null : Collections.unmodifiableList(roots);
    }
  }

  public static final class Row {
    public final long id;
    public final long parentId;
    public final String name;

    public Row(long id, long parentId, String name) {
      this.id = id;
      this.parentId = parentId;
      this.name = name;
    }
  }

  final Map<String, Map<Long, Row>> data = new HashMap<>();
  private final String operator;
  private final String corpId;
  Scope current;
  int reads;
  int writes;
  RuntimeException failure;

  Departments(String operator, String corpId, List<Long> roots) {
    this.operator = operator;
    this.corpId = corpId;
    current = new Scope(roots);
  }

  /** Return the authorized roots, or null for an unauthorized operator or enterprise. */
  public synchronized Scope scope(String operator, String corpId) {
    reads++;
    return this.operator.equals(operator) && this.corpId.equals(corpId) ? current : null;
  }

  /** Check the authorization revision and upsert atomically, retaining invisible departments. */
  public synchronized boolean merge(Scope scope, Collection<Row> rows) {
    writes++;
    if (failure != null) {
      throw failure;
    }
    if (scope == null || scope != current) {
      return false;
    }
    Map<Long, Row> updates = new HashMap<>();
    for (Row row : rows) {
      if (updates.put(row.id, row) != null) {
        throw new IllegalArgumentException("Duplicate department");
      }
    }
    data.computeIfAbsent(corpId, id -> new HashMap<>()).putAll(updates);
    return true;
  }
}
