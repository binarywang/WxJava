package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 平台收付通 - 发起异常退款应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4015181616">发起异常退款</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class AbnormalRefundResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 微信支付退款订单号
   */
  @SerializedName("refund_id")
  private String refundId;

  /**
   * 商户退款单号
   */
  @SerializedName("out_refund_no")
  private String outRefundNo;

  /**
   * 微信支付交易订单号
   */
  @SerializedName("transaction_id")
  private String transactionId;

  /**
   * 商户原交易订单号
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /**
   * 退款渠道
   * <p>
   * ORIGINAL、BALANCE、OTHER_BALANCE、OTHER_BANKCARD
   * </p>
   */
  @SerializedName("channel")
  private String channel;

  /**
   * 退款入账账户
   */
  @SerializedName("user_received_account")
  private String userReceivedAccount;

  /**
   * 退款成功时间（RFC3339 格式）
   */
  @SerializedName("success_time")
  private String successTime;

  /**
   * 退款创建时间（RFC3339 格式）
   */
  @SerializedName("create_time")
  private String createTime;

  /**
   * 退款状态（SUCCESS、CLOSED、PROCESSING、ABNORMAL）
   */
  @SerializedName("status")
  private String status;

  /**
   * 退款金额信息
   */
  @SerializedName("amount")
  private Amount amount;

  /**
   * 营销详情
   */
  @SerializedName("promotion_detail")
  private List<PromotionDetail> promotionDetail;

  /**
   * 退款出资商户（REFUND_SOURCE_PARTNER_ADVANCE / REFUND_SOURCE_SUB_MERCHANT）
   */
  @SerializedName("refund_account")
  private String refundAccount;

  /**
   * 资金账户（UNSETTLED、AVAILABLE、UNAVAILABLE、OPERATION、BASIC、ECNY_BASIC）
   */
  @SerializedName("funds_account")
  private String fundsAccount;

  /**
   * 退款金额信息
   */
  @Data
  @NoArgsConstructor
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 退款金额，单位为分
     */
    @SerializedName("refund")
    private Long refund;

    /**
     * 退款出资账户及金额
     */
    @SerializedName("from")
    private List<From> from;

    /**
     * 用户退款金额，单位为分
     */
    @SerializedName("payer_refund")
    private Long payerRefund;

    /**
     * 优惠退款金额，单位为分
     */
    @SerializedName("discount_refund")
    private Long discountRefund;

    /**
     * 货币类型（CNY）
     */
    @SerializedName("currency")
    private String currency;

    /**
     * 电商平台垫付金额，单位为分
     */
    @SerializedName("advance")
    private Long advance;
  }

  /**
   * 退款出资账户及金额
   */
  @Data
  @NoArgsConstructor
  public static class From implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 出资账户类型（AVAILABLE / UNAVAILABLE）
     */
    @SerializedName("account")
    private String account;

    /**
     * 出资金额，单位为分
     */
    @SerializedName("amount")
    private Long amount;
  }

  /**
   * 营销详情
   */
  @Data
  @NoArgsConstructor
  public static class PromotionDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 券或者立减优惠ID
     */
    @SerializedName("promotion_id")
    private String promotionId;

    /**
     * 优惠范围（GLOBAL / SINGLE）
     */
    @SerializedName("scope")
    private String scope;

    /**
     * 优惠类型（COUPON / DISCOUNT）
     */
    @SerializedName("type")
    private String type;

    /**
     * 优惠券面额，单位为分
     */
    @SerializedName("amount")
    private Long amount;

    /**
     * 优惠退款金额，单位为分
     */
    @SerializedName("refund_amount")
    private Long refundAmount;
  }
}
