package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询分账剩余金额请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bQueryProfitSharingRemainingRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;

  /** 必填。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;
}
