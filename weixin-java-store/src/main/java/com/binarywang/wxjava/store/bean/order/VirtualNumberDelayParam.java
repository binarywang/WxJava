package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 订单虚拟号延期请求参数.
 *
 * @author WxJava
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_delayvirtualnumber.html">订单虚拟号延期</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class VirtualNumberDelayParam implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 订单号，19位数字字符串 */
  @JsonProperty("order_id")
  private String orderId;

  /** 当前已延期次数，不填默认为 0 */
  @JsonProperty("has_delay_times")
  private Integer hasDelayTimes;
}
