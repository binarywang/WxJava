package example;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Existing local store. Authorizations and confirmed removals are issued by the host application. */
public final class Relations {
  public static final class Grant {
    private final String corpId;
    private final String userId;

    Grant(String corpId, String userId) {
      this.corpId = corpId;
      this.userId = userId;
    }
  }

  public static final class Removal {
    public final String userId;
    public final String externalUserId;

    Removal(String userId, String externalUserId) {
      this.userId = userId;
      this.externalUserId = externalUserId;
    }
  }

  final Map<List<String>, Grant> grants = new HashMap<>();
  final Map<List<String>, Removal> events = new HashMap<>();
  final Set<List<String>> links = new HashSet<>();
  int checks;
  int reads;
  int merges;
  int removals;
  RuntimeException failure;

  public synchronized Grant authorize(String operator, String corpId, String userId) {
    checks++;
    return grants.get(Arrays.asList(operator, corpId, userId));
  }

  /** Recheck the grant before merging observed links. Never replace a member's entire list. */
  public synchronized boolean merge(Grant grant, Collection<String> externalIds) {
    merges++;
    if (failure != null) {
      throw failure;
    }
    if (grant == null || !grants.containsValue(grant)) {
      return false;
    }
    if (externalIds.size() != new HashSet<>(externalIds).size()) {
      throw new IllegalArgumentException("Duplicate external ID");
    }
    for (String id : externalIds) {
      links.add(Arrays.asList(grant.corpId, grant.userId, id));
    }
    return true;
  }

  public synchronized Removal confirmed(String operator, String corpId, String eventId) {
    reads++;
    return events.get(Arrays.asList(operator, corpId, eventId));
  }

  /** Apply a host-confirmed event once, only to the specified local relationship. */
  public synchronized boolean remove(Removal event, String corpId, String userId, String externalUserId) {
    removals++;
    if (failure != null) {
      throw failure;
    }
    if (event == null || !event.userId.equals(userId) || !event.externalUserId.equals(externalUserId)) {
      return false;
    }
    return events.entrySet().removeIf(entry -> entry.getValue() == event && entry.getKey().get(1).equals(corpId))
        && links.remove(Arrays.asList(corpId, userId, externalUserId));
  }
}
