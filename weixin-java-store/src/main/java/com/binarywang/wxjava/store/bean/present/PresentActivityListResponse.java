package com.binarywang.wxjava.store.bean.present;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 礼物活动列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PresentActivityListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  private List<ActivitySummary> list;
  @JsonProperty("total_num")
  private Long totalNum;

  /** 单条礼物活动摘要。 */
  @Data
  public static class ActivitySummary implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("shop_appid")
    private String shopAppId;
    @JsonProperty("shop_nickname")
    private String shopNickname;
    @JsonProperty("activity_id")
    private String activityId;
    private Integer status;
    private Integer type;
  }
}
