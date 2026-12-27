package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class AssociatedOrderInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("mchid")
  private String mchid;

  @SerializedName("sub_mchid")
  private String subMchid;
}
