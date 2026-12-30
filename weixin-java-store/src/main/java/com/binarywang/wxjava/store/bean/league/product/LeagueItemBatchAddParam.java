package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 批量新增联盟商品请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_batchadditem.html">批量新增联盟商品</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class LeagueItemBatchAddParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商品推广类别（必填：100-全部带货者计划，300-指定带货者计划）
   */
  @JsonProperty("type")
  private Integer type;

  /**
   * 商品列表（必填，最多 20 个且 productId 不可重复）
   */
  @JsonProperty("list")
  private List<ItemInfo> list;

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
   * 是否永久推广（官方字段拼写为 is_forerver）
   */
  @JsonProperty("is_forerver")
  private Boolean isForerver;

  /**
   * 带货者 appid 列表
   */
  @JsonProperty("talent_appids")
  private List<String> talentAppids;

  /**
   * 联盟商品参数项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 id（必填）
     */
    @JsonProperty("product_id")
    private Long productId;

    /**
     * 推广佣金百分比 [0, 90]（必填）
     */
    @JsonProperty("ratio")
    private Integer ratio;
  }
}
