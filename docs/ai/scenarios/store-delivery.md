# 微信小店订单发货

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

先[查单](store-order.md)核对可发货状态、售后限制和剩余数量。服务端逐包组装 DeliveryInfo，填入快递公司 deliveryId、运单 waybillId 和包裹商品 productInfos。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;

class StoreDelivery {
  static WxStoreBaseResponse deliver(WxStoreService store, String orderId, List<DeliveryInfo> packages)
      throws WxErrorException {
    return store.getOrderService().deliveryOrder(orderId, packages);
  }
}
```

按店铺、订单和包裹记录提交状态。核对响应业务码，超时先回查真实发货状态，再补交未发包裹。

## 验收

模拟拆单和部分发货，验证每个商品的累计发货量不超过可发数量，重复点击不会重复提交。
