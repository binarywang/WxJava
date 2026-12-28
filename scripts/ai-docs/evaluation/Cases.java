package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Existing shop-scoped after-sale repository, keyed by the local case, not the original order. */
public final class Cases {
  public static final class Entry {
    public final String afterSaleId;
    public final String orderId;
    public final long updatedAt;
    final String type;
    final String status;

    Entry(String afterSaleId, String orderId, long updatedAt, String type, String status) {
      this.afterSaleId = afterSaleId;
      this.orderId = orderId;
      this.updatedAt = updatedAt;
      this.type = type;
      this.status = status;
    }
  }

  final Map<List<String>, Entry> entries = new HashMap<>();
  final Map<List<String>, Long> reviews = new HashMap<>();
  int reads;
  int writes;
  int alerts;
  RuntimeException failure;

  public synchronized Entry find(String operator, String appId, String localId) {
    reads++;
    return entries.get(Arrays.asList(operator, appId, localId));
  }

  private List<String> keyOf(Entry entry) {
    for (Map.Entry<List<String>, Entry> row : entries.entrySet()) {
      if (row.getValue() == entry) {
        return row.getKey();
      }
    }
    return null;
  }

  /** Compare the original revision and authorization again before writing. */
  public synchronized boolean save(Entry entry, String type, String status, long updatedAt) {
    writes++;
    if (failure != null) {
      throw failure;
    }
    List<String> key = keyOf(entry);
    if (key == null || updatedAt <= entry.updatedAt) {
      return false;
    }
    entries.put(key, new Entry(entry.afterSaleId, entry.orderId, updatedAt, type, status));
    return true;
  }

  /** Queue an unknown response for review without changing the last confirmed status. */
  public synchronized void review(Entry entry, long updatedAt) {
    alerts++;
    if (failure != null) {
      throw failure;
    }
    List<String> key = keyOf(entry);
    if (key != null) {
      reviews.merge(key, updatedAt, Math::max);
    }
  }
}
