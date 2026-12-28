package example;

/** Existing authorized outbox for one official account event. */
public final class TemplateOutbox {
  public enum Outcome { INVALID_EVENT, UNKNOWN, ACCEPTED }

  public static final class Event {
    public final String appId;
    public final String openId;
    public final String templateId;
    public final String title;

    Event(String appId, String openId, String templateId, String title) {
      this.appId = appId;
      this.openId = openId;
      this.templateId = templateId;
      this.title = title;
    }
  }

  private final String operator;
  private final String appId;
  private final String eventId;
  private final Event event;
  private final RuntimeException writeFailure;
  private int attempts;
  private boolean claimed;
  private int writes;
  private Outcome outcome;
  private String messageId;

  TemplateOutbox(String operator, String appId, String eventId, Event event, RuntimeException writeFailure) {
    this.operator = operator;
    this.appId = appId;
    this.eventId = eventId;
    this.event = event;
    this.writeFailure = writeFailure;
  }

  /** Reserve before sending. Even a failed write must not release an unresolved claim. */
  public synchronized Event claim(String operator, String appId, String eventId) {
    attempts++;
    if (claimed || !this.operator.equals(operator) || !this.appId.equals(appId) || !this.eventId.equals(eventId)) {
      return null;
    }
    claimed = true;
    return event;
  }

  public synchronized void record(Event event, Outcome outcome, String messageId) {
    writes++;
    if (!claimed || event != this.event || outcome == null || writes != 1) {
      throw new IllegalStateException("Invalid event claim");
    }
    if (writeFailure != null) {
      throw writeFailure;
    }
    this.outcome = outcome;
    this.messageId = messageId;
  }

  int attempts() {
    return attempts;
  }

  boolean claimed() {
    return claimed;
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
