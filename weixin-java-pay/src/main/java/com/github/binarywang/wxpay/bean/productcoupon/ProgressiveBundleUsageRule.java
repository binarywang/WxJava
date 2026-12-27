package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class ProgressiveBundleUsageRule implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("coupon_available_period")
  private CouponAvailablePeriod couponAvailablePeriod;

  @SerializedName("normal_coupon")
  private NormalCoupon normalCoupon;

  @SerializedName("discount_coupon")
  private DiscountCoupon discountCoupon;

  @SerializedName("exchange_coupon")
  private ExchangeCoupon exchangeCoupon;
}
