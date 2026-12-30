package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 获取联盟推广计划详情响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_getitem.html">获取联盟推广计划详情</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class LeagueItemGetResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 推广计划信息
   */
  @JsonProperty("item")
  private LeagueItem item;

  /**
   * 推广计划信息明细
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class LeagueItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 ID
     */
    @JsonProperty("product_id")
    private Long productId;

    /**
     * 商品推广类别（1-普通推广商品，2-定向推广商品，3-专属推广商品）
     */
    @JsonProperty("type")
    private Integer type;

    /**
     * 商品推广状态（1-已上架推广，2-已下架推广，4-已删除，5-未达到准入标准，7-商品下架终止推广，8-计划过期终止推广，9-商品被封禁下架终止推广，10-待生效）
     */
    @JsonProperty("status")
    private Integer status;

    /**
     * 推广佣金比例 [0, 90]%
     */
    @JsonProperty("ratio")
    private Integer ratio;

    /**
     * 推广信息
     */
    @JsonProperty("exclusive_info")
    private ExclusiveInfo exclusiveInfo;

    /**
     * 扩展信息
     */
    @JsonProperty("ext_info")
    private ExtInfo extInfo;
  }

  /**
   * 推广信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ExclusiveInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 推广计划 ID
     */
    @JsonProperty("promotion_plan_id")
    private Long promotionPlanId;

    /**
     * 开始时间戳（秒）
     */
    @JsonProperty("begin_time")
    private Long beginTime;

    /**
     * 结束时间戳（秒）
     */
    @JsonProperty("end_time")
    private Long endTime;

    /**
     * 是否永久推广
     */
    @JsonProperty("is_forerver")
    private Boolean isForerver;

    /**
     * 推广带货者数量
     */
    @JsonProperty("talent_num")
    private Long talentNum;

    /**
     * 历史示例兼容字段：推广信息 ID
     */
    @JsonProperty("info_id")
    private String infoId;

    /**
     * 历史示例兼容字段：视频号 ID 列表
     */
    @JsonProperty("finder_ids")
    private List<String> finderIds;

    /**
     * 历史示例兼容字段：视频号数量
     */
    @JsonProperty("finder_num")
    private Long finderNum;

    /**
     * 历史示例兼容字段：视频号推广时间明细
     */
    @JsonProperty("finder_info_list")
    private List<FinderInfo> finderInfoList;
  }

  /**
   * 历史示例兼容：视频号推广时间信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class FinderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("finder_id")
    private String finderId;

    @JsonProperty("begin_time")
    private Long beginTime;

    @JsonProperty("end_time")
    private Long endTime;
  }

  /**
   * 扩展信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ExtInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 是否被官方封禁
     */
    @JsonProperty("is_banned")
    private Boolean isBanned;

    /**
     * 历史示例兼容字段：是否禁售
     */
    @JsonProperty("is_sale_forbidden")
    private Boolean isSaleForbidden;
  }
}
