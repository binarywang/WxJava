package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外机构可垫付分账退款的实时余额。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingBalance implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 出资方商户号。 */
  @SerializedName("sponsor_mchid")
  private String sponsorMchId;

  @SerializedName("currency")
  private String currency;

  /** 实时余额，单位为币种最小单位。 */
  @SerializedName("balance")
  private Long balance;
}
