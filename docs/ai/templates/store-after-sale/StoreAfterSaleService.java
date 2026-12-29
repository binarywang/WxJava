package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfo;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfoResponse;
import com.binarywang.wxjava.store.enums.AfterSaleStatus;
import com.binarywang.wxjava.store.enums.AfterSaleType;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class StoreAfterSaleService {
  public interface Cases {
    // 按登录人、店铺与本地售后记录授权。无权访问时返回 null。
    Grant find(String operator, String appId, String localId);

    // 同一事务复核权限和绑定，仅写入比库内记录更新的快照，冲突返回 false。
    boolean save(Grant grant, String type, String status, long updatedAt);

    // 复核权限后，按店铺、售后单号与更新时间去重登记核查任务，保留已确认状态。
    void review(Grant grant, long updatedAt);
  }

  public static final class Grant {
    public final String operator, appId, localId, afterSaleId, orderId;
    public final long updatedAt;

    public Grant(String operator, String appId, String localId, String afterSaleId, String orderId, long updatedAt) {
      this.operator = operator;
      this.appId = appId;
      this.localId = localId;
      this.afterSaleId = afterSaleId;
      this.orderId = orderId;
      this.updatedAt = updatedAt;
    }
  }

  public static final class Summary {
    public final String type, status;
    public final long updateTime;

    private Summary(String type, String status, long updateTime) {
      this.type = type;
      this.status = status;
      this.updateTime = updateTime;
    }
  }

  private final WxStoreService store;
  private final Cases cases;

  public StoreAfterSaleService(WxStoreService store, Cases cases) {
    this.store = store;
    this.cases = cases;
  }

  public Summary refresh(String operator, String localId) throws WxErrorException {
    String appId = store.getConfig().getAppid();
    if (blank(appId) || blank(operator) || blank(localId)) {
      throw new SecurityException();
    }
    Grant grant = cases.find(operator, appId, localId);
    if (grant == null || !operator.equals(grant.operator) || !appId.equals(grant.appId)
        || !localId.equals(grant.localId) || blank(grant.afterSaleId) || blank(grant.orderId)) {
      throw new SecurityException();
    }
    AfterSaleInfoResponse response = store.getAfterSaleService().get(grant.afterSaleId);
    AfterSaleInfo info = response != null && response.isSuccess() ? response.getInfo() : null;
    if (info == null || !grant.afterSaleId.equals(info.getAfterSaleOrderId())
        || !grant.orderId.equals(info.getOrderId()) || info.getUpdateTime() == null
        || info.getUpdateTime() <= 0 || info.getUpdateTime() <= grant.updatedAt) {
      return null;
    }
    long time = info.getUpdateTime();
    String type = info.getType();
    String status = info.getStatus();
    if (Arrays.stream(AfterSaleType.values()).noneMatch(t -> t.getKey().equals(type))
        || Arrays.stream(AfterSaleStatus.values()).noneMatch(s -> s.getKey().equals(status))) {
      cases.review(grant, time);
      return null;
    }
    return cases.save(grant, type, status, time) ? new Summary(type, status, time) : null;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
