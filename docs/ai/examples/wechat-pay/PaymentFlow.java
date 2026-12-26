import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;

/** Single-order, single full refund demo. Input must come from a verified SDK result. */
class PaymentFlow {
  private String transaction;
  private String refund;
  private boolean refunded;

  synchronized boolean credit(String app, String merchant, String order, String state,
                              String id, Integer total, String currency) {
    if (!"app".equals(app) || !"merchant".equals(merchant) || !"order-1".equals(order)
        || !"SUCCESS".equals(state) || id == null || id.trim().isEmpty()
        || !Integer.valueOf(1000).equals(total) || !"CNY".equals(currency)) {
      throw new IllegalArgumentException("支付结果与订单不符");
    }
    if (transaction != null && !transaction.equals(id)) {
      throw new IllegalStateException("交易号冲突");
    }
    boolean first = transaction == null;
    transaction = id;
    return first;
  }

  synchronized boolean reserveRefund(String refundNo) {
    if (transaction == null || refundNo == null || refundNo.trim().isEmpty()) {
      throw new IllegalStateException("无法退款");
    }
    if (refund != null && !refund.equals(refundNo)) {
      throw new IllegalStateException("已有全额退款");
    }
    boolean first = refund == null;
    refund = refundNo;
    return first;
  }

  synchronized boolean confirmRefund(WxPayRefundQueryV3Result result) {
    if (refund == null || !refund.equals(result.getOutRefundNo())
        || !transaction.equals(result.getTransactionId()) || !"order-1".equals(result.getOutTradeNo())
        || result.getAmount() == null || !"CNY".equals(result.getAmount().getCurrency())
        || !Integer.valueOf(1000).equals(result.getAmount().getTotal())
        || !Integer.valueOf(1000).equals(result.getAmount().getRefund())) {
      throw new IllegalArgumentException("退款结果与订单不符");
    }
    if ("PROCESSING".equals(result.getStatus())) {
      return false;
    }
    if (!"SUCCESS".equals(result.getStatus())) {
      throw new IllegalStateException("退款状态待核查");
    }
    boolean first = !refunded;
    refunded = true;
    return first;
  }
}
