package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外资金结算查询条件。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalSettlementRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 普通服务商填写，直连和机构可省略。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** SETTLED或UNSETTLE。 */
  @SerializedName("settle_state")
  private String settleState;

  /** 结算开始日期，北京时间yyyyMMdd。 */
  @SerializedName("settle_start_date")
  private String settleStartDate;

  /** 结算结束日期，北京时间yyyyMMdd。 */
  @SerializedName("settle_end_date")
  private String settleEndDate;

  /** 每页1至30条。 */
  @SerializedName("limit")
  private Integer limit;

  /** 起始位置，从0开始。 */
  @SerializedName("offset")
  private Long offset;
}
