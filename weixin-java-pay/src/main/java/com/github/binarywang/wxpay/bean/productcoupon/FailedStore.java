package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class FailedStore implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("store_id")
  private String storeId;

  @SerializedName("code")
  private String code;

  @SerializedName("message")
  private String message;
}
