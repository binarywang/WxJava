package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 小程序退款详情，金额单位为分。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayRefundDetail extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("refund_id")
  private String refundId;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("channel")
  private String channel;

  @SerializedName("user_received_account")
  private String userReceivedAccount;

  @SerializedName("success_time")
  private String successTime;

  @SerializedName("create_time")
  private String createTime;

  /** SUCCESS成功，CLOSE关闭，PROCESSING处理中，ABNORMAL异常。 */
  @SerializedName("status")
  private String status;

  @SerializedName("amount")
  private WxCpMiniAppPayRefund.Amount amount;

  @SerializedName("promotion_detail")
  private List<WxCpMiniAppPayRefund.Promotion> promotionDetail;
}
