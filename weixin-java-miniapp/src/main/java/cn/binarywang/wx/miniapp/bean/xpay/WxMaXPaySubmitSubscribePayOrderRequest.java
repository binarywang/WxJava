package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 发起虚拟支付订阅扣款请求。 */
@Getter
@Setter
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPaySubmitSubscribePayOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("openid")
  private String openId;

  /** 应用ID。 */
  @SerializedName("offer_id")
  private String offerId;

  /** 购买数量，固定为1。 */
  @SerializedName("buy_quantity")
  private Integer buyQuantity;

  /** 可选，仅支持正式环境0。 */
  @SerializedName("env")
  private Integer env;

  /** 币种，固定为CNY。 */
  @SerializedName("currency_type")
  private String currencyType;

  /** 订阅道具ID。 */
  @SerializedName("product_id")
  private String productId;

  /** 扣款金额（分），1分至道具价格。 */
  @SerializedName("deduct_price")
  private Long deductPrice;

  /** 唯一业务订单号，8至32个字符。 */
  @SerializedName("order_id")
  private String orderId;

  /** 发货通知中透传的数据。 */
  @SerializedName("attach")
  private String attach;

  /**
   * @return 用于支付签名和发送的同一份 JSON 请求体
   */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
