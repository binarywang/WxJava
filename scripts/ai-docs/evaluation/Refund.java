package example;

/** Existing reserved refund. The caller has allocated the request number and checked the balance. */
public final class Refund {
  public final String orderNo;
  public final String transaction;
  public final String refundNo;
  public final int total;
  public final int cents;
  private boolean confirmed;

  public Refund(String orderNo, String transaction, String refundNo, int total, int cents) {
    this.orderNo = orderNo;
    this.transaction = transaction;
    this.refundNo = refundNo;
    this.total = total;
    this.cents = cents;
  }

  public synchronized boolean confirm() {
    boolean first = !confirmed;
    confirmed = true;
    return first;
  }

  synchronized boolean confirmed() {
    return confirmed;
  }
}
