package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 停车缴费提醒服务 - 提交停车场进件申请请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557780">提交停车场进件申请</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ParkingApplicationSubmitRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 停车场进件申请信息，必填
   */
  @SerializedName("parking_lot")
  private ParkingLotInfo parkingLot;
}
