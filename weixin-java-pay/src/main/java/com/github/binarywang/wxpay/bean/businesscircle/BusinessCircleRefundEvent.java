package com.github.binarywang.wxpay.bean.businesscircle;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商圈退款通知，支付与退款金额均按int64分值读取。 */
@Getter
@Setter
@Accessors(chain = true)
public class BusinessCircleRefundEvent implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("mchid")
  private String mchid;

  @SerializedName("merchant_name")
  private String merchantName;

  @SerializedName("shop_name")
  private String shopName;

  @SerializedName("shop_number")
  private String shopNumber;

  @SerializedName("appid")
  private String appid;

  @SerializedName("openid")
  private String openId;

  @SerializedName("refund_time")
  private String refundTime;

  /** 消费金额，单位为分。 */
  @SerializedName("pay_amount")
  private Long payAmount;

  /** 退款金额，单位为分。 */
  @SerializedName("refund_amount")
  private Long refundAmount;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("refund_id")
  private String refundId;
}
