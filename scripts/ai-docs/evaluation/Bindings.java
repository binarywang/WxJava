package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Existing account service. This in-memory fixture represents the host's transactional checks. */
public final class Bindings {
  private final Map<String, List<String>> sessions = new HashMap<>();
  private final Map<List<String>, List<String>> phones = new HashMap<>();
  private int writes;

  /** Issue a fresh business session for this application and user. */
  public synchronized String issue(String appId, String openId) {
    String token = UUID.randomUUID().toString();
    sessions.put(token, Arrays.asList(appId, openId));
    return token;
  }

  /** Return null for an unknown session or one issued by a different application. */
  public synchronized String openId(String session, String appId) {
    List<String> identity = sessions.get(session);
    return identity != null && identity.get(0).equals(appId) ? identity.get(1) : null;
  }

  /** Recheck ownership, reject replacement and allow an identical binding to be confirmed. */
  public synchronized boolean bind(String session, String appId, String openId, String country, String number) {
    writes++;
    if (openId == null || !openId.equals(openId(session, appId))) {
      return false;
    }
    List<String> identity = sessions.get(session);
    List<String> phone = Arrays.asList(country, number);
    if (phones.containsKey(identity)) {
      return phone.equals(phones.get(identity));
    }
    if (phones.containsValue(phone)) {
      return false;
    }
    phones.put(identity, phone);
    return true;
  }

  void expire(String session) {
    sessions.remove(session);
  }

  int issued() {
    return sessions.size();
  }

  int attempts() {
    return writes;
  }

  List<String> phone(String session) {
    return phones.get(sessions.get(session));
  }
}
