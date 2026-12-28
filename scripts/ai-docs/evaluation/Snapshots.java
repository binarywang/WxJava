package example;

/** Existing shop-scoped order repository. Only status and the source timestamp are persisted. */
public final class Snapshots {
  public static final class Grant {
    public final String storeOrderId;
    public final int updatedAt;

    private Grant(String storeOrderId, int updatedAt) {
      this.storeOrderId = storeOrderId;
      this.updatedAt = updatedAt;
    }
  }

  private final String operator;
  private final String appId;
  private final String localId;
  private final String storeOrderId;
  private Grant current;
  int reads;
  int writes;
  int status;
  int updatedAt;
  boolean revoked;
  RuntimeException failure;

  Snapshots(String operator, String appId, String localId, String storeOrderId, int status, int updatedAt) {
    this.operator = operator;
    this.appId = appId;
    this.localId = localId;
    this.storeOrderId = storeOrderId;
    this.status = status;
    this.updatedAt = updatedAt;
  }

  /** Resolve the authorized local order for the selected shop. */
  public synchronized Grant authorize(String operator, String appId, String localId) {
    reads++;
    if (revoked || !this.operator.equals(operator) || !this.appId.equals(appId) || !this.localId.equals(localId)) {
      return null;
    }
    current = new Grant(storeOrderId, updatedAt);
    return current;
  }

  /** Recheck access and the latest timestamp in the same atomic write. */
  public synchronized boolean saveIfNewer(Grant grant, int status, int updatedAt) {
    writes++;
    if (failure != null) {
      throw failure;
    }
    if (revoked || grant == null || grant != current || updatedAt <= this.updatedAt) {
      return false;
    }
    this.status = status;
    this.updatedAt = updatedAt;
    return true;
  }
}
