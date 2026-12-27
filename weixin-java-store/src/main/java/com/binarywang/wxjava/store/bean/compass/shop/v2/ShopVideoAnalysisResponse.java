package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 短视频分析数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopVideoAnalysisResponse extends CompassShopDimensionResponse<ShopVideoAnalysisResponse.Row> {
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

    @JsonProperty("feed_cnt")
    private String feedCnt;

    @JsonProperty("feed_publish_cnt")
    private String feedPublishCnt;

    @JsonProperty("feed_play_cnt")
    private String feedPlayCnt;

    @JsonProperty("feed_like_cnt")
    private String feedLikeCnt;

    @JsonProperty("feed_follow_cnt")
    private String feedFollowCnt;

    @JsonProperty("feed_comment_cnt")
    private String feedCommentCnt;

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

    @JsonProperty("refund_rate")
    private String refundRate;
  }
}
