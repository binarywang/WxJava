package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PayRefundNotifyService {
  public enum Receipt { STORED, INVALID, RETRY }

  public interface Inbox {
    /** Load the original CNY refund and its payment transaction for this merchant. */
    Refund find(String merchant, String refundNo);

    /** Recheck the reservation in a transaction. Deduplicate by merchant, refund number and status.
     * Return true only after commit or for an identical prior event. Do not credit the order here.
     */
    boolean insertIfAbsent(String merchant, Refund refund, String status, String eventId);
  }

  public static final class Refund {
    public final String refundNo;
    public final String refundId;
    public final String orderNo;
    public final String transactionId;
    public final int total;
    public final int cents;

    public Refund(String refundNo, String refundId, String orderNo, String transactionId, int total, int cents) {
      this.refundNo = refundNo;
      this.refundId = refundId;
      this.orderNo = orderNo;
      this.transactionId = transactionId;
      this.total = total;
      this.cents = cents;
    }
  }

  private final WxPayService pay;
  private final Inbox inbox;

  public PayRefundNotifyService(WxPayService pay, Inbox inbox) {
    this.pay = pay;
    this.inbox = inbox;
  }

  public Receipt accept(String raw, String timestamp, String nonce, String signature, String serial) throws WxPayException {
    if (blank(raw) || blank(nonce) || blank(signature) || blank(serial) || timestamp == null
        || !timestamp.matches("[0-9]{1,12}")) {
      return Receipt.INVALID;
    }
    long seconds = Long.parseLong(timestamp);
    long now = Instant.now().getEpochSecond();
    if (seconds < now - 300 || seconds > now + 300) {
      return Receipt.INVALID;
    }
    SignatureHeader header = new SignatureHeader();
    header.setTimeStamp(timestamp);
    header.setNonce(nonce);
    header.setSignature(signature);
    header.setSerial(serial);
    WxPayRefundNotifyV3Result notice = pay.parseRefundNotifyV3Result(raw, header);
    if (notice == null || notice.getRawData() == null || blank(notice.getRawData().getId())) {
      return Receipt.INVALID;
    }
    WxPayRefundNotifyV3Result.DecryptNotifyResult result = notice.getResult();
    if (result == null || blank(result.getMchid()) || !result.getMchid().equals(pay.getConfig().getMchId())
        || blank(result.getOutTradeNo()) || blank(result.getTransactionId())
        || blank(result.getOutRefundNo()) || blank(result.getRefundId()) || result.getAmount() == null) {
      return Receipt.INVALID;
    }
    String status = result.getRefundStatus();
    if (!("SUCCESS".equals(status) || "ABNORMAL".equals(status) || "CLOSED".equals(status))
        || !("REFUND." + status).equals(notice.getRawData().getEventType())) {
      return Receipt.INVALID;
    }
    Refund local = inbox.find(result.getMchid(), result.getOutRefundNo());
    if (local == null || blank(local.refundId)) {
      return Receipt.RETRY;
    }
    Integer refund = result.getAmount().getRefund();
    if (!result.getOutRefundNo().equals(local.refundNo) || !result.getRefundId().equals(local.refundId)
        || !result.getOutTradeNo().equals(local.orderNo) || !result.getTransactionId().equals(local.transactionId)
        || local.cents <= 0 || local.cents > local.total || !Integer.valueOf(local.cents).equals(refund)
        || !Integer.valueOf(local.total).equals(result.getAmount().getTotal())) {
      return Receipt.INVALID;
    }
    return inbox.insertIfAbsent(result.getMchid(), local, status, notice.getRawData().getId())
        ? Receipt.STORED : Receipt.RETRY;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
