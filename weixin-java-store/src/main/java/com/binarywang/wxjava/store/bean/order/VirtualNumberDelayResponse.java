package com.binarywang.wxjava.store.bean.order;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 订单虚拟号延期响应.
 *
 * @author WxJava
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_delayvirtualnumber.html">订单虚拟号延期</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class VirtualNumberDelayResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1L;

  /** 过期时间，秒级时间戳 */
  @JsonProperty("expiration")
  private Long expiration;

  /** 可延期次数 */
  @JsonProperty("available_extend_num")
  private Integer availableExtendNum;
}
