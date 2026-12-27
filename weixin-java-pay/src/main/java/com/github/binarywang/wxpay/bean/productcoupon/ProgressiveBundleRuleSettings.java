package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class ProgressiveBundleRuleSettings implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("coupon_available_period")
  private CouponAvailablePeriod couponAvailablePeriod;

  @SerializedName("normal_coupon_list")
  private List<NormalCoupon> normalCouponList;

  @SerializedName("discount_coupon_list")
  private List<DiscountCoupon> discountCouponList;

  @SerializedName("exchange_coupon_list")
  private List<ExchangeCoupon> exchangeCouponList;
}
