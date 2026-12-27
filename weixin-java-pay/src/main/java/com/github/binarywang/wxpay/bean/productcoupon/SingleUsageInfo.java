package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class SingleUsageInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("normal_coupon")
  private NormalCoupon normalCoupon;

  @SerializedName("discount_coupon")
  private DiscountCoupon discountCoupon;
}
