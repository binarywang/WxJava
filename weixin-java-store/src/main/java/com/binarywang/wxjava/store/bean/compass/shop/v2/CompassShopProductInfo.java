package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 罗盘商品基本信息。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class CompassShopProductInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_id")
  private String productId;

  @JsonProperty("product_name")
  private String productName;

  @JsonProperty("img_url")
  private String imgUrl;

  @JsonProperty("selling_price")
  private String sellingPrice;
}
