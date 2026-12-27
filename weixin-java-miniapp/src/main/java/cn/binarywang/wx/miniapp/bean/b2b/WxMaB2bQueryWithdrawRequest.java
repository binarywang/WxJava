package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询提现状态请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bQueryWithdrawRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;

  /** 必填。 */
  @SerializedName("out_withdraw_no")
  private String outWithdrawNo;
}
