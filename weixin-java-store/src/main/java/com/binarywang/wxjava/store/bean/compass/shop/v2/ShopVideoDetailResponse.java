package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 短视频明细数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopVideoDetailResponse extends CompassShopDimensionResponse<ShopVideoDetailResponse.Row> {
  private static final long serialVersionUID = 1L;

  /** 按维度统计的一行媒体数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private Metric metric;

    @JsonProperty("video_info")
    private MediaInfo videoInfo;
  }

  /** 媒体数据的指标，保留微信返回的数值字符串。 */
  @Data
  public static class Metric implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("feed_play_cnt")
    private String feedPlayCnt;

    @JsonProperty("feed_like_cnt")
    private String feedLikeCnt;

    @JsonProperty("product_expose_cnt")
    private String productExposeCnt;

    @JsonProperty("product_click_cnt")
    private String productClickCnt;

    @JsonProperty("expose_click_rate")
    private String exposeClickRate;

    @JsonProperty("click_pay_rate")
    private String clickPayRate;

    @JsonProperty("pay_gmv")
    private String payGmv;

    @JsonProperty("pay_order_cnt")
    private String payOrderCnt;

    @JsonProperty("pay_uv")
    private String payUv;

    private String gpm;
  }

  /** 直播间或短视频的基本信息。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class MediaInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("video_title")
    private String videoTitle;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("end_time")
    private Long endTime;

    @JsonProperty("cover_url")
    private String coverUrl;

    @JsonProperty("video_id")
    private String videoId;

    @JsonProperty("head_url")
    private String headUrl;

    @JsonProperty("finder_username")
    private String finderUsername;

    private String nickname;

    @JsonProperty("video_status")
    private Integer videoStatus;
  }
}
