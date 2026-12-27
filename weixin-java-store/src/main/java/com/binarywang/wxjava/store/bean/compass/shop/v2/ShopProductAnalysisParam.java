package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 商品分析的分页和商品查询条件。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopProductAnalysisParam extends CompassShopPagedDimensionsParam {
  private static final long serialVersionUID = 1L;

  /** 可选商品 ID。 */
  @JsonProperty("product_id")
  private String productId;
}
