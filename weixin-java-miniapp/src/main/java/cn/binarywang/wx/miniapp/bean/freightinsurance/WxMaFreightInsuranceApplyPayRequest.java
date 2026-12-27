package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 申请支付请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceApplyPayRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("order_id")
  private Long orderId;
}
