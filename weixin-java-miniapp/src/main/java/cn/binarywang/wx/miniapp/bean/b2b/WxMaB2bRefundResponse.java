package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 退款响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bRefundResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("refund_id")
  private String refundId;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  /** 商户订单号与 B2B 订单号二选一。 */
  @SerializedName("order_id")
  private String orderId;

  /** 商户订单号与 B2B 订单号二选一。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;
}
