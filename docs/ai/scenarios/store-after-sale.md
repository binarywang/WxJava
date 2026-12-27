# 微信小店售后查询

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

使用售后单号而非订单号。先从当前店铺的业务记录取得关联关系。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfoResponse;
import me.chanjar.weixin.common.error.WxErrorException;

class StoreAfterSale {
  static AfterSaleInfoResponse read(WxStoreService store, String afterSaleId) throws WxErrorException {
    return store.getAfterSaleService().get(afterSaleId);
  }
}
```

校验响应与归属后按售后单更新状态。一个订单可能有多个售后单，退款完成、退货入库分别处理。

## 验收

同一订单两个售后单独立推进。重复查询不重复入库，未知状态转人工核对。
