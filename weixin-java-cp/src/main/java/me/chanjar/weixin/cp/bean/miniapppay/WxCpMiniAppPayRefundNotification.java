package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 小程序退款通知，金额以分为单位。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayRefundNotification implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("refund_id")
  private String refundId;

  /** SUCCESS成功，CLOSED关闭，ABNORMAL异常。 */
  @SerializedName("refund_status")
  private String refundStatus;

  @SerializedName("success_time")
  private String successTime;

  @SerializedName("user_received_account")
  private String userReceivedAccount;

  @SerializedName("amount")
  private Amount amount;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("total")
    private Integer total;

    @SerializedName("refund")
    private Integer refund;

    @SerializedName("payer_total")
    private Integer payerTotal;

    @SerializedName("payer_refund")
    private Integer payerRefund;
  }
}
