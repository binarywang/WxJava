package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询分账结果请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bQueryProfitSharingOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /** 必填。 */
  @SerializedName("receiver_type")
  private String receiverType;

  /** 必填。 */
  @SerializedName("receiver_account")
  private String receiverAccount;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;
}
