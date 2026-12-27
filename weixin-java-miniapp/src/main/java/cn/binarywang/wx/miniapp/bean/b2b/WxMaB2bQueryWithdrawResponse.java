package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 查询提现状态响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bQueryWithdrawResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("out_withdraw_no")
  private String outWithdrawNo;

  /** 单位为分。 */
  @SerializedName("withdraw_amount")
  private Long withdrawAmount;

  @SerializedName("status")
  private String status;

  @SerializedName("fail_reason")
  private String failReason;
}
