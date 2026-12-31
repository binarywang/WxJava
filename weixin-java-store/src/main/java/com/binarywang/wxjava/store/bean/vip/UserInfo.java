package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信小店-会员功能 - 用户手机信息
 *
 * @author <a href="https://github.com/asushiye">asushiye</a>
 *
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "phoneNumber")
@NoArgsConstructor
public class UserInfo implements Serializable {

  private static final long serialVersionUID = 8523354700203385190L;
  /** 手机号 */
  @JsonProperty("phone_number")
  protected String phoneNumber;
}
