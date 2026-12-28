package example.wxjava;

import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

@Service
public class PayOrderQueryService {
  public interface Orders {
    /** Return a local CNY order only if it belongs to this merchant and app and the user may read it. */
    Order findAuthorized(String user, String merchant, String appId, String orderNo);
  }

  public static final class Order {
    public final String orderNo;
    public final int cents;
    public final String transactionId;

    /** Use the original total in cents and null for a transaction ID not yet recorded. */
    public Order(String orderNo, int cents, String transactionId) {
      this.orderNo = orderNo;
      this.cents = cents;
      this.transactionId = transactionId;
    }
  }

  private final WxPayService pay;
  private final Orders orders;

  public PayOrderQueryService(WxPayService pay, Orders orders) {
    this.pay = pay;
    this.orders = orders;
  }

  /** Return the verified state, or null if the caller has no readable local order. */
  public String query(String user, String orderNo) throws WxPayException {
    if (blank(user) || orderNo == null || !orderNo.matches("[a-zA-Z0-9_*-]{6,32}")) {
      return null;
    }
    WxPayConfig config = pay.getConfig();
    if (config == null || blank(config.getMchId()) || blank(config.getAppId())) {
      throw new WxPayException("支付账号配置不完整");
    }
    String merchant = config.getMchId();
    String appId = config.getAppId();
    Order local = orders.findAuthorized(user, merchant, appId, orderNo);
    if (local == null || !orderNo.equals(local.orderNo) || local.cents <= 0
        || (local.transactionId != null && blank(local.transactionId))) {
      return null;
    }
    WxPayOrderQueryV3Result row = pay.queryOrderV3(null, local.orderNo);
    if (row == null || !appId.equals(row.getAppid()) || !merchant.equals(row.getMchid())
        || !local.orderNo.equals(row.getOutTradeNo())
        || (local.transactionId != null && !local.transactionId.equals(row.getTransactionId()))) {
      throw new WxPayException("支付查询结果与订单不符");
    }
    String state = row.getTradeState();
    WxPayOrderQueryV3Result.Amount amount = row.getAmount();
    if (amount != null && ((amount.getTotal() != null && amount.getTotal() != local.cents)
        || (amount.getCurrency() != null && !"CNY".equals(amount.getCurrency())))) {
      throw new WxPayException("支付金额或币种不符");
    }
    if ("SUCCESS".equals(state) || "REFUND".equals(state)) {
      if (blank(row.getTransactionId()) || amount == null || amount.getTotal() == null
          || amount.getCurrency() == null) {
        throw new WxPayException("支付结果待核实");
      }
      return state;
    }
    if ("NOTPAY".equals(state) || "CLOSED".equals(state) || "USERPAYING".equals(state)
        || "REVOKED".equals(state) || "PAYERROR".equals(state)) {
      return state;
    }
    throw new WxPayException("未知支付状态");
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
