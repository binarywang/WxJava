package com.binarywang.wxjava.store.bean.kf;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 商家工单详情。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MchTicketDetailResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("merchant_ticket")
  private MchTicket merchantTicket;
}
