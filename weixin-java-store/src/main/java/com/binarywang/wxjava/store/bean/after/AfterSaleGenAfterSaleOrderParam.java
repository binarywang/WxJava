package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"addressId", "voucherList"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AfterSaleGenAfterSaleOrderParam extends AfterSaleRefundPriceDiffParam {
  private static final long serialVersionUID = -6873909673739068936L;

  @JsonProperty("count")
  private Integer count;

  @JsonProperty("type")
  private String type;

  @JsonProperty("address_id")
  private String addressId;

  @JsonProperty("exchange_sku_info")
  private ExchangeSkuInfo exchangeSkuInfo;

  /** 本地生活券订单必填；其他订单不得传 */
  @JsonProperty("voucher_list")
  private List<VoucherItem> voucherList;

  /**
   * 本地生活券售后项。
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  @ToString(exclude = "voucherCode")
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class VoucherItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 券码 */
    @JsonProperty("voucher_code")
    private String voucherCode;

    /** 券包子券的 SKU ID */
    @JsonProperty("sku_id")
    private String skuId;

    /** 该券退款金额，单位分 */
    @JsonProperty("amount")
    private Integer amount;

    /** 要退的次及各自金额 */
    @JsonProperty("times_list")
    private List<VoucherTimeItem> timesList;
  }

  /**
   * 次卡退款明细项。
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  @ToString(exclude = "serialId")
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class VoucherTimeItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 次卡中某一次的 ID */
    @JsonProperty("serial_id")
    private String serialId;

    /** 该次退款金额，单位分 */
    @JsonProperty("amount")
    private Integer amount;
  }
}
