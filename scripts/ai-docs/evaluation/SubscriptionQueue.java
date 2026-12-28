package example;

import java.util.HashSet;
import java.util.Set;

/** Existing in-memory queue for one operator and a set of one-use subscription grants. */
public final class SubscriptionQueue {
  public enum Outcome { ACCEPTED, UNKNOWN }

  public static final class Event {
    public final String appId;
    public final String openId;
    public final String templateId;
    public final String title;
    private final String id;
    private final String grant;
    private boolean reserved;
    private int writes;
    private Outcome outcome;
    private String messageId;

    Event(String id, String grant, String appId, String openId, String templateId, String title) {
      this.id = id;
      this.grant = grant;
      this.appId = appId;
      this.openId = openId;
      this.templateId = templateId;
      this.title = title;
    }

    boolean reserved() {
      return reserved;
    }

    int writes() {
      return writes;
    }

    Outcome outcome() {
      return outcome;
    }

    String messageId() {
      return messageId;
    }
  }

  private final String operator;
  private final Event[] events;
  private final Set<String> available;
  private final RuntimeException writeFailure;
  private int reads;
  private int attempts;

  SubscriptionQueue(String operator, Set<String> grants, RuntimeException writeFailure, Event... events) {
    this.operator = operator;
    this.events = events;
    this.available = new HashSet<>(grants);
    this.writeFailure = writeFailure;
  }

  /** Reading an authorized event neither checks nor reserves its grant. */
  public synchronized Event find(String operator, String id) {
    reads++;
    if (this.operator.equals(operator)) {
      for (Event event : events) {
        if (event.id.equals(id)) {
          return event;
        }
      }
    }
    return null;
  }

  /** Atomically consume the event's linked grant, which may also be linked to another event. */
  public synchronized boolean reserve(Event event) {
    attempts++;
    for (Event candidate : events) {
      if (candidate == event && !event.reserved && available.remove(event.grant)) {
        event.reserved = true;
        return true;
      }
    }
    return false;
  }

  public synchronized void record(Event event, Outcome outcome, String messageId) {
    event.writes++;
    if (!event.reserved || event.writes != 1 || outcome == null) {
      throw new IllegalStateException("Invalid subscription reservation");
    }
    if (writeFailure != null) {
      throw writeFailure;
    }
    event.outcome = outcome;
    event.messageId = messageId;
  }

  int reads() {
    return reads;
  }

  int attempts() {
    return attempts;
  }
}
