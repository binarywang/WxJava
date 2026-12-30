package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取联盟推广计划详情请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_getitem.html">获取联盟推广计划详情</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class LeagueItemGetParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 获取商品推广类别（必填：100-全部带货者计划，300-指定带货者计划）
   */
  @JsonProperty("type")
  private Integer type;

  /**
   * 商品 ID（必填）
   */
  @JsonProperty("product_id")
  private Long productId;

  /**
   * 推广计划 ID（选填）
   */
  @JsonProperty("promotion_plan_id")
  private Long promotionPlanId;
}
