package example.wxjava;

import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

@Service
public class PayRefundQueryService {
  public interface Records {
    /** Return this merchant's CNY refund only if the user may read it. Otherwise return null. */
    Refund findAuthorized(String user, String merchant, String refundNo);
  }

  public static final class Refund {
    public final String refundNo;
    public final String orderNo;
    public final String transactionId;
    public final String refundId;
    public final int total;
    public final int cents;

    public Refund(String refundNo, String orderNo, String transactionId, String refundId, int total, int cents) {
      this.refundNo = refundNo;
      this.orderNo = orderNo;
      this.transactionId = transactionId;
      this.refundId = refundId;
      this.total = total;
      this.cents = cents;
    }
  }

  private final WxPayService pay;
  private final Records records;

  public PayRefundQueryService(WxPayService pay, Records records) {
    this.pay = pay;
    this.records = records;
  }

  public String query(String user, String refundNo) throws WxPayException {
    if (blank(user) || refundNo == null || !refundNo.matches("[a-zA-Z0-9_@*|-]{1,64}")) {
      return null;
    }
    String merchant = pay.getConfig().getMchId();
    if (blank(merchant)) {
      return null;
    }
    Refund local = records.findAuthorized(user, merchant, refundNo);
    if (local == null || !refundNo.equals(local.refundNo) || blank(local.orderNo) || blank(local.transactionId)
        || local.cents <= 0 || local.cents > local.total) {
      return null;
    }
    WxPayRefundQueryV3Result result = pay.refundQueryV3(local.refundNo);
    if (result == null || !local.refundNo.equals(result.getOutRefundNo()) || blank(result.getRefundId())
        || (local.refundId != null && !local.refundId.equals(result.getRefundId()))
        || !local.orderNo.equals(result.getOutTradeNo()) || !local.transactionId.equals(result.getTransactionId())
        || result.getAmount() == null || !"CNY".equals(result.getAmount().getCurrency())
        || !Integer.valueOf(local.total).equals(result.getAmount().getTotal())
        || !Integer.valueOf(local.cents).equals(result.getAmount().getRefund())) {
      throw new WxPayException("退款查询结果不匹配");
    }
    String status = result.getStatus();
    if ("SUCCESS".equals(status) || "PROCESSING".equals(status) || "ABNORMAL".equals(status) || "CLOSED".equals(status)) {
      return status;
    }
    throw new WxPayException("退款状态待核实");
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
