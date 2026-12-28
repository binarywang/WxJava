package example;

/** Existing tenant directory. Each binding or permission change replaces the grant. */
public final class MenuAccess {
  public static final class Grant {
    public final String appId;
    public final boolean active;
    public final boolean canReadMenu;

    Grant(String appId, boolean active, boolean canReadMenu) {
      this.appId = appId;
      this.active = active;
      this.canReadMenu = canReadMenu;
    }
  }

  private final String component;
  private final String tenant;
  volatile Grant current;
  int reads;
  int checks;

  MenuAccess(String component, String tenant, Grant grant) {
    this.component = component;
    this.tenant = tenant;
    this.current = grant;
  }

  /** Resolve the tenant's official account binding within this platform. */
  public Grant find(String component, String tenant) {
    reads++;
    return this.component.equals(component) && this.tenant.equals(tenant) ? current : null;
  }

  /** Check that the exact grant used for the request is still effective. */
  public boolean isCurrent(Grant grant) {
    checks++;
    return grant != null && grant == current && grant.active && grant.canReadMenu;
  }
}
