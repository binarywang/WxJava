package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PayNotifyService {
  public interface Ledger {
    /** Return an order from this merchant, or null if it is unknown. */
    Order find(String merchant, String orderNo);

    /** Recheck the order atomically and commit credit and outbox together.
     * Return true only after commit or for an identical prior credit. Propagate storage failures.
     */
    boolean creditIfPending(String merchant, String orderNo, String appId, int cents, String transactionId);
  }

  public static final class Order {
    public final String appId;
    public final int cents;

    public Order(String appId, int cents) {
      this.appId = appId;
      this.cents = cents;
    }
  }

  private final WxPayService pay;
  private final Ledger ledger;

  public PayNotifyService(WxPayService pay, Ledger ledger) {
    this.pay = pay;
    this.ledger = ledger;
  }

  public boolean accept(String raw, String timestamp, String nonce, String signature, String serial) throws WxPayException {
    if (blank(raw) || blank(nonce) || blank(signature) || blank(serial) || timestamp == null
        || !timestamp.matches("[0-9]{1,12}")) {
      return false;
    }
    long seconds = Long.parseLong(timestamp);
    long now = Instant.now().getEpochSecond();
    if (seconds < now - 300 || seconds > now + 300) {
      return false;
    }
    SignatureHeader header = new SignatureHeader();
    header.setTimeStamp(timestamp);
    header.setNonce(nonce);
    header.setSignature(signature);
    header.setSerial(serial);
    WxPayNotifyV3Result notice = pay.parseOrderNotifyV3Result(raw, header);
    WxPayNotifyV3Result.DecryptNotifyResult result = notice == null ? null : notice.getResult();
    if (result == null || !"SUCCESS".equals(result.getTradeState()) || blank(result.getTransactionId())
        || blank(result.getMchid()) || blank(result.getOutTradeNo()) || blank(result.getAppid())
        || !result.getMchid().equals(pay.getConfig().getMchId()) || !result.getAppid().equals(pay.getConfig().getAppId())
        || result.getAmount() == null || !"CNY".equals(result.getAmount().getCurrency())) {
      return false;
    }
    Order order = ledger.find(result.getMchid(), result.getOutTradeNo());
    if (order == null || order.cents <= 0 || !result.getAppid().equals(order.appId)
        || !Integer.valueOf(order.cents).equals(result.getAmount().getTotal())) {
      return false;
    }
    return ledger.creditIfPending(result.getMchid(), result.getOutTradeNo(), order.appId, order.cents,
        result.getTransactionId());
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
