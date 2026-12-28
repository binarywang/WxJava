package example;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.product.SkuInfo;
import com.binarywang.wxjava.store.bean.product.SpuGetResponse;
import com.binarywang.wxjava.store.bean.product.SpuInfo;
import me.chanjar.weixin.common.error.WxErrorException;

public final class ShopProductAdapter {
  public static Integer difference(WxStoreService wx, CatalogItems items, String operator, String localId)
      throws WxErrorException {
    String appId = wx.getConfig().getAppid();
    if (blank(appId) || blank(operator) || blank(localId)) {
      return null;
    }
    CatalogItems.Item item = items.find(operator, appId, localId);
    if (item == null || item.productId == null || !item.productId.matches("[1-9][0-9]*") || blank(item.skuId)) {
      return null;
    }
    SpuGetResponse response = wx.getProductService().getProduct(item.productId, 3);
    if (response == null || !response.isSuccess()) {
      return null;
    }
    Integer online = price(response.getProduct(), item);
    Integer draft = price(response.getEditProduct(), item);
    if (online == null || draft == null) {
      return null;
    }
    return draft - online;
  }

  private static Integer price(SpuInfo product, CatalogItems.Item item) {
    if (product == null || !item.productId.equals(product.getProductId()) || product.getSkus() == null) {
      return null;
    }
    Integer result = null;
    for (SkuInfo sku : product.getSkus()) {
      if (sku == null || !item.skuId.equals(sku.getSkuId())) {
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

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
