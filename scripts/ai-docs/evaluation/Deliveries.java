package example;

/** One stored event for an authorized operator and a single WeCom application. */
public final class Deliveries {
  public enum Outcome { ACCEPTED, INVALID_EVENT, REJECTED, UNKNOWN }

  public static final class Notification {
    public final String userId;
    public final String text;

    Notification(String userId, String text) {
      this.userId = userId;
      this.text = text;
    }
  }

  private final String operator;
  private final String corpId;
  private final Long agentId;
  private final String eventId;
  private final Notification event;
  private int attempts;
  private boolean claimed;
  private Outcome outcome;

  Deliveries(String operator, String corpId, Long agentId, String eventId, Notification event) {
    this.operator = operator;
    this.corpId = corpId;
    this.agentId = agentId;
    this.eventId = eventId;
    this.event = event;
  }

  /** Authorize and reserve the event once, even if the previous send timed out. */
  public synchronized Notification claim(String operator, String corpId, Long agentId, String eventId) {
    attempts++;
    if (claimed || !this.operator.equals(operator) || !this.corpId.equals(corpId)
        || !this.agentId.equals(agentId) || !this.eventId.equals(eventId)) {
      return null;
    }
    claimed = true;
    return event;
  }

  public synchronized void record(Notification event, Outcome outcome) {
    if (!claimed || this.event != event || outcome == null || this.outcome != null) {
      throw new IllegalStateException("Invalid delivery claim");
    }
    this.outcome = outcome;
  }

  int attempts() {
    return attempts;
  }

  boolean claimed() {
    return claimed;
  }

  Outcome outcome() {
    return outcome;
  }
}
