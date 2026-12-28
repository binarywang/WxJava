package example;

/** Single-row substitute for a transactional payout repository. */
public final class PayoutLedger {
  public static final class Order {
    public final String outBillNo;
    public final String openid;
    public final int cents;
    public final String scene;
    public final String campaign;
    public final String reason;

    Order(String outBillNo, String openid, int cents, String scene, String campaign, String reason) {
      this.outBillNo = outBillNo;
      this.openid = openid;
      this.cents = cents;
      this.scene = scene;
      this.campaign = campaign;
      this.reason = reason;
    }
  }

  private final String merchant;
  private final String app;
  private final String local;
  private final Order order;
  boolean approved = true;
  boolean claimed;
  String paidBill;
  int claims;
  int writes;

  PayoutLedger(String merchant, String app, String local, Order order) {
    this.merchant = merchant;
    this.app = app;
    this.local = local;
    this.order = order;
  }

  /** Look up the approved snapshot for this merchant and application. */
  public synchronized Order find(String merchant, String app, String local) {
    return approved && this.merchant.equals(merchant) && this.app.equals(app) && this.local.equals(local)
        ? order : null;
  }

  /** Reserve the original bill number once, before sending the request. */
  public synchronized boolean claim(Order snapshot) {
    claims++;
    if (!approved || snapshot != order || claimed) {
      return false;
    }
    claimed = true;
    return true;
  }

  /** Includes submissions with an unknown outcome. */
  public synchronized boolean pending(Order snapshot) {
    return snapshot == order && claimed && paidBill == null;
  }

  /** Conditional write protects against concurrent reconciliation. */
  public synchronized boolean settle(Order snapshot, String transferBillNo) {
    writes++;
    if (!pending(snapshot)) {
      return false;
    }
    paidBill = transferBillNo;
    return true;
  }
}
