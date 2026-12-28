package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会员卡所属品牌、模板、用户和卡号。 */
@Getter
@Setter
@Accessors(chain = true)
public class MemberCardIdentity implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("card_id")
  private String cardId;

  @SerializedName("openid")
  private String openId;

  @SerializedName("user_card_code")
  private String userCardCode;
}
