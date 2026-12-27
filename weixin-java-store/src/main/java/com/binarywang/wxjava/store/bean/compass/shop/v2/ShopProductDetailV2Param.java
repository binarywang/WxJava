package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 罗盘商品详情的维度查询条件。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopProductDetailV2Param extends CompassShopDimensionsParam {
  private static final long serialVersionUID = 1L;

  /** 要查询的商品 ID。 */
  @JsonProperty("product_id")
  private String productId;
}
