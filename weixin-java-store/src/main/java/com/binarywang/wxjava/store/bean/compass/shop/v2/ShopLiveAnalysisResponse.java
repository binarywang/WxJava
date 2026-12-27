package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 直播分析数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopLiveAnalysisResponse extends CompassShopDimensionResponse<ShopLiveAnalysisResponse.Row> {
  private static final long serialVersionUID = 1L;

  /** 按维度统计的一行媒体数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private Metric metric;

    @JsonProperty("account_info")
    private CompassShopAccountInfo accountInfo;
  }

  /** 媒体数据的指标，保留微信返回的数值字符串。 */
  @Data
  public static class Metric implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("live_cnt")
    private String liveCnt;

    @JsonProperty("live_duration")
    private String liveDuration;

    @JsonProperty("watch_pv")
    private String watchPv;

    @JsonProperty("watch_uv")
    private String watchUv;

    @JsonProperty("watch_uv_per_live")
    private String watchUvPerLive;

    @JsonProperty("max_online_uv")
    private String maxOnlineUv;

    @JsonProperty("average_online_uv")
    private String averageOnlineUv;

    @JsonProperty("new_follow_uv")
    private String newFollowUv;

    @JsonProperty("pay_gmv")
    private String payGmv;

    @JsonProperty("pay_gmv_per_live")
    private String payGmvPerLive;

    @JsonProperty("pay_order_cnt")
    private String payOrderCnt;

    @JsonProperty("pay_uv")
    private String payUv;

    @JsonProperty("pay_gmv_per_uv")
    private String payGmvPerUv;

    @JsonProperty("refund_gmv")
    private String refundGmv;

    @JsonProperty("refund_ratio")
    private String refundRatio;
  }
}
