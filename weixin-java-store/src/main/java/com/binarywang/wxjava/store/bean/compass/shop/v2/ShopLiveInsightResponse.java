package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 直播的洞察榜单。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopLiveInsightResponse extends CompassShopDataResponse {
  private static final long serialVersionUID = 1L;

  private List<Entry> list;

  /** 单条洞察榜单数据。 */
  @Data
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("rank_no")
    private Integer rankNo;

    @JsonProperty("live_info")
    private MediaInfo liveInfo;

    private Metric metric;
  }

  /** 榜单中的媒体信息。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class MediaInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("object_id")
    private String objectId;

    @JsonProperty("live_title")
    private String liveTitle;

    @JsonProperty("cover_url")
    private String coverUrl;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("finder_username")
    private String finderUsername;

    private String nickname;
  }

  /** 榜单热度区间。 */
  @Data
  public static class Metric implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("watch_heat_index")
    private String watchHeatIndex;

    @JsonProperty("pay_heat_index")
    private String payHeatIndex;
  }
}
