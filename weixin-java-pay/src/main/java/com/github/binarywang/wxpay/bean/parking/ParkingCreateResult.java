package com.github.binarywang.wxpay.bean.parking;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 微信支付分停车服务 - 创建停车入场应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012533937">创建停车入场</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class ParkingCreateResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 停车入场ID（必填）
   */
  @SerializedName("id")
  private String id;

  /**
   * 商户入场ID（必填）
   */
  @SerializedName("out_parking_no")
  private String outParkingNo;

  /**
   * 车牌号（必填）
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 车牌颜色（必填）
   */
  @SerializedName("plate_color")
  private String plateColor;

  /**
   * 入场时间（必填）
   */
  @SerializedName("start_time")
  private String startTime;

  /**
   * 停车场名称（必填）
   */
  @SerializedName("parking_name")
  private String parkingName;

  /**
   * 免费时长，单位为秒（必填）
   */
  @SerializedName("free_duration")
  private Long freeDuration;

  /**
   * 停车入场状态（必填）
   * <p>
   * NORMAL: 正常状态，可以使用微信支付分停车服务；BLOCKED: 不可用状态。
   * </p>
   */
  @SerializedName("state")
  private String state;

  /**
   * 不可用状态描述（选填）
   * <p>
   * state 为 BLOCKED 时返回，取值如 PAUSE、OVERDUE、OUT_SERVICE、EVALUATION_FAILED。
   * </p>
   */
  @SerializedName("block_reason")
  private String blockReason;
}
