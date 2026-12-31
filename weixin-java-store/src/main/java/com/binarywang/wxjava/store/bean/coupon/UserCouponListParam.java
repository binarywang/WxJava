package com.binarywang.wxjava.store.bean.coupon;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"openId"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserCouponListParam extends CouponListParam {
  private static final long serialVersionUID = -1056132009327357435L;

  /**
   * openId
   */
  @JsonProperty("openid")
  private String openId;
}
