package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 短视频的洞察榜单。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopVideoInsightResponse extends CompassShopDataResponse {
  private static final long serialVersionUID = 1L;

  private List<Entry> list;

  /** 单条洞察榜单数据。 */
  @Data
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("rank_no")
    private Integer rankNo;

    @JsonProperty("video_info")
    private MediaInfo videoInfo;

    private Metric metric;
  }

  /** 榜单中的媒体信息。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class MediaInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("feed_id")
    private String feedId;

    @JsonProperty("feed_title")
    private String feedTitle;

    @JsonProperty("cover_url")
    private String coverUrl;

    @JsonProperty("publish_time")
    private Long publishTime;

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
