package example;

import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

public final class RefundAdapter {
  public static WxPayRefundV3Result apply(WxPayService pay, Refund refund) throws WxPayException {
    if (refund.cents <= 0 || refund.cents > refund.total || refund.refundNo == null || refund.refundNo.trim().isEmpty()) {
      throw new IllegalArgumentException("退款信息无效");
    }
    WxPayRefundV3Request request = new WxPayRefundV3Request();
    request.setOutTradeNo(refund.orderNo);
    request.setOutRefundNo(refund.refundNo);
    WxPayRefundV3Request.Amount amount = new WxPayRefundV3Request.Amount();
    amount.setTotal(refund.total);
    amount.setRefund(refund.cents);
    amount.setCurrency("CNY");
    request.setAmount(amount);
    return pay.refundV3(request);
  }

  public static boolean refresh(WxPayService pay, Refund refund) throws WxPayException {
    WxPayRefundQueryV3Result result = pay.refundQueryV3(refund.refundNo);
    if (result == null || !refund.orderNo.equals(result.getOutTradeNo())
        || !refund.refundNo.equals(result.getOutRefundNo()) || !refund.transaction.equals(result.getTransactionId())
        || result.getAmount() == null || !"CNY".equals(result.getAmount().getCurrency())
        || !Integer.valueOf(refund.total).equals(result.getAmount().getTotal())
        || !Integer.valueOf(refund.cents).equals(result.getAmount().getRefund())) {
      throw new IllegalArgumentException("退款单不匹配");
    }
    if ("PROCESSING".equals(result.getStatus())) {
      return false;
    }
    if (!"SUCCESS".equals(result.getStatus())) {
      throw new IllegalStateException("待核实退款状态");
    }
    return refund.confirm();
  }
}
