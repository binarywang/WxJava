# 微信小店订单查询

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

按店铺和订单号定位订单。业务入口先检查操作者的店铺权限，使用字符串保存订单号。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import me.chanjar.weixin.common.error.WxErrorException;

class StoreOrder {
  static OrderInfoResponse read(WxStoreService store, String orderId) throws WxErrorException {
    return store.getOrderService().getOrder(orderId);
  }
}
```

检查响应业务状态和订单归属后更新快照。对外仅返回页面需要的字段，不记录收货信息。

## 验收

模拟不存在的订单、重试及乱序事件，历史结果不能覆盖已确认的新状态。
