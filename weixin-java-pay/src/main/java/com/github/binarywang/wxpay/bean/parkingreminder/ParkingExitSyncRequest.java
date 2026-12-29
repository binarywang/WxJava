package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 停车缴费提醒服务 - 同步车辆离场通知请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557725">同步车辆离场通知</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"plateNumber", "openid", "token"})
public class ParkingExitSyncRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户停车单号，必填，须与入场时保持一致，长度不超过64
   */
  @SerializedName("out_serial_number")
  private String outSerialNumber;

  /**
   * 车辆出场时间戳（秒级），必填
   */
  @SerializedName("exit_timestamp")
  private Long exitTimestamp;

  /**
   * 车牌号，必填，长度不超过16
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 车牌颜色，必填（PLATE_COLOR_BLUE 等）
   */
  @SerializedName("plate_color")
  private String plateColor;

  /**
   * 微信停车场ID，必填，须与入场时保持一致，长度不超过64
   */
  @SerializedName("parking_id")
  private String parkingId;

  /**
   * 支付状态，选填（PAY_STATUS_UNKNOWN / PAY_STATUS_UNPAID / PAY_STATUS_PAID）
   */
  @SerializedName("pay_state")
  private String payState;

  /**
   * 支付类型，选填（当 pay_state 为 PAY_STATUS_PAID 时必填：PAY_TYPE_WXPAY 等）
   */
  @SerializedName("pay_type")
  private String payType;

  /**
   * 商户支付订单号，选填，长度不超过64；已支付时与 wx_trade_no 至少二选一
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /**
   * 总费用（分），选填，已支付状态时必填
   */
  @SerializedName("total_amount")
  private Long totalAmount;

  /**
   * 已支付费用（分），选填，已支付状态时必填
   */
  @SerializedName("paid_amount")
  private Long paidAmount;

  /**
   * 付款用户OpenID，选填，支付渠道为微信支付时必填，长度不超过128
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 支付渠道，选填（PAY_CHANNEL_WECHAT_PAY_NOTIF / PAY_CHANNEL_SCAN_QRCODE / PAY_CHANNEL_OFFICIAL_ACCOUNT / PAY_CHANNEL_MCH_MINI_PROG / PAY_CHANNEL_OTHERS）
   */
  @SerializedName("pay_channel")
  private String payChannel;

  /**
   * 支付完成时间戳（秒级），选填
   */
  @SerializedName("pay_time")
  private Long payTime;

  /**
   * 消息支付防伪凭证，选填，长度1~256字符
   */
  @SerializedName("token")
  private String token;

  /**
   * 微信支付订单号，选填，长度不超过64；已支付时与 out_trade_no 至少二选一
   */
  @SerializedName("wx_trade_no")
  private String wxTradeNo;
}
