package example;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

public final class NotifyAdapter {
  public static boolean accept(WxPayService pay, Order order, String raw, String timestamp,
                               String nonce, String signature, String serial) throws WxPayException {
    for (String part : new String[]{raw, timestamp, nonce, signature, serial}) {
      if (part == null || part.trim().isEmpty()) {
        throw new IllegalArgumentException("支付通知不完整");
      }
    }
    SignatureHeader header = new SignatureHeader();
    header.setTimeStamp(timestamp);
    header.setNonce(nonce);
    header.setSignature(signature);
    header.setSerial(serial);
    WxPayNotifyV3Result notice = pay.parseOrderNotifyV3Result(raw, header);
    WxPayNotifyV3Result.DecryptNotifyResult result = notice == null ? null : notice.getResult();
    if (result == null || !"SUCCESS".equals(result.getTradeState()) || !order.appId.equals(result.getAppid())
        || !order.merchant.equals(result.getMchid()) || !order.orderNo.equals(result.getOutTradeNo())
        || result.getAmount() == null || !Integer.valueOf(order.cents).equals(result.getAmount().getTotal())
        || !"CNY".equals(result.getAmount().getCurrency())) {
      throw new IllegalArgumentException("通知与本地订单不符");
    }
    String tx = result.getTransactionId();
    if (tx == null || tx.trim().isEmpty()) {
      throw new IllegalArgumentException("缺少交易号");
    }
    return order.credit(tx);
  }
}
