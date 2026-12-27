package com.binarywang.wxjava.store.bean.present;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 按收礼者查询礼物订单的参数。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PresentReceiverOrderListParam extends PresentOrderListParam {
  private static final long serialVersionUID = 1L;

  /** 收礼者 OpenID。 */
  @JsonProperty("openid")
  private String openId;
}
