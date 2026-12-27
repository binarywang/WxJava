package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 发货时投保响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceCreateOrderResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("policy_no")
  private String policyNo;

  @SerializedName("insurance_end_date")
  private String insuranceEndDate;

  @SerializedName("estimate_amount")
  private Long estimateAmount;

  @SerializedName("premium")
  private Long premium;
}
