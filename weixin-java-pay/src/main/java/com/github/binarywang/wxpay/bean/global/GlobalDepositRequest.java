package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/** 境外押金付款码支付请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalDepositRequest extends GlobalMicropayBase {
  private static final long serialVersionUID = 1L;

  /** 押金标记，按业务传Y或N。 */
  @SerializedName("deposit")
  private String deposit;

  /** 押金支付支持多条小票明细。 */
  @SerializedName("detail")
  private List<Detail> detail;
}
