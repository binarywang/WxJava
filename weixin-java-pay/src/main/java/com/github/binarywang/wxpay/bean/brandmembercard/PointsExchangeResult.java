package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 积分兑券结果。兑换失败时商家需要回滚已扣积分。 */
@Getter
@Setter
@Accessors(chain = true)
public class PointsExchangeResult extends MemberCardIdentity {
  private static final long serialVersionUID = 1L;

  @SerializedName("record_id")
  private String recordId;

  @SerializedName("exchange_coupon_template_id")
  private String exchangeCouponTemplateId;

  /** POINT_EXCHANGE_COUPON_SUCCESS或POINT_EXCHANGE_COUPON_FAIL。 */
  @SerializedName("state")
  private String state;

  @SerializedName("product_coupon_id")
  private String productCouponId;

  @SerializedName("product_coupon_stock_type")
  private String productCouponStockType;

  @SerializedName("stock_id")
  private String stockId;

  /** 成功时返回。 */
  @SerializedName("coupon_code")
  private String couponCode;

  @SerializedName("reject_reason")
  private String rejectReason;
}
