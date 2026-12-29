package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 预支付会话。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayPrepay extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 两小时内有效。 */
  @SerializedName("prepay_id")
  private String prepayId;
}
