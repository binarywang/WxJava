package me.chanjar.weixin.channel.bean.message.voucher;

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
import me.chanjar.weixin.channel.message.WxChannelMessage;

/**
 * 发放团购优惠成功消息
 *
 * <p>官方文档：<a href="https://developers.weixin.qq.com/doc/channels/dev_before/locallife/callback/purchase/Successful_callback_after_issuing_group_purchase_discount.html">发放团购优惠成功回调</a>
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @deprecated 请迁移至 {@link com.binarywang.wxjava.store.bean.message.voucher.VoucherMessage}。
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "voucherInfo")
@JacksonXmlRootElement(localName = "xml")
@Deprecated
public class VoucherMessage extends WxChannelMessage {

  private static final long serialVersionUID = 975858675917036089L;

  /** 发放团购优惠成功消息 */
  @JsonProperty("voucher_list")
  @JacksonXmlElementWrapper(useWrapping = false)
  @JacksonXmlProperty(localName = "voucher_list")
  private List<VoucherInfo> voucherInfo;
}
