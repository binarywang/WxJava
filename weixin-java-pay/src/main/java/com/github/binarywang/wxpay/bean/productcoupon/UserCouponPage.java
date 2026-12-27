package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 指定券状态查询用户商品券列表响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class UserCouponPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("user_coupon_list")
  private List<UserCoupon> userCouponList;

  @SerializedName("next_page_token")
  private String nextPageToken;
}
