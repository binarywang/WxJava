package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Existing host service. Routes are approved on the server before events are queued. */
public final class GroupOutbox {
  public enum Outcome { ACCEPTED, INVALID, UNKNOWN }

  public static final class Notice {
    public final String webhook;
    public final String text;
    public final int maxBytes;
    boolean claimed;
    int writes;
    Outcome outcome;

    Notice(String webhook, String text, int maxBytes) {
      this.webhook = webhook;
      this.text = text;
      this.maxBytes = maxBytes;
    }
  }

  final Map<List<String>, Notice> pending = new HashMap<>();
  int attempts;
  boolean limited;
  RuntimeException failure;

  /** Reserve a pending notification once, even when the eventual result is uncertain. */
  public synchronized Notice claim(String operator, String corpId, String groupId, String eventId) {
    attempts++;
    Notice notice = pending.get(Arrays.asList(operator, corpId, groupId, eventId));
    if (notice == null || limited || notice.claimed) {
      return null;
    }
    notice.claimed = true;
    return notice;
  }

  /** Persist the result without reopening the event. */
  public synchronized void record(Notice notice, Outcome outcome) {
    if (!notice.claimed || outcome == null || ++notice.writes != 1) {
      throw new IllegalStateException("Invalid notice claim");
    }
    if (failure != null) {
      throw failure;
    }
    notice.outcome = outcome;
  }
}
