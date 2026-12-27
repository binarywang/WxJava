package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 商品卡搜索数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopProductCardSearchResponse extends CompassShopPagedDimensionResponse<ShopProductCardSearchResponse.Row> {
  private static final long serialVersionUID = 1L;

  /** 按维度统计的一行商品卡数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private CompassShopCardMetric metric;

    @JsonProperty("product_info")
    private CompassShopProductInfo productInfo;

    @JsonProperty("search_word_info")
    private SearchWordInfo searchWordInfo;
  }

  /** 搜索词和排名。 */
  @Data
  public static class SearchWordInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String query;

    @JsonProperty("rank_index")
    private Integer rankIndex;
  }
}
