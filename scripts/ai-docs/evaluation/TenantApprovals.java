package example;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** One pending authorization per fixture. Production storage must coordinate across instances. */
public final class TenantApprovals {
  public static final class Claim {
    public final int requiredScope;
    private final String component;
    private final String tenant;
    private final String state = UUID.randomUUID().toString();

    private Claim(String component, String tenant, int requiredScope) {
      this.component = component;
      this.tenant = tenant;
      this.requiredScope = requiredScope;
    }
  }

  private Claim pending;
  private Claim claimed;
  int requiredScope = 17;
  boolean expired;
  boolean conflict;
  String authorizer;
  Set<Integer> scopes;
  int starts;
  int attempts;
  int writes;

  /** Return a trusted, unencoded callback for the signed-in tenant. */
  public synchronized String begin(String component, String tenant) {
    starts++;
    pending = new Claim(component, tenant, requiredScope);
    claimed = null;
    return "https://example.org/open/return?state=" + pending.state;
  }

  /** Atomically match and consume the unexpired state. */
  public synchronized Claim consume(String component, String tenant, String state) {
    attempts++;
    if (pending == null || expired || !pending.component.equals(component)
        || !pending.tenant.equals(tenant) || !pending.state.equals(state)) {
      return null;
    }
    claimed = pending;
    pending = null;
    return claimed;
  }

  /** Refuse stale claims and ownership conflicts. Only business data is persisted. */
  public synchronized boolean bind(Claim claim, String appId, Set<Integer> permissions) {
    writes++;
    if (claim == null || claimed != claim || conflict || expired) {
      return false;
    }
    claimed = null;
    authorizer = appId;
    scopes = new HashSet<>(permissions);
    return true;
  }
}
