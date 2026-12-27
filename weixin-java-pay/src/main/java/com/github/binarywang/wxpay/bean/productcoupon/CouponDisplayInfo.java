package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class CouponDisplayInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("code_display_mode")
  private String codeDisplayMode;

  @SerializedName("background_color")
  private String backgroundColor;

  @SerializedName("entrance_mini_program")
  private EntranceMiniProgram entranceMiniProgram;

  @SerializedName("entrance_official_account")
  private EntranceOfficialAccount entranceOfficialAccount;
}
