package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 申请充值订单号请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceCreateChargeIdRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，充值金额，单位为分。 */
  @SerializedName("quota")
  private Long quota;
}
