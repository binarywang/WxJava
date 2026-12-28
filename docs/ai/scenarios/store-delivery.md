# 微信小店订单发货

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

以下示例适用于自寄快递。先用小店 AppID、操作人和本地批次号查出获授权的订单与包裹。订单号、商品 ID、SKU ID 和运单号均保留原字符串。每条明细用 `FreightProductInfo` 的 `setProductId`、`setSkuId` 和 `setProductCnt` 填入商品、SKU 和正整数数量。

提交前按商品 ID 和 SKU ID 的组合跨包裹累计数量。用 `long` 累加，逐项核对扣除历史发货和在途预留后的剩余数量。同一批次不能重复使用同一家快递公司的同一运单。整批校验通过后再[查单](store-order.md)。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.delivery.FreightProductInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;

class StoreDelivery {
  enum Outcome { ACCEPTED, REJECTED, UNKNOWN }

  interface Batch {
    // 绑定已校验的批次，原子复核权限、可发量和包裹是否已经提交。
    boolean reserve();
    void record(Outcome outcome);
  }

  static DeliveryInfo pack(String deliveryId, String waybillId, List<FreightProductInfo> items) {
    DeliveryInfo info = new DeliveryInfo();
    info.setDeliverType(1);
    info.setDeliveryId(deliveryId);
    info.setWaybillId(waybillId);
    info.setProductInfos(items);
    return info;
  }

  static boolean deliver(WxStoreService store, String storeOrderId, List<DeliveryInfo> packages, Batch batch)
      throws WxErrorException {
    OrderInfoResponse response = store.getOrderService().getOrder(storeOrderId, true);
    OrderInfo order = response != null && response.isSuccess() ? response.getOrder() : null;
    if (order == null || !storeOrderId.equals(order.getOrderId())
        || !(Integer.valueOf(20).equals(order.getStatus()) || Integer.valueOf(21).equals(order.getStatus()))
        || order.getAfterSaleDetail() == null
        || !Integer.valueOf(0).equals(order.getAfterSaleDetail().getOnAfterSaleOrderCnt())
        || !batch.reserve()) {
      return false;
    }
    WxStoreBaseResponse result;
    try {
      result = store.getOrderService().deliveryOrder(storeOrderId, packages);
    } catch (WxErrorException | RuntimeException e) {
      batch.record(Outcome.UNKNOWN);
      throw e;
    }
    Outcome outcome = result == null || result.getErrCode() == WxStoreBaseResponse.INTERNAL_ERROR_CODE
        ? Outcome.UNKNOWN : result.isSuccess() ? Outcome.ACCEPTED : Outcome.REJECTED;
    batch.record(outcome);
    return outcome == Outcome.ACCEPTED;
  }
}
```

示例采用保守规则，仅允许[待发货或部分发货](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/enums/WxOrderStatus.java)，且正在售后的单数必须明确为 0。按店铺、订单和包裹持久化预留及提交结果。

[响应解析工具](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/util/ResponseUtils.java)在无法解码时会尝试构造内部错误响应。遇到内部错误码 `-99`、超时或本地登记失败时保留预留记录，先回查真实发货状态，再补交确认未发的包裹。

## 验收

用[发货离线评测](../evaluation.md#微信小店订单发货)验证拆包、多 SKU、数量溢出、售后限制和重复提交。联调时另行检查实际物流公司编码、订单状态和多节点预留事务。
