package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * @author : zhenyun.su
 * @since : 2023/10/8
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "vipInfo")
@NoArgsConstructor
public class VipInfoResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = -2439510304690862381L;
  @JsonProperty("info")
  private VipInfo vipInfo;
}
