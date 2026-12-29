package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

@Service
public class PayRefundService {
  public enum State { PENDING, CONFIRMED, REVIEW }

  public interface Refunds {
    /** Authorize the operator and atomically reserve the approved refund once.
     * Count all pending refunds against the order balance. Return null on conflict.
     */
    Refund claim(String operator, String merchant, String refundNo);

    /** Load the original reservation only if this operator can reconcile this merchant's refund. */
    Refund find(String operator, String merchant, String refundNo);

    /** Bind the WeChat refund ID atomically on acceptance or reconciliation after a timeout.
     * Reject conflicting IDs, tolerate repeats and never downgrade a confirmed refund or credit it here.
     */
    void record(String merchant, String refundNo, String refundId, String status);

    /** Recheck the reservation, bind or verify the WeChat refund ID and credit once in one transaction.
     * Return true also for an identical prior confirmation. Reject a conflicting ID.
     */
    boolean confirm(String merchant, Refund refund, String refundId);
  }

  public static final class Refund {
    public final String refundNo;
    public final String orderNo;
    public final String transaction;
    public final int total;
    public final int cents;

    public Refund(String refundNo, String orderNo, String transaction, int total, int cents) {
      this.refundNo = refundNo;
      this.orderNo = orderNo;
      this.transaction = transaction;
      this.total = total;
      this.cents = cents;
    }
  }

  private final WxPayService pay;
  private final Refunds refunds;

  public PayRefundService(WxPayService pay, Refunds refunds) {
    this.pay = pay;
    this.refunds = refunds;
  }

  public State submit(String operator, String refundNo) throws WxPayException {
    String merchant = pay.getConfig().getMchId();
    if (blank(merchant) || blank(operator) || blank(refundNo)) {
      return State.REVIEW;
    }
    Refund refund = refunds.claim(operator, merchant, refundNo);
    if (!valid(refund, refundNo)) {
      return State.REVIEW;
    }
    WxPayRefundV3Request request = new WxPayRefundV3Request();
    request.setOutTradeNo(refund.orderNo);
    request.setOutRefundNo(refund.refundNo);
    WxPayRefundV3Request.Amount amount = new WxPayRefundV3Request.Amount();
    amount.setTotal(refund.total);
    amount.setRefund(refund.cents);
    amount.setCurrency("CNY");
    request.setAmount(amount);
    WxPayRefundV3Result result = pay.refundV3(request);
    if (result == null || blank(result.getRefundId()) || blank(result.getStatus())
        || !refundNo.equals(result.getOutRefundNo()) || !refund.orderNo.equals(result.getOutTradeNo())
        || !refund.transaction.equals(result.getTransactionId()) || result.getAmount() == null
        || !matches(refund, result.getAmount().getTotal(), result.getAmount().getRefund(), result.getAmount().getCurrency())) {
      return State.REVIEW;
    }
    refunds.record(merchant, refundNo, result.getRefundId(), result.getStatus());
    return "PROCESSING".equals(result.getStatus()) || "SUCCESS".equals(result.getStatus()) ? State.PENDING : State.REVIEW;
  }

  public State refresh(String operator, String refundNo) throws WxPayException {
    String merchant = pay.getConfig().getMchId();
    if (blank(merchant) || blank(operator) || blank(refundNo)) {
      return State.REVIEW;
    }
    Refund refund = refunds.find(operator, merchant, refundNo);
    if (!valid(refund, refundNo)) {
      return State.REVIEW;
    }
    WxPayRefundQueryV3Result result = pay.refundQueryV3(refundNo);
    if (result == null || blank(result.getRefundId()) || !refundNo.equals(result.getOutRefundNo())
        || !refund.orderNo.equals(result.getOutTradeNo()) || !refund.transaction.equals(result.getTransactionId())
        || result.getAmount() == null
        || !matches(refund, result.getAmount().getTotal(), result.getAmount().getRefund(), result.getAmount().getCurrency())) {
      return State.REVIEW;
    }
    String status = result.getStatus();
    if ("SUCCESS".equals(status)) {
      return refunds.confirm(merchant, refund, result.getRefundId()) ? State.CONFIRMED : State.REVIEW;
    }
    if ("PROCESSING".equals(status) || "ABNORMAL".equals(status) || "CLOSED".equals(status)) {
      refunds.record(merchant, refundNo, result.getRefundId(), status);
      return "PROCESSING".equals(status) ? State.PENDING : State.REVIEW;
    }
    return State.REVIEW;
  }

  private static boolean valid(Refund refund, String refundNo) {
    return refund != null && refundNo.equals(refund.refundNo) && !blank(refund.orderNo)
        && !blank(refund.transaction) && refund.cents > 0 && refund.cents <= refund.total;
  }

  private static boolean matches(Refund refund, Integer total, Integer cents, String currency) {
    return Integer.valueOf(refund.total).equals(total) && Integer.valueOf(refund.cents).equals(cents)
        && "CNY".equals(currency);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
