package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 报名微信支付技术服务费优惠活动请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bSetProfitRateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("sub_mchid")
  private String subMchid;

  /** 必填，万分比。 */
  @SerializedName("profit_rate")
  private Integer profitRate;
}
