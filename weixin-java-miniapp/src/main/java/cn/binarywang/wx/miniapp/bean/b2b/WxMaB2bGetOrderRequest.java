package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询或关闭订单请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetOrderRequest implements Serializable {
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
}
