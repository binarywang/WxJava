package com.binarywang.wxjava.store.bean.message.after;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.message.WxStoreMessage;

/**
 * 纠纷消息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "info")
@JacksonXmlRootElement(localName = "xml")
public class ComplaintMessage extends WxStoreMessage {

  private static final long serialVersionUID = 5358093415172409157L;
  /** 状态信息 */
  @JsonProperty("finder_shop_complaint")
  @JacksonXmlProperty(localName = "finder_shop_complaint")
  private ComplaintInfo info;

}
