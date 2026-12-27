package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.ToString;

/** 设置潮玩订单盲盒款式。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class BlindBoxItemSetParam implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("order_id")
  private String orderId;
  /** 订单内回传款式的商品项。 */
  @JsonProperty("item_list")
  private List<Item> itemList;

  /** 单件盲盒商品及其款式。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private String productId;
    @JsonProperty("sku_id")
    private String skuId;
    /** 单件商品的固定编号。 */
    @JsonProperty("item_unique_id")
    private String itemUniqueId;
    @JsonProperty("blind_box_item_id")
    private String blindBoxItemId;
  }
}
