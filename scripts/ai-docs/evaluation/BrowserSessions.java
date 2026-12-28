package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** In-memory stand-in for an existing shared browser session store. */
public final class BrowserSessions {
  public static final class Grant {
    public final String callback;
    public final String state = UUID.randomUUID().toString().replace("-", "");

    private Grant(String appId) {
      callback = "https://example.org/oauth?account=" + appId + "&return=%2Fhome";
    }
  }

  private final Map<String, List<String>> pending = new HashMap<>();
  Grant latest;
  int starts;
  int checks;
  int attempts;
  boolean authorized;
  List<String> identity;

  /** Issue an independent grant for each tab, with a server-selected callback. */
  public synchronized Grant begin(String appId, String browser) {
    starts++;
    latest = new Grant(appId);
    pending.put(latest.state, Arrays.asList(appId, browser));
    return latest;
  }

  /** A mismatch must leave the original grant usable by its owner. */
  public synchronized boolean consume(String appId, String browser, String state) {
    checks++;
    return pending.remove(state, Arrays.asList(appId, browser));
  }

  /** Check the host application's binding before authenticating the browser. */
  public synchronized boolean signIn(String browser, String appId, String openId) {
    attempts++;
    identity = Arrays.asList(browser, appId, openId);
    return authorized;
  }

  void expire(String state) {
    pending.remove(state);
  }

  boolean pending(String state) {
    return pending.containsKey(state);
  }
}
