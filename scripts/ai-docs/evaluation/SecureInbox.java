package example;

import java.util.HashMap;
import java.util.Map;

/** Existing per-account inbox. The exercise uses memory in place of a durable unique constraint. */
public final class SecureInbox {
  public final String account;
  private final Map<Long, String> messages = new HashMap<>();
  private final Map<String, String> welcomes = new HashMap<>();

  public SecureInbox(String account) {
    this.account = account;
  }

  public synchronized String replyOnce(long messageId, String sender, String text) {
    return messages.computeIfAbsent(messageId, key -> sender + " 收到 " + text);
  }

  public synchronized String welcomeOnce(String sender, long createTime) {
    return welcomes.computeIfAbsent(sender + ":" + createTime, key -> "欢迎 " + sender);
  }

  synchronized boolean received(long messageId) {
    return messages.containsKey(messageId);
  }

  synchronized boolean welcomed(String sender, long createTime) {
    return welcomes.containsKey(sender + ":" + createTime);
  }

  synchronized int size() {
    return messages.size() + welcomes.size();
  }
}
