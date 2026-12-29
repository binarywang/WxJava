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
 * 停车缴费提醒服务 - 同步支付结果通知请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557765">同步支付结果通知</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"plateNumber", "openid", "token"})
public class ParkingPaymentSyncRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户停车单号，必填，须与入场时保持一致，长度不超过64
   */
  @SerializedName("out_serial_number")
  private String outSerialNumber;

  /**
   * 车牌号，必填，长度不超过16
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 微信停车场ID，必填，须与入场时保持一致，长度不超过64
   */
  @SerializedName("parking_id")
  private String parkingId;

  /**
   * 停车状态，必填（PARKING_STATUS_UNKNOWN / PARKING_STATUS_PARKING / PARKING_STATUS_NOT_PARKING）
   */
  @SerializedName("parking_state")
  private String parkingState;

  /**
   * 支付类型，必填（仅支持微信支付 PAY_TYPE_WXPAY）
   */
  @SerializedName("pay_type")
  private String payType;

  /**
   * 付款用户OpenID，选填，支付渠道为微信支付时必填，长度不超过128
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 特约商户号，选填，长度不超过32
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 总费用（分），必填
   */
  @SerializedName("total_amount")
  private Long totalAmount;

  /**
   * 已支付费用（分），必填；支付渠道为微信支付时不允许为零
   */
  @SerializedName("paid_amount")
  private Long paidAmount;

  /**
   * 商户支付订单号，选填，长度不超过64；与 wx_trade_no 至少二选一
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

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
   * 消息支付防伪凭证，选填，长度不超过256
   */
  @SerializedName("token")
  private String token;

  /**
   * 微信支付订单号，选填，长度不超过64；与 out_trade_no 至少二选一
   */
  @SerializedName("wx_trade_no")
  private String wxTradeNo;
}
