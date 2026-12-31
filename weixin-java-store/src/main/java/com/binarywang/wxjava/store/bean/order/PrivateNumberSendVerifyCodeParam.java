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
 * 获取短信验证码 请求参数
 *
 * @author GitHub Copilot
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_privatenumbersendverifycode.html">获取短信验证码</a>
 */
@Getter
@Setter
@EqualsAndHashCode(exclude = "phone")
@ToString(exclude = {"mobile", "phone"})
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class PrivateNumberSendVerifyCodeParam implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 需要实名认证的手机号 */
  @JsonProperty("mobile")
  private String mobile;

  /** 手机号（历史保留兼容字段） */
  @JsonIgnore
  private String phone;

  public PrivateNumberSendVerifyCodeParam(String mobile) {
    this.mobile = mobile;
    this.phone = mobile;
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
