package com.binarywang.wxjava.store.bean.supplier;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 搜索供货单请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/supply/api_supplyorder_search.html">搜索供货单</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class SupplyOrderSearchRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 搜索条件（至少设置一个字段，必填）
   */
  @JsonProperty("search_condition")
  private SearchCondition searchCondition;

  /**
   * 分页参数（必填）
   */
  @JsonProperty("page_info")
  private SupplyOrderListRequest.PageInfo pageInfo;

  /**
   * 供货单搜索条件
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SearchCondition implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单号（可通过订单号反查供货单）
     */
    @JsonProperty("order_id")
    private Long orderId;

    /**
     * 供货商 appid
     */
    @JsonProperty("supplier_appid")
    private String supplierAppid;

    /**
     * 供货单状态
     */
    @JsonProperty("status")
    private Integer status;

    /**
     * 供货单创建时间范围
     */
    @JsonProperty("create_time_range")
    private SupplyOrderListRequest.TimeRange createTimeRange;

    /**
     * 运单号
     */
    @JsonProperty("waybill_id")
    private String waybillId;

    /**
     * 订单下单时间范围
     */
    @JsonProperty("order_create_time_range")
    private SupplyOrderListRequest.TimeRange orderCreateTimeRange;

    /**
     * 货品编码
     */
    @JsonProperty("product_code")
    private String productCode;

    /**
     * 货品名称
     */
    @JsonProperty("spu_name")
    private String spuName;

    /**
     * 收件人手机号后四位（官方示例字段）
     */
    @JsonProperty("tel_last4")
    private String telLast4;

    /**
     * 收件人姓名（官方示例字段）
     */
    @JsonProperty("user_name")
    private String userName;

    /**
     * 供货商名称
     */
    @JsonProperty("supplier_appname")
    private String supplierAppname;

    /**
     * 商家备注
     */
    @JsonProperty("merchant_notes")
    private String merchantNotes;

    /**
     * 供货单更新时间范围
     */
    @JsonProperty("update_time_range")
    private SupplyOrderListRequest.TimeRange updateTimeRange;
  }
}
