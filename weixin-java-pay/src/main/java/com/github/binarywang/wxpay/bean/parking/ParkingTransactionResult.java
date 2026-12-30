package com.github.binarywang.wxpay.bean.parking;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 微信支付分停车服务 - 扣费受理及订单查询/支付结果通知应答对象.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534352">扣费受理</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534308">查询订单</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012284313">服务商订单支付结果通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"bankType", "payer", "parkingInfo"})
@NoArgsConstructor
public class ParkingTransactionResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众账号ID
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 子商户公众账号ID（服务商模式）
   */
  @SerializedName("sub_appid")
  private String subAppid;

  /**
   * 商户号
   */
  @SerializedName("sp_mchid")
  private String spMchid;

  /**
   * 子商户号（服务商模式）
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 服务描述
   */
  @SerializedName("description")
  private String description;

  /**
   * 订单创建时间（RFC3339 格式）
   */
  @SerializedName("create_time")
  private String createTime;

  /**
   * 商户订单号
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /**
   * 微信支付订单号
   */
  @SerializedName("transaction_id")
  private String transactionId;

  /**
   * 交易状态
   * <p>
   * SUCCESS：支付成功；ACCEPTED/ACCEPT：已接收，等待扣款；PAY_FAIL：支付失败；REFUND：转入退款。
   * </p>
   */
  @SerializedName("trade_state")
  private String tradeState;

  /**
   * 交易状态描述
   */
  @SerializedName("trade_state_description")
  private String tradeStateDescription;

  /**
   * 支付完成时间（RFC3339 格式）
   */
  @SerializedName("success_time")
  private String successTime;

  /**
   * 付款银行（BPA 表示微信垫付）
   */
  @SerializedName("bank_type")
  private String bankType;

  /**
   * 用户是否已还款（Y：已还款；N：未还款）
   */
  @SerializedName("user_repaid")
  private String userRepaid;

  /**
   * 附加数据
   */
  @SerializedName("attach")
  private String attach;

  /**
   * 交易场景值（PARKING）
   */
  @SerializedName("trade_scene")
  private String tradeScene;

  /**
   * 停车场景信息
   */
  @SerializedName("parking_info")
  private ParkingTransactionRequest.ParkingInfo parkingInfo;

  /**
   * 支付者信息
   */
  @SerializedName("payer")
  private Payer payer;

  /**
   * 订单金额信息
   */
  @SerializedName("amount")
  private OrderAmount amount;

  /**
   * 优惠功能信息
   */
  @SerializedName("promotion_detail")
  private List<PromotionDetail> promotionDetail;

  /**
   * 支付者信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"openid", "subOpenid"})
  @NoArgsConstructor
  public static class Payer implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户在 AppID 下的唯一标识
     */
    @SerializedName("openid")
    private String openid;

    /**
     * 用户在子商户 AppID 下的唯一标识（服务商模式）
     */
    @SerializedName("sub_openid")
    private String subOpenid;
  }

  /**
   * 订单金额信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class OrderAmount implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单总金额，单位为分
     */
    @SerializedName("total")
    private Long total;

    /**
     * 货币类型（CNY）
     */
    @SerializedName("currency")
    private String currency;

    /**
     * 用户实际支付金额，单位为分
     */
    @SerializedName("payer_total")
    private Long payerTotal;

    /**
     * 订单折扣，单位为分
     */
    @SerializedName("discount_total")
    private Long discountTotal;
  }

  /**
   * 优惠功能信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class PromotionDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 券或者立减优惠ID
     */
    @SerializedName("coupon_id")
    private String couponId;

    /**
     * 券ID（部分回调示例中使用的别名）
     */
    @SerializedName("promotion_id")
    private String promotionId;

    /**
     * 优惠名称
     */
    @SerializedName("name")
    private String name;

    /**
     * 优惠范围（GLOBAL/SINGLE）
     */
    @SerializedName("scope")
    private String scope;

    /**
     * 优惠类型（CASH/NOCASH）
     */
    @SerializedName("type")
    private String type;

    /**
     * 活动ID（查询订单接口返回）
     */
    @SerializedName("stock_id")
    private String stockId;

    /**
     * 活动ID（支付结果通知返回）
     */
    @SerializedName("activity_id")
    private String activityId;

    /**
     * 优惠券面额，单位为分
     */
    @SerializedName("amount")
    private Long amount;

    /**
     * 微信出资，单位为分
     */
    @SerializedName("wechatpay_contribute")
    private Long wechatpayContribute;

    /**
     * 商户出资，单位为分
     */
    @SerializedName("merchant_contribute")
    private Long merchantContribute;

    /**
     * 其他出资，单位为分
     */
    @SerializedName("other_contribute")
    private Long otherContribute;

    /**
     * 优惠币种（CNY）
     */
    @SerializedName("currency")
    private String currency;
  }
}
