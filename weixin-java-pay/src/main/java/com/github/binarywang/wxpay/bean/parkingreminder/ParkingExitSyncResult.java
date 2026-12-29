package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 停车缴费提醒服务 - 同步车辆离场通知应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557725">同步车辆离场通知</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class ParkingExitSyncResult implements Serializable {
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
}
