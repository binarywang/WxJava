package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询或解除境外委托代扣协议的商户身份。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalPapayMerchant implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 直连商户应用ID，默认取配置。 */
  @SerializedName("appid")
  private String appId;

  /** 机构应用ID，机构模式默认取配置。 */
  @SerializedName("sp_appid")
  private String spAppId;

  /** 机构模式必填，指定后采用机构模式。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 机构模式可选，子商户应用ID。 */
  @SerializedName("sub_appid")
  private String subAppId;
}
