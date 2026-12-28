import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyV3Result;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;

import java.lang.reflect.Proxy;

/** Exercise the adapted, repository-owned notification guides against the pinned 4.1.0 API. */
public final class LegacyNotifyAcceptance {
  private static final String RAW = " { \"example\": \"通知\" }\n";

  private static WxPayService service(String operation, Object response) {
    return (WxPayService) Proxy.newProxyInstance(WxPayService.class.getClassLoader(),
        new Class<?>[]{WxPayService.class}, (proxy, method, args) -> {
          if (!operation.equals(method.getName()) || args.length != 2 || !RAW.equals(args[0])) {
            throw new AssertionError("Unexpected operation or changed body");
          }
          SignatureHeader header = (SignatureHeader) args[1];
          if (header == null || !"time".equals(header.getTimeStamp()) || !"nonce".equals(header.getNonce())
              || !"signature".equals(header.getSignature()) || !"serial".equals(header.getSerial())) {
            throw new AssertionError("Incorrect notification headers");
          }
          return response;
        });
  }

  public static void main(String[] args) throws Exception {
    WxPayOrderNotifyV3Result order = new WxPayOrderNotifyV3Result();
    order.setResult(new WxPayOrderNotifyV3Result.DecryptNotifyResult());
    WxPayService payment = service("parseOrderNotifyV3Result", order);
    if (PayNotify.parse(payment, RAW, "time", "nonce", "signature", "serial") != order.getResult()) {
      throw new AssertionError("Wrong order notification result");
    }
    WxPayRefundNotifyV3Result notice = new WxPayRefundNotifyV3Result();
    notice.setResult(new WxPayRefundNotifyV3Result.DecryptNotifyResult());
    WxPayRefundNotifyV3Result.Amount amount = new WxPayRefundNotifyV3Result.Amount();
    notice.getResult().setAmount(amount);
    WxPayService refund = service("parseRefundNotifyV3Result", notice);
    for (String value : new String[]{"1", "350", "2147483647"}) {
      amount.setRefund(value);
      if (PayRefundNotify.parse(refund, RAW, "time", "nonce", "signature", "serial") != notice) {
        throw new AssertionError("Wrong refund notification result");
      }
    }
    for (String value : new String[]{null, "", " 1", "0", "-1", "+1", "1.2", "1e3", "2147483648", "99999999999"}) {
      amount.setRefund(value);
      try {
        PayRefundNotify.parse(refund, RAW, "time", "nonce", "signature", "serial");
        throw new AssertionError("Invalid refund accepted");
      } catch (IllegalStateException expected) {
        if (!"退款金额无效".equals(expected.getMessage())) {
          throw expected;
        }
      }
    }
  }
}
