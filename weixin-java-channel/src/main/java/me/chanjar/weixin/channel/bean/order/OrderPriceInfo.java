package me.chanjar.weixin.channel.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商店订单价格信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @deprecated 请迁移至 {@link com.binarywang.wxjava.store.bean.order.OrderPriceInfo}。
 */
@Data
@NoArgsConstructor
@Deprecated
public class OrderPriceInfo implements Serializable {
  private static final long serialVersionUID = 5216506688949493432L;

  /**
   * 商品总价，单位为分
   */
  @JsonProperty("product_price")
  private Integer productPrice;

  /**
   * 订单金额，单位为分
   */
  @JsonProperty("order_price")
  private Integer orderPrice;

  /**
   * 运费，单位为分
   */
  @JsonProperty("freight")
  private Integer freight;

  /**
   * 优惠金额，单位为分
   */
  @JsonProperty("discounted_price")
  private Integer discountedPrice;

  /**
   * 是否有优惠
   */
  @JsonProperty("is_discounted")
  private Boolean isDiscounted;

  /**
   * 订单原始价格，单位为分
   */
  @JsonProperty("original_order_price")
  private Integer originalOrderPrice;

  /**
   * 商品预估价格，单位为分
   */
  @JsonProperty("estimate_product_price")
  private Integer estimateProductPrice;

  /**
   * 改价后降低金额，单位为分
   */
  @JsonProperty("change_down_price")
  private Integer changeDownPrice;

  /**
   * 改价后运费，单位为分
   */
  @JsonProperty("change_freight")
  private Integer changeFreight;

  /**
   * 是否修改运费
   */
  @JsonProperty("is_change_freight")
  private Boolean changeFreighted;

  /**
   * 是否使用了会员积分抵扣
   */
  @JsonProperty("use_deduction")
  private Boolean useDeduction;

  /**
   * 会员积分抵扣金额，单位为分
   */
  @JsonProperty("deduction_price")
  private Integer deductionPrice;

  /**
   * 商家实收金额，单位为分
   * merchant_receieve_price=original_order_price-discounted_price-deduction_price-change_down_price
   */
  @JsonProperty("merchant_receieve_price")
  private Integer merchantReceivePrice;

  /**
   * 商家优惠金额，单位为分，含义同discounted_price，必填
   */
  @JsonProperty("merchant_discounted_price")
  private Integer merchantDiscountedPrice;

  /**
   * 达人优惠金额，单位为分
   */
  @JsonProperty("finder_discounted_price")
  private Integer finderDiscountedPrice;

  /**
   * 订单维度会员权益优惠金额
   */
  @JsonProperty("vip_discounted_price")
  private Integer vipDiscountedPrice;

  /**
   * 订单维度一起买优惠金额，单位为分
   */
  @JsonProperty("bulkbuy_discounted_price")
  private Integer bulkbuyDiscountedPrice;

  /**
   * 订单维度国补优惠金额
   */
  @JsonProperty("national_subsidy_discounted_price")
  private Integer nationalSubsidyDiscountedPrice;

  /**
   * 订单维度平台券优惠金额，单位为分
   */
  @JsonProperty("cash_coupon_discounted_price")
  private Integer cashCouponDiscountedPrice;

  /**
   * 订单维度地方补贴优惠金额(商家出资)，单位为分
   */
  @JsonProperty("national_subsidy_merchant_discounted_price")
  private Integer nationalSubsidyMerchantDiscountedPrice;

  /** 活动商家补贴 */
  @JsonProperty("platform_activity_merchant_discounted_price")
  private Integer platformActivityMerchantDiscountedPrice;

  /** 限时抢购优惠金额 */
  @JsonProperty("limited_discount_discounted_price")
  private Integer limitedDiscountDiscountedPrice;

  /** 商家点赞买优惠金额 */
  @JsonProperty("normal_friends_like_discounted_price")
  private Integer normalFriendsLikeDiscountedPrice;

  /** 订单维度小店金币抵扣优惠金额 */
  @JsonProperty("point_discounted_price")
  private Integer pointDiscountedPrice;

}
