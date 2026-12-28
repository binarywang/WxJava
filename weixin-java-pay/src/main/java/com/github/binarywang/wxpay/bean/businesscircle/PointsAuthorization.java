package com.github.binarywang.wxpay.bean.businesscircle;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商圈会员积分服务授权状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class PointsAuthorization implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("openid")
  private String openId;

  /** 未授权、已授权或已取消授权。 */
  @SerializedName("authorize_state")
  private String authorizeState;

  @SerializedName("authorize_time")
  private String authorizeTime;

  @SerializedName("deauthorize_time")
  private String deauthorizeTime;
}
