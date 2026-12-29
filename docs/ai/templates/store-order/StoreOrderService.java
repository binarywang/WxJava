package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.binarywang.wxjava.store.enums.WxOrderStatus;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class StoreOrderService {
  public interface Snapshots {
    // 校验登录人、店铺及本地订单归属，返回不可变的绑定快照。无权访问时返回 null。
    Grant authorize(String operator, String appId, String localId);

    // 在同一事务内复核权限和订单映射，仅当库内更新时间更早时写入。未写入返回 false。
    boolean saveIfNewer(Grant grant, int status, int updateTime);
  }

  public static final class Grant {
    public final String operator, appId, localId, storeOrderId;
    public final int updatedAt;

    public Grant(String operator, String appId, String localId, String storeOrderId, int updatedAt) {
      this.operator = operator;
      this.appId = appId;
      this.localId = localId;
      this.storeOrderId = storeOrderId;
      this.updatedAt = updatedAt;
    }
  }

  public static final class Summary {
    public final int status, updateTime;

    private Summary(int status, int updateTime) {
      this.status = status;
      this.updateTime = updateTime;
    }
  }

  private final WxStoreService store;
  private final Snapshots snapshots;

  public StoreOrderService(WxStoreService store, Snapshots snapshots) {
    this.store = store;
    this.snapshots = snapshots;
  }

  public Summary refresh(String operator, String localId) throws WxErrorException {
    String appId = store.getConfig().getAppid();
    if (blank(appId) || blank(operator) || blank(localId)) {
      throw new SecurityException();
    }
    Grant grant = snapshots.authorize(operator, appId, localId);
    if (grant == null || !operator.equals(grant.operator) || !appId.equals(grant.appId)
        || !localId.equals(grant.localId) || blank(grant.storeOrderId)) {
      throw new SecurityException();
    }
    OrderInfoResponse response = store.getOrderService().getOrder(grant.storeOrderId, true);
    if (response == null || !response.isSuccess()) {
      throw new WxErrorException("小店订单查询失败");
    }
    OrderInfo order = response.getOrder();
    if (order == null || !grant.storeOrderId.equals(order.getOrderId()) || order.getStatus() == null
        || order.getUpdateTime() == null || order.getUpdateTime() <= 0) {
      throw new WxErrorException("小店订单响应不匹配");
    }
    int status = order.getStatus();
    int time = order.getUpdateTime();
    if (time <= grant.updatedAt) {
      return null;
    }
    for (WxOrderStatus known : WxOrderStatus.values()) {
      if (known.getKey() == status) {
        return snapshots.saveIfNewer(grant, status, time) ? new Summary(status, time) : null;
      }
    }
    return null;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
