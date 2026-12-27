package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外分账订单退款出资明细。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalRefundFunding implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 可垫付退款余额或订单未分可退余额。 */
  @SerializedName("fund_source")
  private String fundSource;

  /** 该出资来源承担的退款金额，按标价币种最小单位。 */
  @SerializedName("amount")
  private Long amount;
}
