package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 退款请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bRefundRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;

  /** 商户订单号与 B2B 订单号二选一。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /** 商户订单号与 B2B 订单号二选一。 */
  @SerializedName("order_id")
  private String orderId;

  /** 必填。 */
  @SerializedName("out_refund_no")
  private String outRefundNo;

  /** 必填，单位为分。 */
  @SerializedName("refund_amount")
  private Long refundAmount;

  /** 必填。 */
  @SerializedName("refund_from")
  private Integer refundFrom;

  @SerializedName("refund_reason")
  private Integer refundReason;

  @SerializedName("description")
  private String description;
}
