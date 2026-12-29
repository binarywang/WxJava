package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result.AppResult;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PayAppService {
  public interface Orders {
    /**
     * Atomically claim a pending order belonging to this buyer, merchant and application.
     * Return null if unauthorized or already claimed in any channel. Reconcile unknown attempts first.
     */
    Order claim(String buyer, String orderNo, String merchant, String appId);

    /** Record only the prepayment attempt. Never mark paid or overwrite a concurrent payment notification. */
    void recordPrepay(String merchant, String orderNo, String prepayId);
  }

  public static final class Order {
    public final String orderNo;
    public final int cents;
    public final String description;
    public final boolean profitSharing;

    public Order(String orderNo, int cents, String description) {
      this(orderNo, cents, description, false);
    }

    // 仅从服务端已核准的订单读取分账标记。
    public Order(String orderNo, int cents, String description, boolean profitSharing) {
      this.profitSharing = profitSharing;
      this.orderNo = orderNo;
      this.cents = cents;
      this.description = description;
    }
  }

  private final WxPayService pay;
  private final Orders orders;

  public PayAppService(WxPayService pay, Orders orders) {
    this.pay = pay;
    this.orders = orders;
  }

  public Map<String, String> create(String buyer, String orderNo) throws WxPayException {
    if (blank(buyer) || orderNo == null || !orderNo.matches("[a-zA-Z0-9_*-]{6,32}")) {
      return null;
    }
    String merchant = pay.getConfig().getMchId();
    String appId = pay.getConfig().getAppId();
    String notifyUrl = pay.getConfig().getNotifyUrl();
    if (blank(merchant) || blank(appId) || blank(notifyUrl)) {
      throw new IllegalStateException("支付配置不完整");
    }
    URI callback = URI.create(notifyUrl);
    if (!"https".equalsIgnoreCase(callback.getScheme()) || callback.getHost() == null
        || callback.getUserInfo() != null || callback.getFragment() != null) {
      throw new IllegalStateException("请检查支付通知地址");
    }
    Order order = orders.claim(buyer, orderNo, merchant, appId);
    if (order == null || !orderNo.equals(order.orderNo) || order.cents <= 0 || blank(order.description)) {
      return null;
    }
    WxPayUnifiedOrderV3Request request = new WxPayUnifiedOrderV3Request();
    request.setAppid(appId);
    request.setMchid(merchant);
    request.setOutTradeNo(order.orderNo);
    request.setDescription(order.description);
    request.setNotifyUrl(notifyUrl);
    WxPayUnifiedOrderV3Request.Amount amount = new WxPayUnifiedOrderV3Request.Amount();
    amount.setTotal(order.cents);
    amount.setCurrency("CNY");
    request.setAmount(amount);
    if (order.profitSharing) {
      WxPayUnifiedOrderV3Request.SettleInfo settleInfo = new WxPayUnifiedOrderV3Request.SettleInfo();
      settleInfo.setProfitSharing(true);
      request.setSettleInfo(settleInfo);
    }
    AppResult result = pay.createOrderV3(TradeTypeEnum.APP, request);
    if (result == null || !appId.equals(result.getAppid()) || !merchant.equals(result.getPartnerId())
        || blank(result.getPrepayId()) || !"Sign=WXPay".equals(result.getPackageValue())
        || blank(result.getNoncestr()) || blank(result.getTimestamp()) || blank(result.getSign())) {
      throw new WxPayException("APP 调起参数缺失或与订单不符，请先查单");
    }
    orders.recordPrepay(merchant, orderNo, result.getPrepayId());
    // Keep the mobile field names independent of Spring MVC's JSON converter.
    Map<String, String> fields = new LinkedHashMap<>();
    fields.put("appid", result.getAppid());
    fields.put("partnerid", result.getPartnerId());
    fields.put("prepayid", result.getPrepayId());
    fields.put("package", result.getPackageValue());
    fields.put("noncestr", result.getNoncestr());
    fields.put("timestamp", result.getTimestamp());
    fields.put("sign", result.getSign());
    return fields;
  }

  private static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
