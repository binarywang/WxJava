package example;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.binarywang.wxjava.store.enums.WxOrderStatus;
import me.chanjar.weixin.common.error.WxErrorException;

public final class ShopOrderAdapter {
  public static boolean refresh(WxStoreService wx, Snapshots store, String operator, String localId)
      throws WxErrorException {
    String appId = wx.getConfig().getAppid();
    if (blank(appId) || blank(operator) || blank(localId)) {
      return false;
    }
    Snapshots.Grant grant = store.authorize(operator, appId, localId);
    if (grant == null || blank(grant.storeOrderId)) {
      return false;
    }
    OrderInfoResponse response = wx.getOrderService().getOrder(grant.storeOrderId, true);
    if (response == null || !response.isSuccess()) {
      return false;
    }
    OrderInfo order = response.getOrder();
    if (order == null || !grant.storeOrderId.equals(order.getOrderId()) || order.getStatus() == null
        || order.getUpdateTime() == null || order.getUpdateTime() <= 0 || order.getUpdateTime() <= grant.updatedAt) {
      return false;
    }
    for (WxOrderStatus status : WxOrderStatus.values()) {
      if (status.getKey() == order.getStatus()) {
        return store.saveIfNewer(grant, order.getStatus(), order.getUpdateTime());
      }
    }
    return false;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
