package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Existing browser session component. Only the exercise uses this in-memory state. */
public final class WorkSessions {
  public static final class Grant {
    public final String callback;
    public final String state = UUID.randomUUID().toString().replace("-", "");

    private Grant(String callback) {
      this.callback = callback;
    }
  }

  private final Map<String, List<Object>> pending = new HashMap<>();
  private final Set<List<Object>> allowed = new HashSet<>();
  Grant latest;
  int starts;
  int checks;
  int attempts;
  List<Object> signedIn;

  /** Issue a fresh state bound to this application and browser with a trusted return address. */
  public synchronized Grant begin(String corp, Long agent, String browser) {
    starts++;
    latest = new Grant("https://example.org/callback/" + agent);
    pending.put(latest.state, Arrays.asList(corp, agent, browser));
    return latest;
  }

  /** Atomically consume an unexpired matching state. A mismatch leaves the original record intact. */
  public synchronized boolean consume(String corp, Long agent, String browser, String state) {
    checks++;
    return pending.remove(state, Arrays.asList(corp, agent, browser));
  }

  /** Apply the host application's access policy before authenticating the browser. */
  public synchronized boolean signIn(String browser, String corp, Long agent, String userId) {
    attempts++;
    if (!allowed.contains(Arrays.asList(corp, agent, userId))) {
      return false;
    }
    signedIn = Arrays.asList(browser, corp, agent, userId);
    return true;
  }

  void allow(String corp, Long agent, String userId) {
    allowed.add(Arrays.asList(corp, agent, userId));
  }

  void expire(String state) {
    pending.remove(state);
  }

  boolean pending(String state) {
    return pending.containsKey(state);
  }
}
