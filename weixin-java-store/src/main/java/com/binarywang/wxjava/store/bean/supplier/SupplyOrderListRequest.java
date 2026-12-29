package com.binarywang.wxjava.store.bean.supplier;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取供货单列表请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/supply/api_supplyorder_list.html">获取供货单列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class SupplyOrderListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 供货单创建时间范围（与 updateTimeRange 至少填一个）
   */
  @JsonProperty("create_time_range")
  private TimeRange createTimeRange;

  /**
   * 供货单状态（100-待发货，199-部分发货，200-已发货，300-已取消，400-已完成）
   */
  @JsonProperty("status")
  private Integer status;

  /**
   * 供货商 appid
   */
  @JsonProperty("supplier_appid")
  private String supplierAppid;

  /**
   * 分页参数
   */
  @JsonProperty("page_info")
  private PageInfo pageInfo;

  /**
   * 订单号（可通过订单号反查供货单）
   */
  @JsonProperty("order_id")
  private String orderId;

  /**
   * 供货单更新时间范围
   */
  @JsonProperty("update_time_range")
  private TimeRange updateTimeRange;

  /**
   * 时间范围（秒级时间戳，起始与结束间隔不超过7天）
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TimeRange implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 开始时间（秒级时间戳，必填）
     */
    @JsonProperty("start_time")
    private Long startTime;

    /**
     * 结束时间（秒级时间戳，必填）
     */
    @JsonProperty("end_time")
    private Long endTime;
  }

  /**
   * 分页参数
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PageInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 游标，从 0 开始
     */
    @JsonProperty("offset")
    private Integer offset;

    /**
     * 分页大小（必填）
     */
    @JsonProperty("limit")
    private Integer limit;

    /**
     * 分页标识（首页传空，后续使用返回的 next_key）
     */
    @JsonProperty("next_key")
    private String nextKey;
  }
}
