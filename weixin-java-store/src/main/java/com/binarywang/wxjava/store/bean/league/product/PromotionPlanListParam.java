package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 商品推广计划分页查询参数。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class PromotionPlanListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商品 ID。 */
  @JsonProperty("product_id")
  private Long productId;
  /** 页面下标，从 1 开始。 */
  @JsonProperty("page_index")
  private Integer pageIndex;
  /** 每页数量，最多 20 条。 */
  @JsonProperty("page_size")
  private Integer pageSize;
  /** 可选计划类型，100 全部、200 圈选、300 指定。 */
  @JsonProperty("promotion_plan_type")
  private Integer promotionPlanType;
}
