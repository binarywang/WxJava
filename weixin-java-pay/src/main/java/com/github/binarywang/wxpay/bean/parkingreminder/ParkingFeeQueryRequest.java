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
 * 停车缴费提醒服务 - 查询停车费用请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557825">查询停车费用</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"plateNumber"})
public class ParkingFeeQueryRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户停车单号，必填，长度不超过64
   */
  @SerializedName("out_serial_number")
  private String outSerialNumber;

  /**
   * 车牌号，选填，长度不超过16
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 商户停车场ID，选填，长度不超过64
   */
  @SerializedName("out_parking_id")
  private String outParkingId;
}
