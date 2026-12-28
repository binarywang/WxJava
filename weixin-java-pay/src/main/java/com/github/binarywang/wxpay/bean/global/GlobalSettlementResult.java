package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外结算明细，金额为对应币种最小单位的整数，允许负数。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalSettlementResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private List<Settlement> data;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("offset")
  private Long offset;

  @SerializedName("limit")
  private Integer limit;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Settlement implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("batch_id")
    private String batchId;

    @SerializedName("settlement_date")
    private String settlementDate;

    @SerializedName("trade_start_date")
    private String tradeStartDate;

    @SerializedName("trade_end_date")
    private String tradeEndDate;

    @SerializedName("amount")
    private Amount amount;

    @SerializedName("wallet_region")
    private String walletRegion;

    @SerializedName("split_amount")
    private SplitAmount splitAmount;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("settled")
    private Long settled;

    @SerializedName("unsettle")
    private Long unsettle;

    @SerializedName("currency")
    private String currency;

    @SerializedName("net")
    private Long net;

    @SerializedName("fee")
    private Long fee;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SplitAmount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("settled")
    private Long settled;

    @SerializedName("unsettle")
    private Long unsettle;

    @SerializedName("currency")
    private String currency;

    @SerializedName("pay")
    private Long pay;

    @SerializedName("refund")
    private Long refund;
  }
}
