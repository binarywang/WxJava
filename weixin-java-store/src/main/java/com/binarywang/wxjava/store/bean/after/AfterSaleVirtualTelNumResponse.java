package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "virtualTelNumber")
public class AfterSaleVirtualTelNumResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = -2715343569103426942L;

  @JsonProperty("virtual_tel_number")
  private String virtualTelNumber;

  @JsonProperty("virtual_tel_expire_time")
  private Long virtualTelExpireTime;
}
