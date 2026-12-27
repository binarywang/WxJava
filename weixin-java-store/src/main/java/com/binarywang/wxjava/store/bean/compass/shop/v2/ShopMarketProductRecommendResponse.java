package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 市场商品推荐榜单。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopMarketProductRecommendResponse extends CompassShopMarketRankResponse<ShopMarketProductRecommendResponse.Entry> {
  private static final long serialVersionUID = 1L;

  /** 单条商品推荐信息。 */
  @Data
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("rank_no")
    private Integer rankNo;

    @JsonProperty("product_info")
    private ProductInfo productInfo;

    private CompassShopMarketHeatMetric metric;
  }

  /** 推荐商品及其所属小店。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class ProductInfo extends CompassShopProductInfo {
    private static final long serialVersionUID = 1L;

    @JsonProperty("shop_name")
    private String shopName;
  }
}
