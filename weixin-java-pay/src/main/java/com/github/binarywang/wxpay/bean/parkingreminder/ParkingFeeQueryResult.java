package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 停车缴费提醒服务 - 查询停车费用应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557825">查询停车费用</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class ParkingFeeQueryResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 响应码（仅接口调用失败时返回）
   */
  @SerializedName("code")
  private String code;

  /**
   * 响应消息（仅接口调用失败时返回）
   */
  @SerializedName("message")
  private String message;

  /**
   * 总费用（单位：分）
   */
  @SerializedName("total_amount")
  private Long totalAmount;

  /**
   * 停车入场时间戳/时长
   */
  @SerializedName("parking_timestamp")
  private Long parkingTimestamp;

  /**
   * 停车状态（PARKING_STATE_UNKNOWN / PARKING_STATE_ENTERED / PARKING_STATE_EXIT_GATE / PARKING_STATE_EXITED / PARKING_STATE_UNEXPECTED_CLOSE）
   */
  @SerializedName("parking_state")
  private String parkingState;

  /**
   * 支付状态（PAY_STATUS_UNKNOWN / PAY_STATUS_UNPAID / PAY_STATUS_PAID）
   */
  @SerializedName("pay_state")
  private String payState;

  /**
   * 允许免费离场时间戳
   */
  @SerializedName("allowed_exit_timestamp")
  private Long allowedExitTimestamp;

  /**
   * 下次加价金额（单位：分）
   */
  @SerializedName("next_raise_price")
  private Long nextRaisePrice;

  /**
   * 下次加价时间戳
   */
  @SerializedName("next_raise_timestamp")
  private Long nextRaiseTimestamp;

  /**
   * 应缴金额（单位：分）
   */
  @SerializedName("payable_amount")
  private Long payableAmount;

  /**
   * 已付金额（单位：分）
   */
  @SerializedName("paid_amount")
  private Long paidAmount;
}
