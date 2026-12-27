package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class ProgressiveBundleUsageDetail implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("use_request_no")
  private String useRequestNo;

  @SerializedName("use_time")
  private String useTime;

  @SerializedName("return_request_no")
  private String returnRequestNo;

  @SerializedName("return_time")
  private String returnTime;

  @SerializedName("associated_order_info")
  private AssociatedOrderInfo associatedOrderInfo;

  @SerializedName("associated_pay_score_order_info")
  private AssociatedPayScoreOrderInfo associatedPayScoreOrderInfo;

  /** 优惠金额，单位为分。 */
  @SerializedName("saved_amount")
  private Long savedAmount;

  @SerializedName("use_product_no_list")
  private List<String> useProductNoList;
}
