package example;

import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

public final class OrderQueryAdapter {
  public static String query(WxPayService pay, Order order) throws WxPayException {
    if (order == null || blank(order.appId) || blank(order.merchant) || order.cents <= 0
        || order.orderNo == null || !order.orderNo.matches("[a-zA-Z0-9_*-]{6,32}")) {
      throw new IllegalArgumentException("本地订单无效");
    }
    String known = order.transaction();
    if (known != null && blank(known)) {
      throw new IllegalArgumentException("本地交易号无效");
    }
    WxPayOrderQueryV3Result row = pay.queryOrderV3(null, order.orderNo);
    if (row == null || !order.appId.equals(row.getAppid()) || !order.merchant.equals(row.getMchid())
        || !order.orderNo.equals(row.getOutTradeNo()) || (known != null && !known.equals(row.getTransactionId()))) {
      throw new IllegalArgumentException("支付查询结果与订单不符");
    }
    WxPayOrderQueryV3Result.Amount amount = row.getAmount();
    Integer total = amount == null ? null : amount.getTotal();
    String currency = amount == null ? null : amount.getCurrency();
    if ((total != null && total != order.cents) || (currency != null && !"CNY".equals(currency))) {
      throw new IllegalArgumentException("订单总额或币种不符");
    }
    String state = row.getTradeState();
    if ("SUCCESS".equals(state) || "REFUND".equals(state)) {
      if (blank(row.getTransactionId()) || total == null || currency == null) {
        throw new IllegalArgumentException("支付信息不完整");
      }
      return state;
    }
    if ("NOTPAY".equals(state) || "CLOSED".equals(state) || "USERPAYING".equals(state)
        || "REVOKED".equals(state) || "PAYERROR".equals(state)) {
      return state;
    }
    throw new IllegalArgumentException("未知支付状态");
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
