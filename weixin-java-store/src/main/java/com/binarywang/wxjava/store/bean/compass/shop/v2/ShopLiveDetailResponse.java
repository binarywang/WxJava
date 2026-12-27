package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 直播明细数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopLiveDetailResponse extends CompassShopDimensionResponse<ShopLiveDetailResponse.Row> {
  private static final long serialVersionUID = 1L;

  /** 按维度统计的一行媒体数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private Metric metric;

    @JsonProperty("live_info")
    private MediaInfo liveInfo;
  }

  /** 媒体数据的指标，保留微信返回的数值字符串。 */
  @Data
  public static class Metric implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("watch_pv")
    private String watchPv;

    @JsonProperty("watch_uv")
    private String watchUv;

    @JsonProperty("max_online_uv")
    private String maxOnlineUv;

    @JsonProperty("avg_watch_seconds")
    private String avgWatchSeconds;

    @JsonProperty("pay_gmv")
    private String payGmv;

    @JsonProperty("pay_order_cnt")
    private String payOrderCnt;

    @JsonProperty("pay_uv")
    private String payUv;

    @JsonProperty("gmv_per_thousand_watch")
    private String gmvPerThousandWatch;

    @JsonProperty("refund_gmv")
    private String refundGmv;
  }

  /** 直播间或短视频的基本信息。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class MediaInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("live_title")
    private String liveTitle;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("end_time")
    private Long endTime;

    @JsonProperty("cover_url")
    private String coverUrl;

    @JsonProperty("live_id")
    private String liveId;

    @JsonProperty("head_url")
    private String headUrl;

    @JsonProperty("finder_username")
    private String finderUsername;

    private String nickname;

    @JsonProperty("live_status")
    private Integer liveStatus;
  }
}
