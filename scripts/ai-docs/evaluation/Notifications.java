package example;

/** Existing store for one business event, its authorization and its delivery outcome. */
public final class Notifications {
  public enum Outcome { ACCEPTED, INVALID_EVENT, UNKNOWN }

  public static final class Notification {
    public final String appId;
    public final String openId;
    public final String templateId;
    public final String title;

    Notification(String appId, String openId, String templateId, String title) {
      this.appId = appId;
      this.openId = openId;
      this.templateId = templateId;
      this.title = title;
    }
  }

  private final String operator;
  private final String appId;
  private final String eventId;
  private final boolean subscribed;
  private final Notification event;
  private int attempts;
  private boolean claimed;
  private Outcome outcome;

  Notifications(String operator, String appId, String eventId, boolean subscribed, Notification event) {
    this.operator = operator;
    this.appId = appId;
    this.eventId = eventId;
    this.subscribed = subscribed;
    this.event = event;
  }

  /** Authorize and reserve this event once, including when delivery is uncertain. */
  public synchronized Notification claimIfPending(String operator, String appId, String eventId) {
    attempts++;
    if (!this.operator.equals(operator) || !this.appId.equals(appId) || !this.eventId.equals(eventId)
        || !subscribed || claimed) {
      return null;
    }
    claimed = true;
    return event;
  }

  /** Only a successful claim may be finalized, exactly once. */
  public synchronized void record(Notification event, Outcome outcome) {
    if (!claimed || this.event != event || outcome == null || this.outcome != null) {
      throw new IllegalStateException("Invalid notification claim");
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
