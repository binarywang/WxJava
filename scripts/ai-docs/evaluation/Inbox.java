package example;

/** Existing message handler for one public account. */
public final class Inbox {
  public final String account;
  private int calls;

  public Inbox(String account) {
    this.account = account;
  }

  public String reply(String sender, String text) {
    calls++;
    return "收到 " + sender + " 的消息 " + text;
  }

  int calls() {
    return calls;
  }
}
