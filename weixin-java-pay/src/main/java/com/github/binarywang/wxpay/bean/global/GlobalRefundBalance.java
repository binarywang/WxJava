package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 充值退款外币账户余额。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalRefundBalance implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 账户可用余额，币种的最小单位。 */
  @SerializedName("remaining_amount")
  private Long remainingAmount;

  /** 账户币种。 */
  @SerializedName("currency")
  private String currency;
}
