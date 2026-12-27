package com.binarywang.wxjava.store.bean.present;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 创建并发送礼物的结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PresentOrderCreateResponse extends PresentAppJumpResponse {
  private static final long serialVersionUID = 1L;

  /** 礼物订单 ID。 */
  @JsonProperty("present_order_id")
  private String presentOrderId;
}
