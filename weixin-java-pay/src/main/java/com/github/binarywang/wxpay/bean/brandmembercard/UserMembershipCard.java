package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 用户会员卡及状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class UserMembershipCard extends MemberCardProfile {
  private static final long serialVersionUID = 1L;

  /** 商家分配卡号时，开卡通知中可能没有该字段。 */
  @SerializedName("user_card_code")
  private String userCardCode;

  @SerializedName("card_type")
  private String cardType;

  @SerializedName("pickup_time")
  private String pickupTime;

  @SerializedName("attach")
  private String attach;

  /** UNACTIVATED、EFFECTIVE、EXPIRED或INVALID。 */
  @SerializedName("user_card_state")
  private String userCardState;

  @SerializedName("invalid_reason")
  private String invalidReason;

  @SerializedName("invalid_time")
  private String invalidTime;

  @SerializedName("create_time")
  private String createTime;

  @SerializedName("modify_time")
  private String modifyTime;
}
