# 微信小店订单查询

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

按店铺和订单号定位订单。先用 `store.getConfig().getAppid()`、操作人和本地订单编号查询已授权的订单记录。无权访问时停止。以下方法只接收记录中的小店订单号和上次保存的更新时间。订单号全程用字符串，保留前导零。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.binarywang.wxjava.store.enums.WxOrderStatus;
import me.chanjar.weixin.common.error.WxErrorException;

class StoreOrder {
  interface Snapshot {
    // 绑定本次授权和订单，在事务中复核权限并比较最新更新时间。
    boolean saveIfNewer(int status, int updateTime);
  }

  static boolean refresh(WxStoreService store, String storeOrderId, int updatedAt, Snapshot snapshot)
      throws WxErrorException {
    if (storeOrderId == null || storeOrderId.trim().isEmpty()) {
      return false;
    }
    OrderInfoResponse response = store.getOrderService().getOrder(storeOrderId, true);
    if (response == null || !response.isSuccess()) {
      return false;
    }
    OrderInfo order = response.getOrder();
    if (order == null || !storeOrderId.equals(order.getOrderId()) || order.getStatus() == null
        || order.getUpdateTime() == null || order.getUpdateTime() <= 0 || order.getUpdateTime() <= updatedAt) {
      return false;
    }
    for (WxOrderStatus status : WxOrderStatus.values()) {
      if (status.getKey() == order.getStatus()) {
        return snapshot.saveIfNewer(order.getStatus(), order.getUpdateTime());
      }
    }
    return false;
  }
}
```

[双参数查询](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/api/WxStoreOrderService.java)传入 `true` 请求脱敏。只提取业务需要的字段，避免记录完整响应和收货信息。示例返回 true 表示写入了新快照，false 表示未更新。

按 [OrderInfo](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/bean/order/OrderInfo.java) 的秒级 `update_time` 比较先后。写入时按店铺和订单定位，只有库内时间仍早于返回时间才更新。同秒状态冲突或出现未知状态时保留原快照并安排核对，不按状态码大小排序。

## 验收

用[小店订单离线评测](../evaluation.md#微信小店订单查询)检查跨店查询、订单号不匹配、业务失败、重复和乱序响应。联调时验证并发更新与权限撤销均能阻止过期写入。
