package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 小程序调起支付的签名。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPaySign extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("pay_sign")
  private String paySign;
}
