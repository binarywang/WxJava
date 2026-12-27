package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外交易原订单及其退款分页。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalRefundPage implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 原交易的微信支付订单号，不是退款单号。 */
  @SerializedName("id")
  private String id;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("sub_mchid")
  private String subMchId;

  @SerializedName("sp_mchid")
  private String spMchId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("amount")
  private Amount amount;

  /** 退款总笔数。 */
  @SerializedName("total_num")
  private Integer totalNum;

  /** 本页退款笔数。 */
  @SerializedName("current_total_num")
  private Integer currentTotalNum;

  @SerializedName("data")
  private List<GlobalRefundResult> data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("total")
    private Long total;

    @SerializedName("currency")
    private String currency;

    @SerializedName("payer_total")
    private Long payerTotal;

    @SerializedName("payer_currency")
    private String payerCurrency;
  }
}
