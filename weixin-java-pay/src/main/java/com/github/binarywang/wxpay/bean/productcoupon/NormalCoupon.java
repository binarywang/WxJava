package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class NormalCoupon implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("threshold")
  private Long threshold;

  /** 减免金额，单位为分。 */
  @SerializedName("discount_amount")
  private Long discountAmount;
}
