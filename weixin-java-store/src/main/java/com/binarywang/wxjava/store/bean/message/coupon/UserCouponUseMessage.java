package com.binarywang.wxjava.store.bean.message.coupon;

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
 * 用户卡券使用 消息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "userCouponInfo")
@JacksonXmlRootElement(localName = "xml")
public class UserCouponUseMessage extends WxStoreMessage {

  private static final long serialVersionUID = -1051142666438578628L;
  /** 用户优惠券信息 */
  @JsonProperty("user_info")
  @JacksonXmlProperty(localName = "user_info")
  private UserCouponActionInfo userCouponInfo;
}
