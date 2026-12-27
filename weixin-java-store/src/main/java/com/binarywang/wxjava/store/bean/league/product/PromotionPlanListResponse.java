package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 商品推广计划分页结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PromotionPlanListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 总数。 */
  @JsonProperty("total_num")
  private Long totalNum;
  /** 是否还有下一页。 */
  @JsonProperty("continue_flag")
  private Boolean continueFlag;
  private List<PromotionPlan> list;

  /** 单个推广计划。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class PromotionPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("promotion_plan_id")
    private Long promotionPlanId;
    @JsonProperty("promotion_plan_type")
    private Integer promotionPlanType;
  }
}
