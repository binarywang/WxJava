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
public class UsageRuleDisplayInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("coupon_usage_method_list")
  private List<String> couponUsageMethodList;

  @SerializedName("mini_program_appid")
  private String miniProgramAppid;

  @SerializedName("mini_program_path")
  private String miniProgramPath;

  @SerializedName("app_path")
  private String appPath;

  @SerializedName("usage_description")
  private String usageDescription;

  @SerializedName("coupon_available_store_info")
  private CouponAvailableStoreInfo couponAvailableStoreInfo;

  @SerializedName("app_jump_type")
  private String appJumpType;

  @SerializedName("passcode_link")
  private String passcodeLink;
}
