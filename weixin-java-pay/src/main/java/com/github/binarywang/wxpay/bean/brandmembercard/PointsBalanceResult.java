package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 已同步的会员卡积分余额。 */
@Getter
@Setter
@Accessors(chain = true)
public class PointsBalanceResult extends MemberCardIdentity {
  private static final long serialVersionUID = 1L;

  @SerializedName("out_request_no")
  private String outRequestNo;

  @SerializedName("point_balance")
  private Long pointBalance;
}
