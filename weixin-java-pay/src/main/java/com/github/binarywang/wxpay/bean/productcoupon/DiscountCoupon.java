package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class DiscountCoupon implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("threshold")
  private Long threshold;

  @SerializedName("percent_off")
  private Integer percentOff;
}
