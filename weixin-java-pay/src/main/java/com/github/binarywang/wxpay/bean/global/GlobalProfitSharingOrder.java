package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外分账或解冻指令处理结果，整体完成时还需检查每条明细。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingOrder implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("sub_mchid")
  private String subMchId;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("out_order_no")
  private String outOrderNo;

  @SerializedName("order_id")
  private String orderId;

  /** PROCESSING处理中，FINISHED完成。 */
  @SerializedName("state")
  private String state;

  /** 含分给其他接收方和解冻给出资方的明细。 */
  @SerializedName("receivers")
  private List<Detail> receivers;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Detail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("currency")
    private String currency;

    /** 金额，单位为分。 */
    @SerializedName("amount")
    private Long amount;

    @SerializedName("description")
    private String description;

    @SerializedName("type")
    private String type;

    @SerializedName("account")
    private String account;

    /** PENDING待分账，SUCCESS成功，CLOSED已关闭。 */
    @SerializedName("result")
    private String result;

    /** 明细关闭时的原因。 */
    @SerializedName("fail_reason")
    private String failReason;

    @SerializedName("create_time")
    private String createTime;

    @SerializedName("finish_time")
    private String finishTime;

    @SerializedName("detail_id")
    private String detailId;

    /** 分出给其他接收方或解冻给出资方。 */
    @SerializedName("detail_type")
    private String detailType;

    @SerializedName("settlement_currency")
    private String settlementCurrency;

    /** 解冻给出资方时的结算金额，单位为最小币种单位。 */
    @SerializedName("settlement_amount")
    private Long settlementAmount;

    /** 兑换比例乘以一亿，兼容返回示例中的rate_value。 */
    @SerializedName(value = "rate", alternate = {"rate_value"})
    private Long rate;
  }
}
