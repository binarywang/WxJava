package com.binarywang.wxjava.store.bean.coupon;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openid"})
public class UserCouponIdParam implements Serializable {

  private static final long serialVersionUID = 3967276158727848348L;
  /** 用户openid */
  @JsonProperty("openid")
  private String openid;

  /** 用户优惠券ID */
  @JsonProperty("user_coupon_id")
  private String userCouponId;

  public UserCouponIdParam() {
  }

  public UserCouponIdParam(String openid, String userCouponId) {
    this.openid = openid;
    this.userCouponId = userCouponId;
  }
}
