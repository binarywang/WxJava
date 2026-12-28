# 微信小店商品管理

[场景索引](../business.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

按当前用户和店铺 AppID 查出已授权的商品及 SKU 映射，再调用下例。使用平台的 `product_id`、`sku_id`，不要传商家自定义编号。当前 `WxStoreProductServiceImpl` 直接把商品 ID 拼成 JSON 数字，本例只接受无前导零的正整数串，避免转成 long 丢失大编号。

`dataType` 为 1 只取线上，2 只取草稿，3 同取。下例计算草稿售价减线上售价，单位为分。返回 0 表示同价，负数表示降价，null 表示无法比较。示例业务只比较 1 至 10000000 分的售价。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.product.SkuInfo;
import com.binarywang.wxjava.store.bean.product.SpuGetResponse;
import com.binarywang.wxjava.store.bean.product.SpuInfo;
import me.chanjar.weixin.common.error.WxErrorException;

class StoreProduct {
  static Integer difference(WxStoreService store, String productId, String skuId) throws WxErrorException {
    if (productId == null || !productId.matches("[1-9][0-9]*") || skuId == null || skuId.trim().isEmpty()) {
      return null;
    }
    SpuGetResponse response = store.getProductService().getProduct(productId, 3);
    if (response == null || !response.isSuccess()) {
      return null;
    }
    Integer online = price(response.getProduct(), productId, skuId);
    Integer draft = price(response.getEditProduct(), productId, skuId);
    return online == null || draft == null ? null : draft - online;
  }

  private static Integer price(SpuInfo product, String productId, String skuId) {
    if (product == null || !productId.equals(product.getProductId()) || product.getSkus() == null) {
      return null;
    }
    Integer result = null;
    for (SkuInfo sku : product.getSkus()) {
      if (sku == null || !skuId.equals(sku.getSkuId())) {
        continue;
      }
      Integer price = sku.getSalePrice();
      if (result != null || price == null || price < 1 || price > 10000000) {
        return null;
      }
      result = price;
    }
    return result;
  }
}
```

未上架商品可能没有线上快照。此时保留草稿，不用草稿价填补线上价，也不删除本地映射。

## 验收

同一 SKU 线上 105 分、草稿 99 分时应返回 -6，调换 SKU 列表顺序不影响结果。缺少任一快照、商品不匹配或目标 SKU 重复时返回 null。按[商品比价离线评测](../evaluation.md#微信小店商品比价)验证授权和查询行为。
