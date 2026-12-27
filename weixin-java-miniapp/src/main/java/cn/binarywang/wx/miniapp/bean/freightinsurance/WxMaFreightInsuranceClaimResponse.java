package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 无忧退理赔响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceClaimResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("report_no")
  private String reportNo;

  @SerializedName("is_home_pick_up")
  private Integer isHomePickUp;
}
