package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressGetOrderRequest;
import example.Parcels.Event;
import example.Parcels.Shipment;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.ArrayList;
import java.util.List;

public final class TrackingAdapter {
  public static List<Event> track(WxMaService wx, Parcels parcels, String session, String orderId, String parcelId)
      throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(session) || blank(orderId) || blank(parcelId)) {
      return null;
    }
    Shipment shipment = parcels.find(appId, session, orderId, parcelId);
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
      throw new IllegalStateException("运单信息不匹配");
    }
    List<Event> events = new ArrayList<>();
    if (path.getPathItemList() != null) {
      for (WxMaExpressPath.PathItem item : path.getPathItemList()) {
        if (item == null || item.getActionTime() == null || item.getActionType() == null) {
          throw new IllegalStateException("轨迹节点不完整");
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
