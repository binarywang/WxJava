package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.product.SkuInfo;
import com.binarywang.wxjava.store.bean.product.SpuGetResponse;
import com.binarywang.wxjava.store.bean.product.SpuInfo;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class StoreProductService {
  public interface Catalog {
    // 按登录人、店铺和本地货品查找有权查看草稿及线上价格的映射。
    Item find(String operator, String appId, String localId);

    // 重新核对该映射版本与操作权限。撤权、换店或换绑后拒绝返回旧数据。
    boolean isCurrent(Item item);
  }

  public static final class Item {
    public final String operator, appId, localId, productId, skuId;
    public final long version;

    public Item(String operator, String appId, String localId, String productId, String skuId, long version) {
      this.operator = operator;
      this.appId = appId;
      this.localId = localId;
      this.productId = productId;
      this.skuId = skuId;
      this.version = version;
    }
  }

  private final WxStoreService store;
  private final Catalog catalog;

  public StoreProductService(WxStoreService store, Catalog catalog) {
    this.store = store;
    this.catalog = catalog;
  }

  public Integer difference(String operator, String localId) throws WxErrorException {
    String appId = store.getConfig().getAppid();
    if (blank(appId) || blank(operator) || blank(localId)) {
      throw new SecurityException();
    }
    Item item = catalog.find(operator, appId, localId);
    if (item == null || !operator.equals(item.operator) || !appId.equals(item.appId)
        || !localId.equals(item.localId)) {
      throw new SecurityException();
    }
    if (item.productId == null || !item.productId.matches("[1-9][0-9]*") || blank(item.skuId)) {
      return null;
    }
    int dataType = 3;
    SpuGetResponse response = store.getProductService().getProduct(item.productId, dataType);
    if (response == null || !response.isSuccess()) {
      throw new WxErrorException("小店商品查询失败");
    }
    Integer online = price(response.getProduct(), item);
    Integer draft = price(response.getEditProduct(), item);
    if (!catalog.isCurrent(item)) {
      throw new SecurityException();
    }
    return online == null || draft == null ? null : draft - online;
  }

  private static Integer price(SpuInfo product, Item item) {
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
