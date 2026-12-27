package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 预发放凭证。 */
@Getter
@Setter
@Accessors(chain = true)
public class PreSendCouponResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("token")
  private String token;
}
