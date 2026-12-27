package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 小店与卡包推荐数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopProductCardRecommendResponse extends CompassShopPagedDimensionResponse<ShopProductCardRecommendResponse.Row> {
  private static final long serialVersionUID = 1L;

  /** 按维度统计的一行商品卡数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private CompassShopCardMetric metric;

    @JsonProperty("product_info")
    private CompassShopProductInfo productInfo;
  }
}
