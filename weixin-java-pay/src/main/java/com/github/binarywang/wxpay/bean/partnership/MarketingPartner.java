package com.github.binarywang.wxpay.bean.partnership;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 委托营销合作方。 */
@Getter
@Setter
@Accessors(chain = true)
public class MarketingPartner implements Serializable {
  private static final long serialVersionUID = 1L;

  /** APPID或MERCHANT。 */
  @SerializedName("type")
  private String type;

  /** 合作方小程序AppID。 */
  @SerializedName("appid")
  private String appid;

  /** 合作方商户号。 */
  @SerializedName("merchant_id")
  private String merchantId;
}
