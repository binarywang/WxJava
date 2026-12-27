package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外委托代扣预签约结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalPapaySignResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 小程序或APP调起签约使用。 */
  @SerializedName("session_id")
  private String sessionId;

  /** H5或JSAPI签约跳转地址。 */
  @SerializedName("sign_url")
  private String signUrl;

  /** WEB签约展码页面地址。 */
  @SerializedName("show_code_url")
  private String showCodeUrl;
}
