package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 机构模式下的境外押金订单标识。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalDepositOrder implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 原商户订单号，必填，仅用于路径。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /** 机构应用ID，默认取支付配置。 */
  @SerializedName("sp_appid")
  private String spAppId;

  /** 子商户应用ID，选填。 */
  @SerializedName("sub_appid")
  private String subAppId;

  /** 子商户号，必填。 */
  @SerializedName("sub_mchid")
  private String subMchId;
}
