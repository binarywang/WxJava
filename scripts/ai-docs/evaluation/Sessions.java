package example;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Existing application component. The adapter must use its return value. */
public final class Sessions {
  private final Map<String, String> accounts = new HashMap<>();
  private final Map<String, String> sessions = new HashMap<>();

  public synchronized String issue(String appId, String openId) {
    String account = accounts.computeIfAbsent(appId + ":" + openId, key -> UUID.randomUUID().toString());
    String token = UUID.randomUUID().toString();
    sessions.put(token, account);
    return token;
  }

  String owner(String token) {
    return sessions.get(token);
  }

  int count() {
    return sessions.size();
  }
}
