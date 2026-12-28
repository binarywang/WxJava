# 微信小店售后查询

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

按 `store.getConfig().getAppid()`、操作人和本地售后记录编号核对权限。只从已授权记录中取出小店售后单号、原订单号和上次更新时间。两个编号都保留原始字符串。调用 `get` 时传入售后单号。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfo;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfoResponse;
import com.binarywang.wxjava.store.enums.AfterSaleStatus;
import com.binarywang.wxjava.store.enums.AfterSaleType;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Arrays;

class StoreAfterSale {
  interface Snapshot {
    // 绑定已授权的售后记录，写入时再次核对权限和版本。
    boolean save(String type, String status, long updatedAt);
    void review(long updatedAt);
  }

  static boolean refresh(WxStoreService store, String afterSaleId, String orderId, long updatedAt,
      Snapshot snapshot) throws WxErrorException {
    if (afterSaleId == null || afterSaleId.trim().isEmpty() || orderId == null || orderId.trim().isEmpty()) {
      return false;
    }
    AfterSaleInfoResponse response = store.getAfterSaleService().get(afterSaleId);
    AfterSaleInfo info = response != null && response.isSuccess() ? response.getInfo() : null;
    if (info == null || !afterSaleId.equals(info.getAfterSaleOrderId()) || !orderId.equals(info.getOrderId())
        || info.getUpdateTime() == null || info.getUpdateTime() <= 0 || info.getUpdateTime() <= updatedAt) {
      return false;
    }
    boolean knownType = Arrays.stream(AfterSaleType.values()).anyMatch(t -> t.getKey().equals(info.getType()));
    boolean knownStatus = Arrays.stream(AfterSaleStatus.values()).anyMatch(s -> s.getKey().equals(info.getStatus()));
    if (!knownType || !knownStatus) {
      snapshot.review(info.getUpdateTime());
      return false;
    }
    return snapshot.save(info.getType(), info.getStatus(), info.getUpdateTime());
  }
}
```

按店铺和售后单号分别保存快照，用 `long` 保存秒级 `update_time`。写入时只接受更新的快照，避免较早的查询覆盖新状态。处理未知值时保留已确认状态，按售后单和更新时间去重核查任务。

按 [AfterSaleType](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/enums/AfterSaleType.java) 的 `getKey()` 识别接口值，例如 `REFUND_GOODS` 对应 `RETURN`。保留 [AfterSaleStatus](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/enums/AfterSaleStatus.java) 中退款完成和退货退款完成的区别。查询只更新本地状态，入库以仓库验收为准，重复查询不能触发退款或库存变更。

## 验收

用[售后查询离线评测](../evaluation.md#微信小店售后查询)检查同一订单多笔售后、跨店查询、未知状态及乱序返回。联调时核对同一售后单的重复查询和人工核查记录。
