package com.binarywang.wxjava.store.bean.present;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 收礼者的订单列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PresentReceiverOrderListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("order_list")
  private List<OrderId> orderList;
  /** 用于继续查询的分页上下文。 */
  @JsonProperty("next_key")
  private String nextKey;

  /** 子单 ID 和所属礼物订单 ID。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class OrderId implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("present_order_id")
    private String presentOrderId;
    @JsonProperty("order_id")
    private String orderId;
  }
}
