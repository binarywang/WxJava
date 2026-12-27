package com.binarywang.wxjava.store.bean.order;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 发货协商结果列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class DeliveryNegotiationResultResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("negotiation_list")
  private List<Negotiation> negotiationList;

  /** 单条发货协商结果。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Negotiation implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("order_id")
    private String orderId;
    /** 原发货时间，秒级时间戳。 */
    @JsonProperty("original_delivery_time")
    private Long originalDeliveryTime;
    /** 预计发货时间，秒级时间戳。 */
    @JsonProperty("predict_delivery_time")
    private Long predictDeliveryTime;
    /** 1 待确认，2 同意，3 拒绝，4 超时，10 发送成功，11 取消，99 无效。 */
    private Integer state;
    private Integer reason;
    private String remark;
    /** 截止处理时间，秒级时间戳。 */
    private Long deadline;
    @JsonProperty("create_time")
    private Long createTime;
    @JsonProperty("update_time")
    private Long updateTime;
  }
}
