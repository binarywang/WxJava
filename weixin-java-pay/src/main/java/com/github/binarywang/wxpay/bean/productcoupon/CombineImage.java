package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class CombineImage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("scope")
  private String scope;

  @SerializedName("type")
  private String type;

  @SerializedName("usage_mode")
  private String usageMode;

  @SerializedName("normal_coupon")
  private NormalCoupon normalCoupon;

  @SerializedName("discount_coupon")
  private DiscountCoupon discountCoupon;

  @SerializedName("exchange_coupon")
  private ExchangeCoupon exchangeCoupon;

  @SerializedName("background_color")
  private String backgroundColor;
}
