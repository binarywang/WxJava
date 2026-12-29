package com.github.binarywang.wxpay.bean.parking;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信支付分停车服务 - 创建停车入场请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012533937">创建停车入场</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ParkingCreateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户入场ID（必填）
   * <p>
   * 商户侧入场标识ID，在同一个商户号下唯一。
   * </p>
   */
  @SerializedName("out_parking_no")
  private String outParkingNo;

  /**
   * 车牌号（必填）
   * <p>
   * 仅包括省份+车牌，不包括特殊字符。
   * </p>
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 车牌颜色（必填）
   * <p>
   * 可选取值：BLUE(蓝色)、GREEN(绿色)、YELLOW(黄色)、BLACK(黑色)、WHITE(白色)、LIMEGREEN(黄绿色)。
   * </p>
   */
  @SerializedName("plate_color")
  private String plateColor;

  /**
   * 回调通知URL（必填）
   * <p>
   * 接受入场状态变更回调通知的URL，仅接受 HTTPS。
   * </p>
   */
  @SerializedName("notify_url")
  private String notifyUrl;

  /**
   * 入场时间（必填）
   * <p>
   * 遵循 RFC3339 标准格式，例如 2017-08-26T10:43:39+08:00。
   * </p>
   */
  @SerializedName("start_time")
  private String startTime;

  /**
   * 停车场名称（必填）
   */
  @SerializedName("parking_name")
  private String parkingName;

  /**
   * 免费时长（必填）
   * <p>
   * 停车场的免费停车时长，单位为秒。
   * </p>
   */
  @SerializedName("free_duration")
  private Long freeDuration;
}
