package com.binarywang.wxjava.store.bean.message.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 订单支付信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OrderPayInfo extends OrderIdInfo {

  private static final long serialVersionUID = -3502786073769735831L;
  /** 支付时间，秒级时间戳 */
  @JsonProperty("pay_time")
  @JacksonXmlProperty(localName = "pay_time")
  private Long payTime;
}
