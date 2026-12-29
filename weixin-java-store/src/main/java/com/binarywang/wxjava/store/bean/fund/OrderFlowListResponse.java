package com.binarywang.wxjava.store.bean.fund;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 查询订单流水列表响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/funds/funds/api_listorderflow.html">查询订单流水列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OrderFlowListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 满足条件的总数量（仅供参考）
   */
  @JsonProperty("total_count")
  private Long totalCount;

  /**
   * 订单流水列表
   */
  @JsonProperty("data_list")
  private List<OrderFlowItem> dataList;

  /**
   * 分页上下文（返回空字符串时认为翻页结束）
   */
  @JsonProperty("page_ctx")
  private String pageCtx;

  /**
   * 订单流水项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class OrderFlowItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单id
     */
    @JsonProperty("order_id")
    private String orderId;

    /**
     * 订单状态
     */
    @JsonProperty("order_state")
    private Integer orderState;

    /**
     * 订单结算状态
     */
    @JsonProperty("order_settle_state")
    private Integer orderSettleState;

    /**
     * 订单创建时间，单位(s)
     */
    @JsonProperty("order_create_time")
    private Long orderCreateTime;

    /**
     * 订单支付时间，单位(s)
     */
    @JsonProperty("order_paid_time")
    private Long orderPaidTime;

    /**
     * 订单支付方式
     */
    @JsonProperty("order_pay_method")
    private Integer orderPayMethod;

    /**
     * 订单类型
     */
    @JsonProperty("order_type")
    private Integer orderType;

    /**
     * 商户实收金额，单位(分)
     */
    @JsonProperty("mch_received_amount")
    private Long mchReceivedAmount;

    /**
     * 支出金额，单位(分)
     */
    @JsonProperty("expense_amount")
    private Long expenseAmount;

    /**
     * (预计)结算金额，单位(分)
     */
    @JsonProperty("mch_settle_amount")
    private Long mchSettleAmount;

    /**
     * (预计)商家货款结算时间
     */
    @JsonProperty("mch_settle_time")
    private Long mchSettleTime;

    /**
     * 商品列表
     */
    @JsonProperty("product_list")
    private List<ProductItem> productList;

    /**
     * 商品总金额，单位(分)
     */
    @JsonProperty("product_total_amount")
    private Long productTotalAmount;

    /**
     * 运费金额，单位(分)
     */
    @JsonProperty("freight_amount")
    private Long freightAmount;

    /**
     * 改价金额，单位(分)
     */
    @JsonProperty("change_down_price")
    private Long changeDownPrice;

    /**
     * 商户优惠金额，单位(分)
     */
    @JsonProperty("mch_discount_amount")
    private Long mchDiscountAmount;

    /**
     * 积分抵扣金额，单位(分)
     */
    @JsonProperty("score_discount_amount")
    private Long scoreDiscountAmount;

    /**
     * 用户实付金额，单位(分)
     */
    @JsonProperty("buyer_paid_amount")
    private Long buyerPaidAmount;

    /**
     * 达人优惠金额，单位(分)
     */
    @JsonProperty("promoter_discount_amount")
    private Long promoterDiscountAmount;

    /**
     * 平台优惠金额，单位(分)
     */
    @JsonProperty("platform_discount_amount")
    private Long platformDiscountAmount;

    /**
     * 国家补贴金额，单位(分)
     */
    @JsonProperty("national_subsidy_discount_amount")
    private Long nationalSubsidyDiscountAmount;

    /**
     * 补交运费
     */
    @JsonProperty("freight_make_up_amount")
    private Long freightMakeUpAmount;

    /**
     * 跨店优惠金额，单位(分)
     */
    @JsonProperty("cross_shop_discount_amount")
    private Long crossShopDiscountAmount;

    /**
     * 用户退款金额，单位(分)
     */
    @JsonProperty("buyer_refund_amount")
    private Long buyerRefundAmount;

    /**
     * (预计)平台优惠退款金额，单位(分)
     */
    @JsonProperty("platform_discount_refund_amount")
    private Long platformDiscountRefundAmount;

    /**
     * 达人优惠退款金额，单位(分)
     */
    @JsonProperty("promoter_discount_refund_amount")
    private Long promoterDiscountRefundAmount;

    /**
     * 原技术服务费，单位(分)
     */
    @JsonProperty("original_platform_commission_amount")
    private Long originalPlatformCommissionAmount;

    /**
     * (预计)技术服务费，单位(分)
     */
    @JsonProperty("platform_commission_amount")
    private Long platformCommissionAmount;

    /**
     * 运费险补贴减免技术服务费，单位(分)
     */
    @JsonProperty("freight_insurance_subsidy_amount")
    private Long freightInsuranceSubsidyAmount;

    /**
     * (预计)机构服务费，单位(分)
     */
    @JsonProperty("supplier_commission_amount")
    private Long supplierCommissionAmount;

    /**
     * 机构服务费结算状态
     */
    @JsonProperty("supplier_commission_settle_state")
    private Integer supplierCommissionSettleState;

    /**
     * (预计)达人服务费，单位(分)
     */
    @JsonProperty("promoter_commission_amount")
    private Long promoterCommissionAmount;

    /**
     * 达人服务费结算状态
     */
    @JsonProperty("promoter_commission_settle_state")
    private Integer promoterCommissionSettleState;

    /**
     * (预计)运费险金额，单位(分)
     */
    @JsonProperty("freight_insurance_amount")
    private Long freightInsuranceAmount;

    /**
     * 运费险结算状态
     */
    @JsonProperty("freight_insurance_settle_state")
    private Integer freightInsuranceSettleState;

    /**
     * 运费险补缴他单金额，单位(分)
     */
    @JsonProperty("freight_insurance_make_up_amount")
    private Long freightInsuranceMakeUpAmount;

    /**
     * 运费险补缴他单订单id列表
     */
    @JsonProperty("freight_insurance_make_up_order_id_list")
    private List<String> freightInsuranceMakeUpOrderIdList;

    /**
     * (预计)技术服务费结算时间，单位(s)
     */
    @JsonProperty("platform_commission_settle_time")
    private Long platformCommissionSettleTime;

    /**
     * (预计)达人服务费结算时间，单位(s)
     */
    @JsonProperty("promoter_commission_settle_time")
    private Long promoterCommissionSettleTime;

    /**
     * (预计)机构服务费结算时间，单位(s)
     */
    @JsonProperty("supplier_commission_settle_time")
    private Long supplierCommissionSettleTime;

    /**
     * (预计)运费险结算时间
     */
    @JsonProperty("freight_insurance_settle_time")
    private Long freightInsuranceSettleTime;

    /**
     * (预计)运费险补缴他单结算时间
     */
    @JsonProperty("freight_insurance_make_up_settle_time")
    private Long freightInsuranceMakeUpSettleTime;

    /**
     * 预付运费退回金额
     */
    @JsonProperty("pre_freight_refund_amount")
    private Long preFreightRefundAmount;

    /**
     * 结算后支出
     */
    @JsonProperty("post_settlement_expense")
    private PostSettlementExpense postSettlementExpense;

    /**
     * 结算前退款
     */
    @JsonProperty("refund_before_settlement")
    private Long refundBeforeSettlement;

    /**
     * 其他支出
     */
    @JsonProperty("other_expense_amount")
    private Long otherExpenseAmount;

    /**
     * 平台服务费结算状态
     */
    @JsonProperty("platform_commission_settle_state")
    private Integer platformCommissionSettleState;

    /**
     * 运费险补缴他单结算状态
     */
    @JsonProperty("freight_insurance_make_up_settle_state")
    private Integer freightInsuranceMakeUpSettleState;

    /**
     * 同城配送门店id
     */
    @JsonProperty("intra_city_shop_id")
    private Long intraCityShopId;

    /**
     * 供货商平台结算信息
     */
    @JsonProperty("supplier_platform_commission")
    private SupplierPlatformCommission supplierPlatformCommission;

    /**
     * 首次商家货款结算时间，单位(s)
     */
    @JsonProperty("first_mch_settle_time")
    private Long firstMchSettleTime;

    /**
     * 平台优惠划转状态（官方返回示例字段）
     */
    @JsonProperty("platform_discount_transfer_state")
    private Integer platformDiscountTransferState;
  }

  /**
   * 商品项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ProductItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品id
     */
    @JsonProperty("product_id")
    private Long productId;

    /**
     * 商品规格列表
     */
    @JsonProperty("param_list")
    private List<ProductParamItem> paramList;

    /**
     * 商品销售价格，单位(分)
     */
    @JsonProperty("sale_price")
    private Long salePrice;

    /**
     * 商品数量
     */
    @JsonProperty("count")
    private Integer count;

    /**
     * 商品名称
     */
    @JsonProperty("product_name")
    private String productName;

    /**
     * 是否赠品
     */
    @JsonProperty("is_gift")
    private Boolean isGift;
  }

  /**
   * 商品规格项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ProductParamItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 规格名称
     */
    @JsonProperty("key")
    private String key;

    /**
     * 规格值
     */
    @JsonProperty("value")
    private String value;
  }

  /**
   * 结算后支出
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PostSettlementExpense implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 买家退款
     */
    @JsonProperty("buyer_refund_amount")
    private Long buyerRefundAmount;

    /**
     * 平台优惠退款金额
     */
    @JsonProperty("platform_discount_refund_amount")
    private Long platformDiscountRefundAmount;

    /**
     * 达人退款金额
     */
    @JsonProperty("promoter_refund_amount")
    private Long promoterRefundAmount;

    /**
     * 运费险保费
     */
    @JsonProperty("freight_insurance_make_up_amount")
    private Long freightInsuranceMakeUpAmount;

    /**
     * 运费险补缴本单结算状态
     */
    @JsonProperty("freight_insurance_make_up_settle_state")
    private Integer freightInsuranceMakeUpSettleState;

    /**
     * 运费险补缴本单的订单id
     */
    @JsonProperty("freight_insurance_make_up_order_id")
    private String freightInsuranceMakeUpOrderId;
  }

  /**
   * 供货商平台结算信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SupplierPlatformCommission implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * (预计)结算金额
     */
    @JsonProperty("settle_amount")
    private Long settleAmount;

    /**
     * (预计)结算时间，单位(s)
     */
    @JsonProperty("settle_time")
    private Long settleTime;

    /**
     * 结算状态
     */
    @JsonProperty("settle_state")
    private Integer settleState;
  }
}
