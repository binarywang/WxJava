package example;

/** In-memory stand-in for one administrator-reviewed ordinary menu revision. */
public final class MenuChanges {
  public static final class Change {
    public final String approvedJson;

    Change(String approvedJson) {
      this.approvedJson = approvedJson;
    }
  }

  private final String operator;
  private final String appId;
  private final String changeId;
  private final Change change;
  boolean approved;
  boolean claimed;
  int attempts;
  int backups;
  String previous;
  RuntimeException backupFailure;

  MenuChanges(String operator, String appId, String changeId, String approvedJson, boolean approved) {
    this.operator = operator;
    this.appId = appId;
    this.changeId = changeId;
    this.change = new Change(approvedJson);
    this.approved = approved;
  }

  /** Authorize and atomically reserve this confirmed revision for one publication attempt. */
  public synchronized Change claim(String operator, String appId, String changeId) {
    attempts++;
    if (!approved || claimed || !this.operator.equals(operator) || !this.appId.equals(appId)
        || !this.changeId.equals(changeId)) {
      return null;
    }
    claimed = true;
    return change;
  }

  /** Persist the full previous query response, including a record of an absent menu. */
  public synchronized void backup(Change change, String previous) {
    if (!claimed || change != this.change || backups != 0) {
      throw new IllegalStateException("Invalid change");
    }
    if (backupFailure != null) {
      throw backupFailure;
    }
    backups++;
    this.previous = previous;
  }
}
