package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 会员卡模板信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class MembershipTemplate extends CreateMembershipTemplateRequest {
  private static final long serialVersionUID = 1L;

  @SerializedName("card_id")
  private String cardId;

  /** CARD_EFFECTIVE或CARD_INVALID。 */
  @SerializedName("state")
  private String state;

  @SerializedName("create_time")
  private String createTime;

  @SerializedName("modify_time")
  private String modifyTime;
}
