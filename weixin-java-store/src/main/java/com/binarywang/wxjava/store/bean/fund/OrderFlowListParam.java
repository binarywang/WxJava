package com.binarywang.wxjava.store.bean.fund;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 查询订单流水列表请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/funds/funds/api_listorderflow.html">查询订单流水列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class OrderFlowListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 订单结算状态（必填：0-无查询全部，1-待结算，2-无需结算，60-结算完成，100-部分结算）
   */
  @JsonProperty("order_settle_state")
  private Integer orderSettleState;

  /**
   * 订单状态（0-全部，20-待发货，30-待收货，100-订单完成）
   */
  @JsonProperty("order_state")
  private Integer orderState;

  /**
   * 订单支付方式（0-全部，1-普通支付，2-先用后付）
   */
  @JsonProperty("order_pay_method")
  private Integer orderPayMethod;

  /**
   * 指定订单id查询
   */
  @JsonProperty("order_id")
  private String orderId;

  /**
   * 分页信息
   */
  @JsonProperty("pagination_info")
  private PaginationInfo paginationInfo;

  /**
   * 订单创建时间范围
   */
  @JsonProperty("order_create_time_range")
  private TimeRange orderCreateTimeRange;

  /**
   * 分页信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PaginationInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 页大小，最大值100
     */
    @JsonProperty("limit")
    private Integer limit;

    /**
     * 偏移量
     */
    @JsonProperty("offset")
    private Integer offset;

    /**
     * 是否使用分页上下文（为true时offset不生效）
     */
    @JsonProperty("use_page_ctx")
    private Boolean usePageCtx;

    /**
     * 分页上下文
     */
    @JsonProperty("page_ctx")
    private String pageCtx;
  }

  /**
   * 订单创建时间范围
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TimeRange implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 起始时间，闭区间（秒级时间戳）
     */
    @JsonProperty("begin")
    private Long begin;

    /**
     * 结束时间，开区间（秒级时间戳）
     */
    @JsonProperty("end")
    private Long end;
  }
}
