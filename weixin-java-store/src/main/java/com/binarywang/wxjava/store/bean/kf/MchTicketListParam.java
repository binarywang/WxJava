package com.binarywang.wxjava.store.bean.kf;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 商家工单查询条件，时间均为秒级 Unix 时间戳。 */
@Data
public class MchTicketListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 1待商家处理，2待平台处理，3已完结 */
  @JsonProperty("ticket_state")
  private Integer ticketState;

  /** 9催发货 */
  @JsonProperty("ticket_class_type")
  private Integer ticketClassType;

  /** 工单ID或订单ID */
  @JsonProperty("search_ticket_id")
  private String searchTicketId;

  @JsonProperty("search_start_time")
  private Long searchStartTime;

  @JsonProperty("search_end_time")
  private Long searchEndTime;

  /** 1按创建时间，2按截止时间升序 */
  @JsonProperty("sort_order_type")
  private Integer sortOrderType;

  /** 默认10，建议不超过50 */
  @JsonProperty("limit")
  private Integer limit;

  /** 从0开始的偏移量 */
  @JsonProperty("start")
  private Integer start;
}
