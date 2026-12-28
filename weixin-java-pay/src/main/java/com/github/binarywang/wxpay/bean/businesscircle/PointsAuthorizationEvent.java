package com.github.binarywang.wxpay.bean.businesscircle;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商圈会员开卡及积分授权结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class PointsAuthorizationEvent implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("openid")
  private String openId;

  /** 顾客在会员卡下的唯一标识。 */
  @SerializedName("code")
  private String code;

  /** 开卡时的商圈商户号。 */
  @SerializedName("mchid")
  private String mchid;

  /** REGISTERED_MODE仅开卡，REGISTERED_AND_AUTHORIZATION_MODE同时授权。 */
  @SerializedName("auth_type")
  private String authType;
}
