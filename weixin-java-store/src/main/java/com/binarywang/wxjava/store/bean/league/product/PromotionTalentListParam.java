package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 商品推广带货者分页查询参数。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class PromotionTalentListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商品 ID。 */
  @JsonProperty("product_id")
  private Long productId;
  /** 页面下标，从 1 开始。 */
  @JsonProperty("page_index")
  private Integer pageIndex;
  /** 每页数量，最多 10 条。 */
  @JsonProperty("page_size")
  private Integer pageSize;
  /** 推广计划 ID。 */
  @JsonProperty("promotion_plan_id")
  private Long promotionPlanId;
  /** 可选的带货者 AppID。 */
  @JsonProperty("talent_appid")
  private String talentAppId;
}
