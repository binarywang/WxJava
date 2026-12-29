# 微信小店商品比价

[场景索引](../README.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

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

## 接入 Spring MVC

按业务系统实际版本导出[只读比价模板](../templates/store-product/StoreProductController.java)。如果还要刷新订单状态，可在 `store-product` 后追加 `store-order`，共用微信小店 Starter 和配置。

```shell
python3 scripts/ai-docs/wxjava.py template store-product --maven-sdk 4.8.7.B --dest /tmp/wxjava-store-product
```

1. 实现 [StoreProductService.Catalog](../templates/store-product/StoreProductService.java)。从已认证的 Principal 获取操作人。按操作人、店铺 AppID 和本地货品编号核对线上与草稿读取权限，返回含平台商品 ID 和 SKU ID 的不可变映射。每次换绑或权限变更都更新版本。
2. 调用 `GET /wechat/store/items/{localId}/price-difference`，只传本地货品编号。模板一次查询两个版本，按 `sku_id` 匹配 `sale_price`，返回前通过 `isCurrent` 复核授权与映射。禁止使用列表下标、`out_sku_id` 或 `market_price` 代替对应字段。
3. 200 的响应体为有符号整数分差。401 或 403 检查登录及权限。409 表示当前无法比较，核对本地映射、两版快照、SKU 唯一性与价格范围。502 检查上游请求。失败时不要展示历史差价或覆盖本地价格。此模板不改价、不上架、不发布草稿。

## 验收

先运行[模板测试](../templates/store-product/StoreProductTest.java)。同一 SKU 线上 105 分、草稿 99 分时应返回 -6，调换 SKU 列表顺序不影响结果。缺少任一快照、商品不匹配或目标 SKU 重复时返回 null。按[商品比价离线评测](../evaluation.md#微信小店商品比价)验证授权和查询行为。
