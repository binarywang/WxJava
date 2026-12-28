package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外分账订单可退款金额，金额为最小币种单位。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingRefundableAmounts implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("currency")
  private String currency;

  /** 订单冻结金额中可用于退款的金额。 */
  @SerializedName("refundable_amount")
  private Long refundableAmount;

  /** 本单剩余可使用垫付资金的退款金额。 */
  @SerializedName("funds_refundable_amount")
  private Long fundsRefundableAmount;
}
