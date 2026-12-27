package com.binarywang.wxjava.store.bean.kf;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 商家工单分页结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MchTicketListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("ticket_item_list")
  private List<MchTicket> ticketItemList;

  @JsonProperty("total")
  private Long total;
}
