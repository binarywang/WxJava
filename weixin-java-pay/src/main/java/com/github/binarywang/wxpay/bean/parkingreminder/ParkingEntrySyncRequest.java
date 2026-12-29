package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 停车缴费提醒服务 - 同步车辆入场通知请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557757">同步车辆入场通知</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"plateNumber"})
public class ParkingEntrySyncRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户停车单号，必填，同一商户号下全局唯一，长度不超过64
   */
  @SerializedName("out_serial_number")
  private String outSerialNumber;

  /**
   * 微信停车场ID，必填，长度不超过64
   */
  @SerializedName("parking_id")
  private String parkingId;

  /**
   * 车牌号，必填，长度不超过16
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 车辆入场时间戳（秒级），必填
   */
  @SerializedName("enter_timestamp")
  private Long enterTimestamp;

  /**
   * 车牌颜色，必填（PLATE_COLOR_BLUE 等）
   */
  @SerializedName("plate_color")
  private String plateColor;

  /**
   * 车辆性质，必填（PLATE_TYPE_TEMPORARY / PLATE_TYPE_MONTHLY / PLATE_TYPE_FREE / PLATE_TYPE_PREPAID / PLATE_TYPE_OTHERS）
   */
  @SerializedName("car_type")
  private String carType;

  /**
   * 车辆类型，必填（VEHICLE_TYPE_SMALL / VEHICLE_TYPE_LARGE / VEHICLE_TYPE_EXTRA_LARGE / VEHICLE_TYPE_ALL_TYPE）
   */
  @SerializedName("vehicle_type")
  private String vehicleType;

  /**
   * 停车场入口编号，选填，长度1~128字符
   */
  @SerializedName("entrance_number")
  private String entranceNumber;

  /**
   * 停车场入口名称，选填，长度1~64字符
   */
  @SerializedName("entrance_name")
  private String entranceName;

  /**
   * 优惠信息模板ID列表，选填，单次最多传3个
   */
  @SerializedName("discount_template_id")
  private List<Long> discountTemplateId;
}
