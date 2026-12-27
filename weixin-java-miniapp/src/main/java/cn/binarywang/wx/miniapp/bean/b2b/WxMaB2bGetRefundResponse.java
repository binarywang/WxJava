package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询退款响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetRefundResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("refund_id")
  private String refundId;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("order_id")
  private String orderId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("create_time")
  private String createTime;

  @SerializedName("refund_time")
  private String refundTime;

  @SerializedName("refund_status")
  private String refundStatus;

  @SerializedName("refund_desc")
  private String refundDesc;

  @SerializedName("amount")
  private Amount amount;

  @SerializedName("wxpay_refund_id")
  private String wxpayRefundId;

  @SerializedName("reverse_sett_state")
  private Integer reverseSettState;

  @SerializedName("reverse_sett_finish_time")
  private String reverseSettFinishTime;

  /** 万分比。 */
  @SerializedName("platform_profit_percent")
  private Integer platformProfitPercent;

  @SerializedName("reverse_sett_amt")
  private Long reverseSettAmt;

  @SerializedName("refund_channel_info")
  private RefundChannelInfo refundChannelInfo;

  @SerializedName("description")
  private String description;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_amount")
    private Long orderAmount;

    /** 单位为分。 */
    @SerializedName("refund_amount")
    private Long refundAmount;

    @SerializedName("currency")
    private String currency;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RefundChannelInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("channel")
    private String channel;

    @SerializedName("user_received_account")
    private String userReceivedAccount;

    @SerializedName("funds_account")
    private String fundsAccount;
  }
}
