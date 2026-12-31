package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 添加待认证手机号 请求参数
 *
 * @author GitHub Copilot
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_privatenumberaddphone.html">添加待认证的手机号</a>
 */
@Getter
@Setter
@EqualsAndHashCode(exclude = "phone")
@ToString(exclude = {"phone", "mobile", "verifyCode", "wxusername"})
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class PrivateNumberAddPhoneParam implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 待认证的手机号 */
  @JsonProperty("mobile")
  private String mobile;

  /** 短信验证码 */
  @JsonProperty("verify_code")
  private String verifyCode;

  /** 小店成员的微信号 */
  @JsonProperty("wxusername")
  private String wxusername;

  /** 手机号（历史保留兼容字段） */
  @JsonIgnore
  private String phone;

  public PrivateNumberAddPhoneParam(String phone) {
    this.phone = phone;
    this.mobile = phone;
  }

  public PrivateNumberAddPhoneParam(String mobile, String verifyCode, String wxusername) {
    this.mobile = mobile;
    this.verifyCode = verifyCode;
    this.wxusername = wxusername;
  }

  public void setPhone(String phone) {
    this.phone = phone;
    if (this.mobile == null) {
      this.mobile = phone;
    }
  }

  @JsonProperty("mobile")
  public String getMobile() {
    return this.mobile != null ? this.mobile : this.phone;
  }

}
