package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PayJsapiService {
  public interface Orders {
    /** Atomically claim one payable order for this user and merchant, or return null.
     * Load the buyer's OpenID for appId and the order total from trusted storage.
     * Reconcile prior attempts before allowing another claim.
     */
    Order claim(String user, String orderNo, String merchant, String appId);

    /** Record the prepayment attempt. This must not mark the order paid. */
    void recordPrepay(String merchant, String orderNo, String prepayId);
  }

  public static final class Order {
    public final int cents;
    public final String openId;
    public final String description;
    public final boolean profitSharing;

    public Order(int cents, String openId, String description) {
      this(cents, openId, description, false);
    }

    // 仅从服务端已核准的订单读取分账标记。
    public Order(int cents, String openId, String description, boolean profitSharing) {
      this.profitSharing = profitSharing;
      this.cents = cents;
      this.openId = openId;
      this.description = description;
    }
  }

  private final WxPayService pay;
  private final Orders orders;

  public PayJsapiService(WxPayService pay, Orders orders) {
    this.pay = pay;
    this.orders = orders;
  }

  public Map<String, String> create(String user, String orderNo) throws WxPayException {
    String appId = pay.getConfig().getAppId();
    String merchant = pay.getConfig().getMchId();
    String notifyUrl = pay.getConfig().getNotifyUrl();
    if (blank(appId) || blank(merchant) || blank(notifyUrl)) {
      throw new IllegalStateException("支付配置不完整");
    }
    URI target = URI.create(notifyUrl);
    if (!"https".equalsIgnoreCase(target.getScheme()) || target.getHost() == null
        || target.getUserInfo() != null || target.getFragment() != null) {
      throw new IllegalStateException("请检查支付通知地址");
    }
    if (blank(user) || blank(orderNo)) {
      return null;
    }
    Order order = orders.claim(user, orderNo, merchant, appId);
    if (order == null || order.cents <= 0 || blank(order.openId) || blank(order.description)) {
      return null;
    }
    WxPayUnifiedOrderV3Request request = new WxPayUnifiedOrderV3Request();
    request.setAppid(appId);
    request.setMchid(merchant);
    request.setOutTradeNo(orderNo);
    request.setNotifyUrl(notifyUrl);
    request.setDescription(order.description);
    WxPayUnifiedOrderV3Request.Amount amount = new WxPayUnifiedOrderV3Request.Amount();
    amount.setTotal(order.cents);
    amount.setCurrency("CNY");
    request.setAmount(amount);
    if (order.profitSharing) {
      WxPayUnifiedOrderV3Request.SettleInfo settleInfo = new WxPayUnifiedOrderV3Request.SettleInfo();
      settleInfo.setProfitSharing(true);
      request.setSettleInfo(settleInfo);
    }
    WxPayUnifiedOrderV3Request.Payer payer = new WxPayUnifiedOrderV3Request.Payer();
    payer.setOpenid(order.openId);
    request.setPayer(payer);
    WxPayUnifiedOrderV3Result.JsapiResult result = pay.createOrderV3(TradeTypeEnum.JSAPI, request);
    if (result == null || !appId.equals(result.getAppId()) || blank(result.getPrepayId())
        || !("prepay_id=" + result.getPrepayId()).equals(result.getPackageValue())
        || blank(result.getNonceStr()) || blank(result.getTimeStamp()) || !"RSA".equals(result.getSignType())
        || blank(result.getPaySign())) {
      throw new WxPayException("JSAPI 调起参数缺失或与订单不符，请先查单");
    }
    orders.recordPrepay(merchant, orderNo, result.getPrepayId());
    Map<String, String> fields = new LinkedHashMap<>();
    fields.put("appId", result.getAppId());
    fields.put("timeStamp", result.getTimeStamp());
    fields.put("nonceStr", result.getNonceStr());
    fields.put("package", result.getPackageValue());
    fields.put("signType", result.getSignType());
    fields.put("paySign", result.getPaySign());
    return fields;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
