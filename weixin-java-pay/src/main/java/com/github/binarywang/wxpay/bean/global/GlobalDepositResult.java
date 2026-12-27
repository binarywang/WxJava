package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外押金消费结果，金额按标价币种最小单位返回。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalDepositResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** SETTLING为已受理，CONSUMED为消费成功，REVERSED为已撤销。 */
  @SerializedName("consumption_state")
  private String consumptionState;

  /** 押金标价金额。 */
  @SerializedName("total_amount")
  private String totalAmount;

  /** 押金标价币种。 */
  @SerializedName("total_amount_currency")
  private String totalAmountCurrency;

  /** 微信支付订单号。 */
  @SerializedName("transaction_id")
  private String transactionId;

  /** 商户订单号。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /** 支付成功时间，RFC3339格式。 */
  @SerializedName("success_time")
  private String successTime;

  /** 实际消费金额。 */
  @SerializedName("consume_amount")
  private String consumeAmount;

  /** 消费标价币种。 */
  @SerializedName("consume_amount_currency")
  private String consumeAmountCurrency;

  /** 消费时间，已撤销时为撤销时间，RFC3339格式。 */
  @SerializedName("consume_time")
  private String consumeTime;
}
