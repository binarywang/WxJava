# 微信小店商品管理

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

按店铺选择服务，使用商品 ID 读取线上或草稿快照。下例取线上数据。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.product.SpuGetResponse;
import me.chanjar.weixin.common.error.WxErrorException;

class StoreProduct {
  static SpuGetResponse read(WxStoreService store, String productId) throws WxErrorException {
    return store.getProductService().getProduct(productId, 1);
  }
}
```

dataType 为 1 取线上，2 取草稿，3 同取。检查响应状态再更新本地商品及 SKU 映射。未上架商品可能没有线上数据，禁止据此删除草稿。

## 验收

模拟同一商品的线上和草稿价格不同，确认不会把草稿发布为线上价格。
