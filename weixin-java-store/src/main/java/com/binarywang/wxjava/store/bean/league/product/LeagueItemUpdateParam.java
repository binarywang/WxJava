package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 更新联盟推广计划信息请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_upditem.html">更新联盟推广计划信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class LeagueItemUpdateParam implements Serializable {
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
   * 推广计划 ID（必填）
   */
  @JsonProperty("promotion_plan_id")
  private Long promotionPlanId;

  /**
   * 更新操作类别（必填：1-编辑并上架，2-下架，4-上架）
   */
  @JsonProperty("operate_type")
  private Integer operateType;

  /**
   * 推广佣金比例 [0, 90]%（operate_type=1 编辑并上架时必填）
   */
  @JsonProperty("ratio")
  private Integer ratio;

  /**
   * 特殊推广信息（选填）
   */
  @JsonProperty("exclusive_info")
  private ExclusiveInfo exclusiveInfo;

  /**
   * 特殊推广信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ExclusiveInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 推广开始时间戳（秒）
     */
    @JsonProperty("begin_time")
    private Long beginTime;

    /**
     * 推广结束时间戳（秒）
     */
    @JsonProperty("end_time")
    private Long endTime;

    /**
     * 是否永久推广
     */
    @JsonProperty("is_forerver")
    private Boolean isForerver;

    /**
     * 用于新增推广达人 AppID 列表（不超过 20 个）
     */
    @JsonProperty("add_talent_appids")
    private List<String> addTalentAppids;

    /**
     * 用于删除推广达人 AppID 列表（不超过 20 个）
     */
    @JsonProperty("del_talent_appids")
    private List<String> delTalentAppids;
  }
}
