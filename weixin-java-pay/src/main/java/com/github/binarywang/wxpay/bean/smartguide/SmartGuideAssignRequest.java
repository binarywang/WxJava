package com.github.binarywang.wxpay.bean.smartguide;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 为未支付的订单分配服务人员。 */
@Getter
@Setter
@Accessors(chain = true)
public class SmartGuideAssignRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务商代调用时填写特约商户号。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 必填，商户订单号。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;
}
