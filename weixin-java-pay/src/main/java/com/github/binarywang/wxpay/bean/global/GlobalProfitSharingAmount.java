package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外分账剩余待分金额，金额为最小币种单位。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingAmount implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("currency")
  private String currency;

  /** 剩余待分金额。 */
  @SerializedName("unsplit_amount")
  private Long unsplitAmount;
}
