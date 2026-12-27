package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 用户商品券组。 */
@Getter
@Setter
@Accessors(chain = true)
public class UserCouponBundle implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("user_coupon_bundle_id")
  private String userCouponBundleId;

  @SerializedName("user_product_coupon_list")
  private List<UserCoupon> userProductCouponList;
}
