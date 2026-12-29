package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressGetOrderRequest;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MiniappLogisticsService {
  public interface Parcels {
    /** Return the buyer's authorized shipment for this application, or null if unavailable. */
    Shipment find(String appId, String user, String orderId, String parcelId);
  }

  public static final class Shipment {
    public final String expressOrderId;
    public final String openId;
    public final String deliveryId;
    public final String waybillId;

    public Shipment(String expressOrderId, String openId, String deliveryId, String waybillId) {
      this.expressOrderId = expressOrderId;
      this.openId = openId;
      this.deliveryId = deliveryId;
      this.waybillId = waybillId;
    }
  }

  /** Buyer-facing fields only. Free-text courier messages may include contact details. */
  public static final class Event {
    public final long time;
    public final int type;

    public Event(long time, int type) {
      this.time = time;
      this.type = type;
    }
  }

  private final WxMaService wx;
  private final Parcels parcels;

  public MiniappLogisticsService(WxMaService wx, Parcels parcels) {
    this.wx = wx;
    this.parcels = parcels;
  }

  /** Return null for unavailable parcels and an empty list for a waybill without events. */
  public List<Event> track(String user, String orderId, String parcelId) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(user) || blank(orderId) || blank(parcelId)) {
      return null;
    }
    Shipment shipment = parcels.find(appId, user, orderId, parcelId);
    if (shipment == null || blank(shipment.expressOrderId) || blank(shipment.openId)
        || blank(shipment.deliveryId) || blank(shipment.waybillId)) {
      return null;
    }
    WxMaExpressGetOrderRequest request = WxMaExpressGetOrderRequest.builder()
        .orderId(shipment.expressOrderId).openid(shipment.openId)
        .deliveryId(shipment.deliveryId).waybillId(shipment.waybillId).build();
    WxMaExpressPath path = wx.getExpressService().getPath(request);
    if (path == null || !shipment.openId.equals(path.getOpenid())
        || !shipment.deliveryId.equals(path.getDeliveryId()) || !shipment.waybillId.equals(path.getWaybillId())) {
      throw new WxErrorException("运单信息不匹配");
    }
    List<Event> events = new ArrayList<>();
    if (path.getPathItemList() != null) {
      for (WxMaExpressPath.PathItem item : path.getPathItemList()) {
        if (item == null || item.getActionTime() == null || item.getActionType() == null) {
          throw new WxErrorException("轨迹节点不完整");
        }
        events.add(new Event(item.getActionTime(), item.getActionType()));
      }
    }
    return events;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
