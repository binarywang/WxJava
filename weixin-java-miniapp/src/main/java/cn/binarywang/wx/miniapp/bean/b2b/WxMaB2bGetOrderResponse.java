package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询订单响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetOrderResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("appid")
  private String appid;

  @SerializedName("mchid")
  private String mchid;

  /** 商户订单号与 B2B 订单号二选一。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /** 商户订单号与 B2B 订单号二选一。 */
  @SerializedName("order_id")
  private String orderId;

  @SerializedName("pay_status")
  private String payStatus;

  @SerializedName("pay_time")
  private String payTime;

  @SerializedName("attach")
  private String attach;

  @SerializedName("payer_openid")
  private String payerOpenid;

  @SerializedName("amount")
  private Amount amount;

  @SerializedName("wxpay_transaction_id")
  private String wxpayTransactionId;

  @SerializedName("env")
  private Integer env;

  @SerializedName("settle_status")
  private Integer settleStatus;

  @SerializedName("settle_finish_time")
  private String settleFinishTime;

  /** 万分比。 */
  @SerializedName("platform_profit_percent")
  private Integer platformProfitPercent;

  @SerializedName("platform_profit_fee")
  private Long platformProfitFee;

  @SerializedName("bank_type")
  private String bankType;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_amount")
    private Long orderAmount;

    @SerializedName("payer_amount")
    private Long payerAmount;

    @SerializedName("currency")
    private String currency;
  }
}
