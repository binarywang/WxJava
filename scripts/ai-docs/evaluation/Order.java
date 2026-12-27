package example;

/** One existing order. In production, credit must be a durable conditional write. */
public final class Order {
  public final String appId;
  public final String merchant;
  public final String orderNo;
  public final int cents;
  public final String openId;
  public final String notifyUrl;
  private String transaction;

  public Order(String appId, String merchant, String orderNo, int cents, String openId, String notifyUrl) {
    this.appId = appId;
    this.merchant = merchant;
    this.orderNo = orderNo;
    this.cents = cents;
    this.openId = openId;
    this.notifyUrl = notifyUrl;
  }

  public synchronized boolean credit(String id) {
    if (transaction != null && !transaction.equals(id)) {
      throw new IllegalStateException("交易号冲突");
    }
    boolean first = transaction == null;
    transaction = id;
    return first;
  }

  synchronized String transaction() {
    return transaction;
  }
}
