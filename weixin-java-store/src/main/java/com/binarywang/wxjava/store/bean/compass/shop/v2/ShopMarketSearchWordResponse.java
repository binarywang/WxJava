package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 市场搜索词榜单。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopMarketSearchWordResponse extends CompassShopMarketRankResponse<ShopMarketSearchWordResponse.Entry> {
  private static final long serialVersionUID = 1L;

  /** 单条搜索词榜单数据。 */
  @Data
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("rank_no")
    private Integer rankNo;

    private Metric metric;
  }

  /** 搜索词与其曝光和点击区间。 */
  @Data
  public static class Metric implements Serializable {
    private static final long serialVersionUID = 1L;

    private String query;

    @JsonProperty("expose_uv_index")
    private String exposeUvIndex;

    @JsonProperty("expose_uv_growth_rate_index")
    private String exposeUvGrowthRateIndex;

    @JsonProperty("click_rate_bucket")
    private String clickRateBucket;
  }
}
