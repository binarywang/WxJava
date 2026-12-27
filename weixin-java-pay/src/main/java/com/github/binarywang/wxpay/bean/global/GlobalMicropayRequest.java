package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 境外普通付款码支付请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalMicropayRequest extends GlobalMicropayBase {
  private static final long serialVersionUID = 1L;

  /** 单笔小票明细。 */
  @SerializedName("detail")
  private Detail detail;
}
