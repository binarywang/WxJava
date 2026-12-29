package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.URI;

@Service
public class PayH5Service {
  public interface Orders {
    /**
     * Atomically claim a pending order belonging to this buyer, merchant and application.
     * Return null if unauthorized or already claimed in any channel. Reconcile unknown attempts first.
     */
    Order claim(String buyer, String orderNo, String merchant, String appId);

    /** Record only the issuance of a payment link. Never mark paid or overwrite a concurrent payment notification. */
    void recordIssued(String merchant, String orderNo);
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

  public PayH5Service(WxPayService pay, Orders orders) {
    this.pay = pay;
    this.orders = orders;
  }

  public String create(String buyer, String orderNo, InetAddress payerIp) throws WxPayException {
    if (payerIp == null || blank(buyer) || orderNo == null || !orderNo.matches("[a-zA-Z0-9_*-]{6,32}")) {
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
    WxPayUnifiedOrderV3Request.SceneInfo scene = new WxPayUnifiedOrderV3Request.SceneInfo();
    scene.setPayerClientIp(payerIp.getHostAddress());
    WxPayUnifiedOrderV3Request.H5Info h5 = new WxPayUnifiedOrderV3Request.H5Info();
    h5.setType("Wap");
    scene.setH5Info(h5);
    request.setSceneInfo(scene);
    String h5Url = pay.createOrderV3(TradeTypeEnum.H5, request);
    if (!validLink(h5Url)) {
      throw new WxPayException("H5 跳转链接无效，请先查单");
    }
    orders.recordIssued(merchant, order.orderNo);
    return h5Url;
  }

  private static boolean validLink(String url) {
    if (blank(url)) {
      return false;
    }
    try {
      URI link = URI.create(url);
      return "https".equalsIgnoreCase(link.getScheme()) && link.getHost() != null
          && link.getUserInfo() == null && link.getFragment() == null;
    } catch (IllegalArgumentException invalid) {
      return false;
    }
  }

  private static boolean blank(String value) {
    return value == null || value.chars().allMatch(Character::isWhitespace);
  }
}
