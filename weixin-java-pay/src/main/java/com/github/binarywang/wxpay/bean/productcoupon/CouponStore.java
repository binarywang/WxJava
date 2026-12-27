package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 门店标识。 */
@Getter
@Setter
@Accessors(chain = true)
public class CouponStore implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("store_id")
  private String storeId;
}
