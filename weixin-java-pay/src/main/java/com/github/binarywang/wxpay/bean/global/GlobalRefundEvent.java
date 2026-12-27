package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外退款结果通知，金额为对应币种的最小单位。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalRefundEvent implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("sp_mchid")
  private String spMchId;

  @SerializedName("sub_mchid")
  private String subMchId;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("refund_id")
  private String refundId;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("refund_status")
  private String refundStatus;

  @SerializedName("success_time")
  private String successTime;

  @SerializedName("recv_account")
  private String recvAccount;

  @SerializedName("fund_source")
  private String fundSource;

  @SerializedName("amount")
  private Amount amount;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("total")
    private Long total;

    @SerializedName("currency")
    private String currency;

    @SerializedName("refund")
    private Long refund;

    @SerializedName("payer_total")
    private Long payerTotal;

    @SerializedName("payer_refund")
    private Long payerRefund;

    @SerializedName("payer_currency")
    private String payerCurrency;

    @SerializedName("settlement_refund")
    private Long settlementRefund;

    @SerializedName("settlement_currency")
    private String settlementCurrency;

    @SerializedName("exchange_rate")
    private ExchangeRate exchangeRate;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ExchangeRate implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("type")
    private String type;

    /** 实际汇率乘以一亿。 */
    @SerializedName("rate")
    private Long rate;
  }
}
