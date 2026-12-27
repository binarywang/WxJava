package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 发货协商申请。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class DeliveryNegotiationSubmitParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 订单 ID。 */
  @JsonProperty("order_id")
  private String orderId;
  /** 预计发货时间，秒级时间戳。 */
  @JsonProperty("predict_delivery_time")
  private Long predictDeliveryTime;
  /** 1 买家要求，2 库存不足，3 缺货保障，4 收货信息有误。 */
  private Integer reason;
  /** 可选的协商备注。 */
  private String remark;
}
