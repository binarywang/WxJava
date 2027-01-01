package com.binarywang.wxjava.store.bean.message.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 订单取消信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OrderCancelInfo extends OrderIdInfo {

  private static final long serialVersionUID = -8022876997578127873L;
  /** 1:用户取消；2:超时取消；3:全部商品售后完成,订单取消；4:超卖商家取消订单 */
  @JsonProperty("cancel_type")
  @JacksonXmlProperty(localName = "cancel_type")
  private Integer cancelType;
}
