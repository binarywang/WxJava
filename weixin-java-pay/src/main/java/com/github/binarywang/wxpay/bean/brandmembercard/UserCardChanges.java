package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 修改用户会员卡或确认开卡时提交的会员资料，空值不发送。 */
@Getter
@Setter
@Accessors(chain = true)
public class UserCardChanges extends MemberCardProfile {
  private static final long serialVersionUID = 1L;

  /** 商家自定义数据，最多256个字符。 */
  @SerializedName("attach")
  private String attach;
}
