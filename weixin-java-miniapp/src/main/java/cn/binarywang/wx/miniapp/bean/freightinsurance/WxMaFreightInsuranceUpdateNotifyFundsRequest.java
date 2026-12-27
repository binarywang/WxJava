package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 设置保费告警余额请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceUpdateNotifyFundsRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，单位为分，0 关闭通知。 */
  @SerializedName("notify_funds")
  private Long notifyFunds;
}
