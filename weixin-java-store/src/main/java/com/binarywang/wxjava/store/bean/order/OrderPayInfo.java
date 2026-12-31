package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 支付信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"transactionId"})
@NoArgsConstructor
public class OrderPayInfo implements Serializable {

  private static final long serialVersionUID = -5085386252699113948L;
  /** 预支付id */
  @JsonProperty("payment_method")
  private Integer paymentMethod;

  /** 支付时间，秒级时间戳 */
  @JsonProperty("pay_time")
  private Long payTime;

  /** 支付单号 */
  @JsonProperty("transaction_id")
  private String transactionId;

  /** 分期付款信息 */
  @JsonProperty("installment_pay_info")
  private InstallmentPayInfo installmentPayInfo;

  /**
   * 分期付款信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class InstallmentPayInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 分期期数 */
    @JsonProperty("selected_periods")
    private Integer selectedPeriods;

    /** 分期服务费率，单位为万分之一 */
    @JsonProperty("fee_rate")
    private Integer feeRate;

    /** 当前有效的分期服务费金额，单位为分 */
    @JsonProperty("subsidy_fee")
    private Integer subsidyFee;

    /** 分期服务费出资方式 */
    @JsonProperty("funder_type")
    private Integer funderType;
  }

}
