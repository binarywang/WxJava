package me.chanjar.weixin.channel.bean.order;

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
 * @deprecated 请迁移至 {@link com.binarywang.wxjava.store.bean.order.OrderPayInfo}。
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"transactionId"})
@NoArgsConstructor
@Deprecated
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

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class InstallmentPayInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("selected_periods")
    private Integer selectedPeriods;

    @JsonProperty("fee_rate")
    private Integer feeRate;

    @JsonProperty("subsidy_fee")
    private Integer subsidyFee;

    @JsonProperty("funder_type")
    private Integer funderType;
  }

}
