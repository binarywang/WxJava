package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class CouponAvailableStoreInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("description")
  private String description;

  @SerializedName("mini_program_appid")
  private String miniProgramAppid;

  @SerializedName("mini_program_path")
  private String miniProgramPath;
}
