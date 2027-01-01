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
 * 账户变更通知 消息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "accountInfo")
@JacksonXmlRootElement(localName = "xml")
public class AccountNotifyMessage extends WxStoreMessage {

  private static final long serialVersionUID = 3846692537729725664L;
  /** 账户信息 */
  @JsonProperty("account_info")
  @JacksonXmlProperty(localName = "account_info")
  private BankNotifyInfo accountInfo;
}
