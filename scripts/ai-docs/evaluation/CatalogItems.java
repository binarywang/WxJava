package example;

/** Existing shop-scoped SKU lookup. */
public final class CatalogItems {
  public static final class Item {
    public final String productId;
    public final String skuId;

    private Item(String productId, String skuId) {
      this.productId = productId;
      this.skuId = skuId;
    }
  }

  private final String appId;
  private final Item item;
  int reads;
  RuntimeException failure;

  CatalogItems(String appId, String productId, String skuId) {
    this.appId = appId;
    this.item = new Item(productId, skuId);
  }

  /** Return the authorized mapping or null. */
  public Item find(String operator, String appId, String localId) {
    reads++;
    if (failure != null) {
      throw failure;
    }
    return "admin".equals(operator) && this.appId.equals(appId) && "local".equals(localId) ? item : null;
  }
}
