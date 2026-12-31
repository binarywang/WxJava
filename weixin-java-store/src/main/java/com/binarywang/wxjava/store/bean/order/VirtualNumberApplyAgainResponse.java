package com.binarywang.wxjava.store.bean.order;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 订单再次申请虚拟号响应.
 *
 * @author WxJava
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_applyvirtualnumberagain.html">订单再次申请虚拟号</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"virtualNumber", "extension"})
public class VirtualNumberApplyAgainResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1L;

  /** 虚拟号 */
  @JsonProperty("virtual_number")
  private String virtualNumber;

  /** 分机号 */
  @JsonProperty("extension")
  private String extension;

  /** 剩余申请次数 */
  @JsonProperty("apply_quota")
  private Integer applyQuota;
}
