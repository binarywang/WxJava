package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外分账接收方身份。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingReceiverId implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 机构或服务商必填二级商户号。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** PERSONAL_OPENID对应的应用ID。 */
  @SerializedName("appid")
  private String appId;

  /** PERSONAL_SUB_OPENID对应的子商户应用ID。 */
  @SerializedName("sub_appid")
  private String subAppId;

  /** 接收方类型，必填。 */
  @SerializedName("type")
  private String type;

  /** 接收方账号，必填。 */
  @SerializedName("account")
  private String account;
}
