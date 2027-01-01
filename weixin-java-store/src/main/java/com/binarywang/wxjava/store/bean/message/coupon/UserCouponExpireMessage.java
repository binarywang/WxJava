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
 * 用户卡券操作 消息（兼容过期/核销/返还）
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "userCouponInfo")
@JacksonXmlRootElement(localName = "xml")
public class UserCouponExpireMessage extends WxStoreMessage {

  private static final long serialVersionUID = -2557475297107588372L;
  /** 用户优惠券信息 */
  @JsonProperty("user_coupon_info")
  @JacksonXmlProperty(localName = "user_coupon_info")
  private UserCouponActionInfo userCouponInfo;

  /** 兼容核销通知嵌套键 use_info */
  @JsonProperty("use_info")
  @JacksonXmlProperty(localName = "use_info")
  private void setUseInfoAlias(UserCouponActionInfo info) {
    if (this.userCouponInfo == null && info != null) {
      this.userCouponInfo = info;
    }
  }

  /** 兼容返还通知嵌套键 unuse_info */
  @JsonProperty("unuse_info")
  @JacksonXmlProperty(localName = "unuse_info")
  private void setUnuseInfoAlias(UserCouponActionInfo info) {
    if (this.userCouponInfo == null && info != null) {
      this.userCouponInfo = info;
    }
  }

  /** 兼容历史键 user_info */
  @JsonProperty("user_info")
  @JacksonXmlProperty(localName = "user_info")
  private void setUserInfoAlias(UserCouponActionInfo info) {
    if (this.userCouponInfo == null && info != null) {
      this.userCouponInfo = info;
    }
  }

}
