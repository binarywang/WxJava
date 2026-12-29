package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.delivery.FreightProductInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StoreDeliveryService {
  public enum Outcome { ACCEPTED, REJECTED, UNKNOWN, CONFLICT }

  public interface Shipments {
    // 返回独占的批次快照，包含历史发货及在途预留扣减后的可发量。
    Batch find(String operator, String appId, String batchId);
    // 同一事务复核权限、版本、包裹唯一性和可发量，写入持久化预留。冲突返回 false。
    boolean reserve(Batch batch);
    // 按预留版本登记，UNKNOWN 或写入失败时保留占用，等待回查。
    void record(Batch batch, Outcome outcome);
  }

  public static final class Batch {
    public final String operator, appId, batchId, storeOrderId;
    public final long version;
    public final List<DeliveryInfo> packages;
    public final Map<String, Map<String, Integer>> remaining;

    public Batch(String operator, String appId, String batchId, String storeOrderId, long version,
                 List<DeliveryInfo> packages, Map<String, Map<String, Integer>> remaining) {
      this.operator = operator;
      this.appId = appId;
      this.batchId = batchId;
      this.storeOrderId = storeOrderId;
      this.version = version;
      this.packages = packages;
      this.remaining = remaining;
    }
  }

  private final WxStoreService store;
  private final Shipments shipments;

  public StoreDeliveryService(WxStoreService store, Shipments shipments) {
    this.store = store;
    this.shipments = shipments;
  }

  public Outcome send(String operator, String batchId) throws WxErrorException {
    String appId = store.getConfig().getAppid();
    if (invalid(operator) || invalid(appId) || invalid(batchId)) {
      throw new SecurityException();
    }
    Batch batch = shipments.find(operator, appId, batchId);
    if (batch == null || !operator.equals(batch.operator) || !appId.equals(batch.appId)
        || !batchId.equals(batch.batchId)) {
      throw new SecurityException();
    }
    String storeOrderId = batch.storeOrderId;
    if (invalid(storeOrderId) || !valid(batch)) {
      return Outcome.CONFLICT;
    }
    OrderInfoResponse response = store.getOrderService().getOrder(storeOrderId, true);
    OrderInfo order = response != null && response.isSuccess() ? response.getOrder() : null;
    if (order == null || !storeOrderId.equals(order.getOrderId())
        || !(Integer.valueOf(20).equals(order.getStatus()) || Integer.valueOf(21).equals(order.getStatus()))
        || order.getAfterSaleDetail() == null
        || !Integer.valueOf(0).equals(order.getAfterSaleDetail().getOnAfterSaleOrderCnt())
        || !shipments.reserve(batch)) {
      return Outcome.CONFLICT;
    }
    Outcome outcome;
    try {
      WxStoreBaseResponse result = store.getOrderService().deliveryOrder(storeOrderId, batch.packages);
      outcome = result == null || result.getErrCode() == WxStoreBaseResponse.INTERNAL_ERROR_CODE
          ? Outcome.UNKNOWN : result.isSuccess() ? Outcome.ACCEPTED : Outcome.REJECTED;
    } catch (WxErrorException | RuntimeException e) {
      shipments.record(batch, Outcome.UNKNOWN);
      throw e;
    }
    shipments.record(batch, outcome);
    return outcome;
  }

  private static boolean invalid(String value) {
    return value == null || value.trim().isEmpty() || !value.trim().equals(value);
  }

  private static boolean valid(Batch batch) {
    if (batch.packages == null || batch.packages.isEmpty() || batch.remaining == null) {
      return false;
    }
    Set<List<String>> labels = new HashSet<>();
    Map<List<String>, Long> totals = new HashMap<>();
    for (DeliveryInfo box : batch.packages) {
      if (box == null || !Integer.valueOf(1).equals(box.getDeliverType())
          || invalid(box.getDeliveryId()) || invalid(box.getWaybillId())
          || !labels.add(Arrays.asList(box.getDeliveryId(), box.getWaybillId()))
          || box.getProductInfos() == null || box.getProductInfos().isEmpty()) {
        return false;
      }
      for (FreightProductInfo item : box.getProductInfos()) {
        if (item == null || invalid(item.getProductId()) || invalid(item.getSkuId())
            || item.getProductCnt() == null || item.getProductCnt() <= 0) {
          return false;
        }
        Map<String, Integer> skus = batch.remaining.get(item.getProductId());
        Integer limit = skus == null ? null : skus.get(item.getSkuId());
        List<String> key = Arrays.asList(item.getProductId(), item.getSkuId());
        if (limit == null || totals.merge(key, item.getProductCnt().longValue(), Long::sum) > limit) {
          return false;
        }
      }
    }
    return true;
  }
}
