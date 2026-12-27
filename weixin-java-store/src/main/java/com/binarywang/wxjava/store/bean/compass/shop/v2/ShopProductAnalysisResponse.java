package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 小店商品分析数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopProductAnalysisResponse extends CompassShopPagedDimensionResponse<ShopProductAnalysisResponse.Row> {
  private static final long serialVersionUID = 1L;

  /** 商品分析的一行数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private CompassShopProductMetric metric;

    @JsonProperty("product_info")
    private CompassShopProductInfo productInfo;
  }
}
