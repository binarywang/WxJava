package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外退款受理结果或退款详情，申请退款成功仅代表受理。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalRefundResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 微信支付退款单号。 */
  @SerializedName("id")
  private String id;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("channel")
  private String channel;

  /** 查询时返回，SUCCESS表示退款成功。 */
  @SerializedName("status")
  private String status;

  @SerializedName("recv_account")
  private String recvAccount;

  @SerializedName("fund_source")
  private String fundSource;

  @SerializedName("success_time")
  private String successTime;

  @SerializedName("create_time")
  private String createTime;

  @SerializedName("amount")
  private Amount amount;

  @SerializedName("detail")
  private List<Promotion> detail;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("refund")
    private Long refund;

    @SerializedName("currency")
    private String currency;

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

    @SerializedName("from")
    private List<GlobalRefundFunding> from;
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

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Promotion implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("promotion_id")
    private String promotionId;

    @SerializedName("scope")
    private String scope;

    @SerializedName("type")
    private String type;

    @SerializedName("amount")
    private Long amount;

    @SerializedName("refund_amount")
    private Long refundAmount;

    @SerializedName("currency")
    private String currency;
  }
}
