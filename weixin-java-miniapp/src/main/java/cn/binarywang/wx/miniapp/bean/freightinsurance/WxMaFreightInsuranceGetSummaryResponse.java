package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 拉取理赔摘要响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceGetSummaryResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("total")
  private Integer total;

  @SerializedName("claim_num")
  private Integer claimNum;

  @SerializedName("claim_succ_num")
  private Integer claimSuccNum;

  @SerializedName("premium")
  private Long premium;

  @SerializedName("funds")
  private Long funds;

  @SerializedName("need_close")
  private Boolean needClose;
}
