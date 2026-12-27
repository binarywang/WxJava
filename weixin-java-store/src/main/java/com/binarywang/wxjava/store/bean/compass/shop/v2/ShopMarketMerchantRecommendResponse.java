package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 市场商家推荐榜单。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopMarketMerchantRecommendResponse extends CompassShopMarketRankResponse<ShopMarketMerchantRecommendResponse.Entry> {
  private static final long serialVersionUID = 1L;

  /** 单条商家推荐信息。 */
  @Data
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("rank_no")
    private Integer rankNo;

    @JsonProperty("shop_info")
    private ShopInfo shopInfo;

    private CompassShopMarketHeatMetric metric;
  }

  /** 推荐小店基本信息。 */
  @Data
  public static class ShopInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("shop_id")
    private String shopId;

    @JsonProperty("shop_name")
    private String shopName;

    @JsonProperty("head_img_url")
    private String headImgUrl;
  }
}
