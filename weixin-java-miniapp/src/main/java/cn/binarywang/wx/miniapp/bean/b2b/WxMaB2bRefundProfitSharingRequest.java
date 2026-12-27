package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 请求分账回退请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bRefundProfitSharingRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /** 必填。 */
  @SerializedName("out_refund_no")
  private String outRefundNo;

  /** 必填。 */
  @SerializedName("payee_type")
  private String payeeType;

  /** 必填。 */
  @SerializedName("payee_id")
  private String payeeId;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;

  /** 必填。 */
  @SerializedName("refund_amt")
  private Long refundAmt;
}
