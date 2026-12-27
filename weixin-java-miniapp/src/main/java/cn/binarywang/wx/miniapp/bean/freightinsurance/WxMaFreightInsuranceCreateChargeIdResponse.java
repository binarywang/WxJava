package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 申请充值订单号响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceCreateChargeIdResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("order_id")
  private Long orderId;
}
