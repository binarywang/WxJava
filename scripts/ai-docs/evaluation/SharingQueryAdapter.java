package example;

import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

public final class SharingQueryAdapter {
  public static String query(WxPayService pay, String sharingNo, String transactionId, String orderId) throws WxPayException {
    if (sharingNo == null || !sharingNo.matches("[a-zA-Z0-9_@*|-]{1,64}")
        || transactionId == null || !transactionId.matches("[0-9]{1,64}")) {
      throw new IllegalArgumentException("分账单号或交易号无效");
    }
    ProfitSharingV3Result row = pay.getProfitSharingService().profitSharingQueryV3(sharingNo, transactionId);
    if (row == null || !sharingNo.equals(row.getOutOrderNo()) || !transactionId.equals(row.getTransactionId())
        || (row.getSubMchId() != null && !row.getSubMchId().trim().isEmpty())
        || row.getOrderId() == null || row.getOrderId().trim().isEmpty()
        || (orderId != null && !orderId.equals(row.getOrderId()))) {
      throw new IllegalArgumentException("分账查询结果与原记录不符");
    }
    String state = row.getState();
    if ("PROCESSING".equals(state) || "FINISHED".equals(state)) {
      return state;
    }
    throw new IllegalArgumentException("分账单状态待核实");
  }
}
