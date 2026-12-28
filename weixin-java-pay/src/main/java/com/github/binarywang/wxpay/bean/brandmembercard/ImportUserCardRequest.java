package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 按OpenID导入存量会员的资料，敏感字段填写明文。 */
@Getter
@Setter
@Accessors(chain = true)
public class ImportUserCardRequest extends MemberCardProfile {
  private static final long serialVersionUID = 1L;

  /** 两种分配模式均须传入唯一卡号。 */
  @SerializedName("user_card_code")
  private String userCardCode;

  /** 相对有效期须提供原领取时间，RFC3339格式。 */
  @SerializedName("pickup_time")
  private String pickupTime;
}
