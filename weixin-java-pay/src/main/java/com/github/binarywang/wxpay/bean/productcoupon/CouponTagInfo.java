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
public class CouponTagInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("coupon_tag_list")
  private List<String> couponTagList;
}
