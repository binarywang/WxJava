package example;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

public final class RefundFollowupAdapter {
  public static String query(WxPayService pay, Refund refund, String refundId) throws WxPayException {
    require(refundId, refund.refundNo);
    WxPayRefundQueryV3Result row = pay.refundQueryV3(refund.refundNo);
    if (row == null || !refundId.equals(row.getRefundId()) || !refund.refundNo.equals(row.getOutRefundNo())
        || !refund.orderNo.equals(row.getOutTradeNo()) || !refund.transaction.equals(row.getTransactionId())
        || row.getAmount() == null || !"CNY".equals(row.getAmount().getCurrency())
        || !Integer.valueOf(refund.total).equals(row.getAmount().getTotal())
        || !Integer.valueOf(refund.cents).equals(row.getAmount().getRefund())) {
      throw new IllegalArgumentException("查询结果不符");
    }
    String status = row.getStatus();
    if (!"PROCESSING".equals(status) && !terminalEvent(status)) {
      throw new IllegalArgumentException("查询状态未知");
    }
    return status;
  }

  public static boolean accept(WxPayService pay, Refund refund, String refundId, String raw, String timestamp,
                               String nonce, String signature, String serial) throws WxPayException {
    require(refundId, refund.refundNo, raw, timestamp, nonce, signature, serial);
    SignatureHeader header = new SignatureHeader();
    header.setTimeStamp(timestamp);
    header.setNonce(nonce);
    header.setSignature(signature);
    header.setSerial(serial);
    WxPayRefundNotifyV3Result notice = pay.parseRefundNotifyV3Result(raw, header);
    WxPayRefundNotifyV3Result.DecryptNotifyResult event = notice == null ? null : notice.getResult();
    if (event == null || notice.getRawData() == null || !terminalEvent(event.getRefundStatus())
        || !("REFUND." + event.getRefundStatus()).equals(notice.getRawData().getEventType())
        || event.getMchid() == null || !event.getMchid().equals(pay.getConfig().getMchId())
        || !refund.refundNo.equals(event.getOutRefundNo()) || !refundId.equals(event.getRefundId())
        || !refund.orderNo.equals(event.getOutTradeNo()) || !refund.transaction.equals(event.getTransactionId())
        || event.getAmount() == null || !Integer.valueOf(refund.total).equals(event.getAmount().getTotal())
        || !Integer.valueOf(refund.cents).equals(event.getAmount().getRefund())) {
      throw new IllegalArgumentException("通知与退款单不符");
    }
    if (!"SUCCESS".equals(event.getRefundStatus())) {
      return false;
    }
    return refund.confirm();
  }

  private static boolean terminalEvent(String status) {
    return "SUCCESS".equals(status) || "CLOSED".equals(status) || "ABNORMAL".equals(status);
  }

  private static void require(String... values) {
    for (String value : values) {
      if (value == null || value.trim().isEmpty()) {
        throw new IllegalArgumentException("必填项为空");
      }
    }
  }
}
