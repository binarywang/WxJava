package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class UserProductCouponBundleInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("user_coupon_bundle_id")
  private String userCouponBundleId;

  @SerializedName("user_coupon_bundle_index")
  private Long userCouponBundleIndex;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("used_count")
  private Long usedCount;
}
