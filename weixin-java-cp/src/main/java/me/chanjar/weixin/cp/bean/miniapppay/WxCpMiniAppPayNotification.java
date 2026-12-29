package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;

import java.io.Serializable;

/** 小程序收款通知。按通知ID去重，并核对商户号、订单号、状态与金额后再处理业务。 */
@Getter
public class WxCpMiniAppPayNotification implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("id")
  private String id;

  @SerializedName("notify_type")
  private String notifyType;

  @SerializedName("event_type")
  private String eventType;

  @SerializedName("create_time")
  private String createTime;

  @SerializedName("resource_type")
  private String resourceType;

  @SerializedName("summary")
  private String summary;

  /** 普通支付成功通知中的交易信息。 */
  private WxCpMiniAppPayOrder payment;

  /** 退款通知中的退款结果。 */
  private WxCpMiniAppPayRefundNotification refund;
}
