package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 微信支付自动提现接口请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bSetAutoWithdrawRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;

  @SerializedName("status")
  private Integer status;

  @SerializedName("retain_amt")
  private Long retainAmt;
}
