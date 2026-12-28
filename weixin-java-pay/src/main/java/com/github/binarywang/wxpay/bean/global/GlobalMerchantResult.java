package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外子商户受理结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalMerchantResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("sub_mchid")
  private String subMchId;

  /** 进件审核状态。 */
  @SerializedName("verification_status")
  private String verificationStatus;

  /** 审核说明。 */
  @SerializedName("description")
  private String description;

  /** H5支付权限状态。 */
  @SerializedName("h5_authorization_state")
  private String h5AuthorizationState;
}
