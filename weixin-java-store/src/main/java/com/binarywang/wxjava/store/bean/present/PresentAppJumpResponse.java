package com.binarywang.wxjava.store.bean.present;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 外部应用送礼或收礼的跳转信息。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PresentAppJumpResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 外部应用拉起送礼或收礼页面时使用的业务类型。 */
  @JsonProperty("business_type")
  private String businessType;
  /** 外部应用跳转参数，可能包含票据。 */
  private String query;
}
