package com.binarywang.wxjava.store.bean.message.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.message.WxStoreMessage;

/**
 * 发放团购优惠成功消息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "voucherInfo")
@JacksonXmlRootElement(localName = "xml")
public class VoucherMessage extends WxStoreMessage {

  private static final long serialVersionUID = 975858675917036089L;

  /** 发放团购优惠成功消息 */
  @JsonProperty("voucher_list")
  @JacksonXmlElementWrapper(useWrapping = false)
  @JacksonXmlProperty(localName = "voucher_list")
  private List<VoucherInfo> voucherInfo;
}
