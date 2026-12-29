package example.wxjava;

import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

@Service
public class PaySharingQueryService {
  public interface Records {
    /** Return only a sharing order the current user may read for this merchant. */
    Sharing findAuthorized(String user, String merchant, String sharingNo);
  }

  public static final class Sharing {
    public final String sharingNo;
    public final String transactionId;
    public final String orderId;

    public Sharing(String sharingNo, String transactionId, String orderId) {
      this.sharingNo = sharingNo;
      this.transactionId = transactionId;
      this.orderId = orderId;
    }
  }

  private final WxPayService pay;
  private final Records records;

  public PaySharingQueryService(WxPayService pay, Records records) {
    this.pay = pay;
    this.records = records;
  }

  public String query(String user, String sharingNo) throws WxPayException {
    if (blank(user) || sharingNo == null || !sharingNo.matches("[a-zA-Z0-9_@*|-]{1,64}")) {
      return null;
    }
    String merchant = pay.getConfig().getMchId();
    if (blank(merchant)) {
      return null;
    }
    Sharing local = records.findAuthorized(user, merchant, sharingNo);
    if (local == null || !sharingNo.equals(local.sharingNo) || local.transactionId == null
        || !local.transactionId.matches("[0-9]{1,64}")) {
      return null;
    }
    ProfitSharingV3Result result = pay.getProfitSharingService().profitSharingQueryV3(local.sharingNo, local.transactionId);
    if (result == null || !local.sharingNo.equals(result.getOutOrderNo())
        || !local.transactionId.equals(result.getTransactionId())
        || !blank(result.getSubMchId()) || blank(result.getOrderId())
        || (local.orderId != null && !local.orderId.equals(result.getOrderId()))) {
      throw new WxPayException("分账查询结果与原记录不符");
    }
    String state = result.getState();
    if ("PROCESSING".equals(state) || "FINISHED".equals(state)) {
      return state;
    }
    throw new WxPayException("分账单状态待核实");
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
