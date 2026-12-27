package com.binarywang.wxjava.store.bean.after;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 订单下各处理场景的可选售后原因。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class AfterSaleReasonsByOrderResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 未发货时仅退款。 */
  @JsonProperty("refund_not_ship_reason_list")
  private List<Reason> refundNotShipReasonList;
  /** 已发货但未收到时仅退款。 */
  @JsonProperty("refund_not_receive_reason_list")
  private List<Reason> refundNotReceiveReasonList;
  /** 已收到时仅退款。 */
  @JsonProperty("refund_receive_reason_list")
  private List<Reason> refundReceiveReasonList;
  /** 退货退款。 */
  @JsonProperty("refund_return_reason_list")
  private List<Reason> refundReturnReasonList;
  /** 换货。 */
  @JsonProperty("exchange_reason_list")
  private List<Reason> exchangeReasonList;
  /** 补寄。 */
  @JsonProperty("reship_reason_list")
  private List<Reason> reshipReasonList;

  /** 单条售后原因。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Reason implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 售后原因 ID。 */
    private String reason;
    /** 售后原因说明。 */
    @JsonProperty("reason_text")
    private String reasonText;
  }
}
