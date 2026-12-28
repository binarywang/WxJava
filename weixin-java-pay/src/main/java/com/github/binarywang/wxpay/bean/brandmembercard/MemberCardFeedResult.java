package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 非微信支付渠道的会员动态创建结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class MemberCardFeedResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("card_id")
  private String cardId;

  @SerializedName("user_card_code")
  private String userCardCode;

  @SerializedName("out_request_no")
  private String outRequestNo;

  @SerializedName("cell")
  private String cell;
}
