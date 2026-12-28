package example;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.delivery.FreightProductInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import example.Shipments.*;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.*;

public final class DispatchAdapter {
  public static boolean send(WxStoreService wx, Shipments store, String operator, String batchId)
      throws WxErrorException {
    String appId = wx.getConfig().getAppid();
    if (blank(appId) || blank(operator) || blank(batchId)) {
      return false;
    }
    Batch batch = store.load(operator, appId, batchId);
    if (batch == null || blank(batch.storeOrderId) || batch.boxes == null || batch.boxes.isEmpty()) {
      return false;
    }
    List<DeliveryInfo> packages = build(batch);
    if (packages == null) {
      return false;
    }
    OrderInfoResponse response = wx.getOrderService().getOrder(batch.storeOrderId, true);
    OrderInfo order = response != null && response.isSuccess() ? response.getOrder() : null;
    if (order == null || !batch.storeOrderId.equals(order.getOrderId())
        || !(Integer.valueOf(20).equals(order.getStatus()) || Integer.valueOf(21).equals(order.getStatus()))
        || order.getAfterSaleDetail() == null || !Integer.valueOf(0).equals(order.getAfterSaleDetail().getOnAfterSaleOrderCnt())
        || !store.reserve(batch)) {
      return false;
    }
    WxStoreBaseResponse result;
    try {
      result = wx.getOrderService().deliveryOrder(batch.storeOrderId, packages);
    } catch (WxErrorException | RuntimeException e) {
      store.record(batch, Outcome.UNKNOWN);
      throw e;
    }
    Outcome outcome = result == null || result.getErrCode() == WxStoreBaseResponse.INTERNAL_ERROR_CODE
        ? Outcome.UNKNOWN : result.isSuccess() ? Outcome.ACCEPTED : Outcome.REJECTED;
    store.record(batch, outcome);
    return outcome == Outcome.ACCEPTED;
  }

  private static List<DeliveryInfo> build(Batch batch) {
    Set<List<String>> waybills = new HashSet<>();
    Map<List<String>, Long> totals = new HashMap<>();
    List<DeliveryInfo> packages = new ArrayList<>();
    for (Box box : batch.boxes) {
      if (box == null || blank(box.carrier) || blank(box.waybill) || box.lines == null || box.lines.isEmpty()
          || !waybills.add(Arrays.asList(box.carrier, box.waybill))) {
        return null;
      }
      List<FreightProductInfo> products = new ArrayList<>();
      for (Line line : box.lines) {
        if (line == null || blank(line.product) || blank(line.sku) || line.count <= 0) {
          return null;
        }
        long total = totals.merge(Arrays.asList(line.product, line.sku), (long) line.count, Long::sum);
        if (total > batch.remaining(line.product, line.sku)) {
          return null;
        }
        FreightProductInfo product = new FreightProductInfo();
        product.setProductId(line.product);
        product.setSkuId(line.sku);
        product.setProductCnt(line.count);
        products.add(product);
      }
      DeliveryInfo info = new DeliveryInfo();
      info.setDeliverType(1);
      info.setDeliveryId(box.carrier);
      info.setWaybillId(box.waybill);
      info.setProductInfos(products);
      packages.add(info);
    }
    return packages;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
