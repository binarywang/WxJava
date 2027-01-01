package com.binarywang.wxjava.store.bean.message.fund;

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
 * 提现二维码回调 消息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "qrcodeInfo")
@JacksonXmlRootElement(localName = "xml")
public class QrNotifyMessage extends WxStoreMessage {

  private static final long serialVersionUID = -4705790895359679423L;
  /** 账户信息 */
  @JsonProperty("qrcode_info")
  @JacksonXmlProperty(localName = "qrcode_info")
  private QrNotifyInfo qrcodeInfo;
}
