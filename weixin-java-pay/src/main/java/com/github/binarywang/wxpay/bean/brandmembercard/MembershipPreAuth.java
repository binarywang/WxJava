package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 入会组件预授权结果，令牌仅供对应用户拉起组件，请勿记录。 */
@Getter
@Setter
@Accessors(chain = true)
public class MembershipPreAuth implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("token")
  private String token;

  @SerializedName("expire_time")
  private String expireTime;
}
