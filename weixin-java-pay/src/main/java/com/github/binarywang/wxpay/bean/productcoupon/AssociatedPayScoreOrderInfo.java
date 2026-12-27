package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class AssociatedPayScoreOrderInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("order_id")
  private String orderId;

  @SerializedName("out_order_no")
  private String outOrderNo;

  @SerializedName("mchid")
  private String mchid;

  @SerializedName("sub_mchid")
  private String subMchid;
}
